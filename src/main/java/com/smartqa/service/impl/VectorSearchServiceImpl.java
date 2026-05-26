package com.smartqa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartqa.entity.ChunkVector;
import com.smartqa.entity.DocumentChunk;
import com.smartqa.mapper.ChunkVectorMapper;
import com.smartqa.mapper.DocumentChunkMapper;
import com.smartqa.service.VectorSearchService;
import com.smartqa.util.VectorUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Vector Search Service Implementation
 * Uses local vector storage and cosine similarity for semantic search
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VectorSearchServiceImpl implements VectorSearchService {

    private final ChunkVectorMapper chunkVectorMapper;
    private final DocumentChunkMapper documentChunkMapper;
    private final ObjectMapper objectMapper;

    private static final int VECTOR_DIMENSIONS = 128;

    @Override
    @Transactional
    public void indexChunk(Long chunkId, Long docId, Long kbId, String content) {
        try {
            // Generate vector from text
            float[] vector = VectorUtils.textToVector(content, VECTOR_DIMENSIONS);

            // Convert to JSON
            String vectorJson = objectMapper.writeValueAsString(vector);

            // Check if vector already exists
            ChunkVector existing = chunkVectorMapper.selectOne(
                    new LambdaQueryWrapper<ChunkVector>()
                            .eq(ChunkVector::getChunkId, chunkId)
            );

            if (existing != null) {
                existing.setVectorData(vectorJson);
                chunkVectorMapper.updateById(existing);
            } else {
                ChunkVector chunkVector = new ChunkVector();
                chunkVector.setChunkId(chunkId);
                chunkVector.setDocId(docId);
                chunkVector.setKbId(kbId);
                chunkVector.setVectorData(vectorJson);
                chunkVector.setDimensions(VECTOR_DIMENSIONS);
                chunkVectorMapper.insert(chunkVector);
            }

            log.debug("Indexed chunk: {}", chunkId);
        } catch (JsonProcessingException e) {
            log.error("Failed to index chunk {}: {}", chunkId, e.getMessage());
        }
    }

    @Override
    @Transactional
    public void indexDocument(Long docId, Long kbId) {
        // Get all chunks for the document
        List<DocumentChunk> chunks = documentChunkMapper.selectList(
                new LambdaQueryWrapper<DocumentChunk>()
                        .eq(DocumentChunk::getDocId, docId)
        );

        for (DocumentChunk chunk : chunks) {
            indexChunk(chunk.getId(), docId, kbId, chunk.getContent());
        }

        log.info("Indexed {} chunks for document: {}", chunks.size(), docId);
    }

    @Override
    @Transactional
    public void removeDocumentVectors(Long docId) {
        chunkVectorMapper.delete(
                new LambdaQueryWrapper<ChunkVector>()
                        .eq(ChunkVector::getDocId, docId)
        );
        log.info("Removed vectors for document: {}", docId);
    }

    @Override
    @Transactional
    public void removeKnowledgeBaseVectors(Long kbId) {
        chunkVectorMapper.delete(
                new LambdaQueryWrapper<ChunkVector>()
                        .eq(ChunkVector::getKbId, kbId)
        );
        log.info("Removed vectors for knowledge base: {}", kbId);
    }

    @Override
    public List<DocumentChunk> semanticSearch(Long kbId, String query, int topK) {
        // Generate query vector
        float[] queryVector = VectorUtils.textToVector(query, VECTOR_DIMENSIONS);

        // Get all vectors for the knowledge base
        List<ChunkVector> vectors = chunkVectorMapper.selectList(
                new LambdaQueryWrapper<ChunkVector>()
                        .eq(ChunkVector::getKbId, kbId)
        );

        if (vectors.isEmpty()) {
            return Collections.emptyList();
        }

        // Parse vectors and calculate similarity
        Map<Long, float[]> vectorMap = new HashMap<>();
        for (ChunkVector cv : vectors) {
            try {
                float[] vector = objectMapper.readValue(
                        cv.getVectorData(),
                        new TypeReference<float[]>() {}
                );
                vectorMap.put(cv.getChunkId(), vector);
            } catch (JsonProcessingException e) {
                log.warn("Failed to parse vector for chunk {}: {}", cv.getChunkId(), e.getMessage());
            }
        }

        // Find top K similar chunks
        List<VectorUtils.VectorSearchResult> results = VectorUtils.findTopK(
                queryVector, vectorMap, topK
        );

        // Get chunk IDs
        List<Long> chunkIds = results.stream()
                .map(r -> r.id)
                .collect(Collectors.toList());

        if (chunkIds.isEmpty()) {
            return Collections.emptyList();
        }

        // Fetch chunks from database
        List<DocumentChunk> chunks = documentChunkMapper.selectBatchIds(chunkIds);

        // Sort by similarity score
        Map<Long, Double> scoreMap = results.stream()
                .collect(Collectors.toMap(r -> r.id, r -> r.score));

        chunks.sort((a, b) -> {
            double scoreA = scoreMap.getOrDefault(a.getId(), 0.0);
            double scoreB = scoreMap.getOrDefault(b.getId(), 0.0);
            return Double.compare(scoreB, scoreA);
        });

        log.info("Semantic search: KB={}, query='{}', found {} results", kbId, query, chunks.size());
        return chunks;
    }

    @Override
    public List<DocumentChunk> hybridSearch(Long kbId, String query, int topK) {
        // Get keyword-based results
        List<DocumentChunk> keywordResults = keywordSearch(kbId, query, topK);

        // Get vector-based results
        List<DocumentChunk> vectorResults = semanticSearch(kbId, query, topK);

        // Merge and deduplicate results
        Set<Long> seenIds = new LinkedHashSet<>();
        List<DocumentChunk> mergedResults = new ArrayList<>();

        // Interleave results (keyword results first, then vector results)
        int maxLen = Math.max(keywordResults.size(), vectorResults.size());
        for (int i = 0; i < maxLen; i++) {
            if (i < keywordResults.size()) {
                DocumentChunk chunk = keywordResults.get(i);
                if (seenIds.add(chunk.getId())) {
                    mergedResults.add(chunk);
                }
            }
            if (i < vectorResults.size()) {
                DocumentChunk chunk = vectorResults.get(i);
                if (seenIds.add(chunk.getId())) {
                    mergedResults.add(chunk);
                }
            }
        }

        // Limit to topK
        if (mergedResults.size() > topK) {
            mergedResults = mergedResults.subList(0, topK);
        }

        log.info("Hybrid search: KB={}, query='{}', found {} results", kbId, query, mergedResults.size());
        return mergedResults;
    }

    /**
     * Simple keyword-based search
     */
    private List<DocumentChunk> keywordSearch(Long kbId, String query, int topK) {
        List<DocumentChunk> allChunks = documentChunkMapper.selectList(
                new LambdaQueryWrapper<DocumentChunk>()
                        .eq(DocumentChunk::getKbId, kbId)
        );

        // Calculate keyword relevance
        String[] keywords = query.toLowerCase().split("[\\s,，.。！!？?]+");

        return allChunks.stream()
                .sorted((a, b) -> {
                    int scoreA = calculateKeywordScore(a.getContent(), keywords);
                    int scoreB = calculateKeywordScore(b.getContent(), keywords);
                    return Integer.compare(scoreB, scoreA);
                })
                .limit(topK)
                .collect(Collectors.toList());
    }

    private int calculateKeywordScore(String content, String[] keywords) {
        if (content == null) return 0;

        int score = 0;
        String lowerContent = content.toLowerCase();
        for (String keyword : keywords) {
            if (keyword.length() >= 2 && lowerContent.contains(keyword)) {
                score++;
            }
        }
        return score;
    }
}