package com.smartqa.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.smartqa.common.BusinessException;
import com.smartqa.common.ErrorCode;
import com.smartqa.dto.KnowledgeBaseDTO;
import com.smartqa.dto.RagQueryDTO;
import com.smartqa.entity.Document;
import com.smartqa.entity.DocumentChunk;
import com.smartqa.entity.KnowledgeBase;
import com.smartqa.mapper.DocumentChunkMapper;
import com.smartqa.mapper.DocumentMapper;
import com.smartqa.mapper.KnowledgeBaseMapper;
import com.smartqa.service.DocumentParserService;
import com.smartqa.service.KnowledgeBaseService;
import com.smartqa.service.VectorSearchService;
import com.smartqa.util.TextChunker;
import com.smartqa.vo.DocumentVO;
import com.smartqa.vo.KnowledgeBaseVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Knowledge Base Service Implementation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeBaseServiceImpl implements KnowledgeBaseService {

    private final KnowledgeBaseMapper knowledgeBaseMapper;
    private final DocumentMapper documentMapper;
    private final DocumentChunkMapper documentChunkMapper;
    private final DocumentParserService documentParserService;
    private final VectorSearchService vectorSearchService;

    @Value("${smartqa.upload.path:./uploads}")
    private String uploadPath;

    /**
     * Create a knowledge base
     */
    @Override
    @Transactional
    public KnowledgeBaseVO createKnowledgeBase(KnowledgeBaseDTO dto) {
        Long userId = StpUtil.getLoginIdAsLong();

        // Check duplicate name
        Long count = knowledgeBaseMapper.selectCount(
                new LambdaQueryWrapper<KnowledgeBase>()
                        .eq(KnowledgeBase::getUserId, userId)
                        .eq(KnowledgeBase::getName, dto.getName())
        );
        if (count > 0) {
            throw new BusinessException(ErrorCode.KB_NAME_DUPLICATE);
        }

        // Create entity
        KnowledgeBase kb = new KnowledgeBase();
        kb.setUserId(userId);
        kb.setName(dto.getName());
        kb.setDescription(dto.getDescription());
        kb.setDocCount(0);
        kb.setStatus(1);
        knowledgeBaseMapper.insert(kb);

        log.info("Created knowledge base: {} for user: {}", kb.getId(), userId);
        return toVO(kb);
    }

    /**
     * List knowledge bases for current user
     */
    @Override
    public List<KnowledgeBaseVO> listKnowledgeBases() {
        Long userId = StpUtil.getLoginIdAsLong();

        List<KnowledgeBase> list = knowledgeBaseMapper.selectList(
                new LambdaQueryWrapper<KnowledgeBase>()
                        .eq(KnowledgeBase::getUserId, userId)
                        .orderByDesc(KnowledgeBase::getCreatedAt)
        );

        return list.stream().map(this::toVO).collect(Collectors.toList());
    }

    /**
     * Delete a knowledge base and all its documents
     */
    @Override
    @Transactional
    public void deleteKnowledgeBase(Long kbId) {
        Long userId = StpUtil.getLoginIdAsLong();

        // Verify ownership
        KnowledgeBase kb = knowledgeBaseMapper.selectById(kbId);
        if (kb == null || !kb.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.KB_NOT_FOUND);
        }

        // Delete all chunks
        documentChunkMapper.delete(
                new LambdaQueryWrapper<DocumentChunk>()
                        .eq(DocumentChunk::getKbId, kbId)
        );

        // Delete all documents
        documentMapper.delete(
                new LambdaQueryWrapper<Document>()
                        .eq(Document::getKbId, kbId)
        );

        // Remove all vectors for this KB
        try {
            vectorSearchService.removeKnowledgeBaseVectors(kbId);
        } catch (Exception e) {
            log.warn("Failed to remove KB vectors: {}", e.getMessage());
        }

        // Delete knowledge base
        knowledgeBaseMapper.deleteById(kbId);

        log.info("Deleted knowledge base: {}", kbId);
    }

    /**
     * Upload a document to a knowledge base
     */
    @Override
    @Transactional
    public DocumentVO uploadDocument(Long kbId, MultipartFile file) {
        Long userId = StpUtil.getLoginIdAsLong();

        // Verify knowledge base ownership
        KnowledgeBase kb = knowledgeBaseMapper.selectById(kbId);
        if (kb == null || !kb.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.KB_NOT_FOUND);
        }

        // Validate file type
        String fileType = documentParserService.detectFileType(file);
        if (!documentParserService.isSupported(fileType)) {
            throw new BusinessException(ErrorCode.FILE_TYPE_NOT_SUPPORTED);
        }

        // Save file
        String filePath = saveFile(file, fileType);

        // Extract text
        String content;
        try {
            content = documentParserService.extractText(file);
        } catch (IOException e) {
            log.error("Document parsing failed: {}", e.getMessage());
            throw new BusinessException(ErrorCode.DOCUMENT_PARSE_FAILED);
        }

        // Create document entity
        Document doc = new Document();
        doc.setKbId(kbId);
        doc.setFileName(file.getOriginalFilename());
        doc.setFileType(fileType);
        doc.setFileSize(file.getSize());
        doc.setFilePath(filePath);
        doc.setContent(content);
        doc.setStatus(1); // indexed
        documentMapper.insert(doc);

        // Chunk text and save
        List<String> chunks = TextChunker.chunk(content);
        List<DocumentChunk> chunkEntities = new ArrayList<>();
        for (int i = 0; i < chunks.size(); i++) {
            DocumentChunk chunk = new DocumentChunk();
            chunk.setDocId(doc.getId());
            chunk.setKbId(kbId);
            chunk.setChunkIndex(i);
            chunk.setContent(chunks.get(i));
            chunk.setCharLength(chunks.get(i).length());
            chunkEntities.add(chunk);
        }

        if (!chunkEntities.isEmpty()) {
            // Batch insert chunks
            for (DocumentChunk chunk : chunkEntities) {
                documentChunkMapper.insert(chunk);
            }
        }

        // Update document chunk count
        doc.setChunkCount(chunks.size());
        documentMapper.updateById(doc);

        // Update knowledge base doc count
        updateDocCount(kbId);

        // Index chunks for vector search
        try {
            vectorSearchService.indexDocument(doc.getId(), kbId);
            log.info("Indexed document vectors: {}", doc.getId());
        } catch (Exception e) {
            log.warn("Failed to index document vectors: {}", e.getMessage());
        }

        log.info("Uploaded document: {} to KB: {}, chunks: {}", doc.getFileName(), kbId, chunks.size());
        return toVO(doc);
    }

    /**
     * List documents in a knowledge base
     */
    @Override
    public List<DocumentVO> listDocuments(Long kbId) {
        Long userId = StpUtil.getLoginIdAsLong();

        // Verify ownership
        KnowledgeBase kb = knowledgeBaseMapper.selectById(kbId);
        if (kb == null || !kb.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.KB_NOT_FOUND);
        }

        List<Document> docs = documentMapper.selectList(
                new LambdaQueryWrapper<Document>()
                        .eq(Document::getKbId, kbId)
                        .orderByDesc(Document::getCreatedAt)
        );

        return docs.stream().map(this::toVO).collect(Collectors.toList());
    }

    /**
     * Delete a document
     */
    @Override
    @Transactional
    public void deleteDocument(Long docId) {
        Long userId = StpUtil.getLoginIdAsLong();

        Document doc = documentMapper.selectById(docId);
        if (doc == null) {
            throw new BusinessException(ErrorCode.DOCUMENT_NOT_FOUND);
        }

        // Verify KB ownership
        KnowledgeBase kb = knowledgeBaseMapper.selectById(doc.getKbId());
        if (kb == null || !kb.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.KB_NOT_FOUND);
        }

        // Delete chunks
        documentChunkMapper.delete(
                new LambdaQueryWrapper<DocumentChunk>()
                        .eq(DocumentChunk::getDocId, docId)
        );

        // Delete document
        documentMapper.deleteById(docId);

        // Remove vectors
        try {
            vectorSearchService.removeDocumentVectors(docId);
        } catch (Exception e) {
            log.warn("Failed to remove document vectors: {}", e.getMessage());
        }

        // Update doc count
        updateDocCount(doc.getKbId());

        log.info("Deleted document: {} from KB: {}", docId, doc.getKbId());
    }

    /**
     * RAG retrieval: find relevant chunks for a question
     */
    @Override
    public List<DocumentChunk> retrieveRelevantChunks(RagQueryDTO dto) {
        Long userId = StpUtil.getLoginIdAsLong();

        // Verify KB ownership
        KnowledgeBase kb = knowledgeBaseMapper.selectById(dto.getKbId());
        if (kb == null || !kb.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.KB_NOT_FOUND);
        }

        // Simple keyword-based retrieval (can be enhanced with vector search later)
        String question = dto.getQuestion();
        int topK = dto.getTopK() != null ? dto.getTopK() : 5;

        // Get all chunks for this KB
        List<DocumentChunk> allChunks = documentChunkMapper.selectList(
                new LambdaQueryWrapper<DocumentChunk>()
                        .eq(DocumentChunk::getKbId, dto.getKbId())
        );

        // Simple keyword matching score
        List<DocumentChunk> relevantChunks = allChunks.stream()
                .sorted((a, b) -> {
                    int scoreA = calculateRelevance(a.getContent(), question);
                    int scoreB = calculateRelevance(b.getContent(), question);
                    return Integer.compare(scoreB, scoreA);
                })
                .limit(topK)
                .collect(Collectors.toList());

        log.info("RAG retrieval: KB={}, question='{}', found {} relevant chunks",
                dto.getKbId(), question, relevantChunks.size());

        return relevantChunks;
    }

    // ==================== Private Methods ====================

    /**
     * Calculate relevance score (simple keyword matching)
     */
    private int calculateRelevance(String content, String question) {
        if (content == null || question == null) return 0;

        int score = 0;
        // Split question into keywords
        String[] keywords = question.split("[\\s,，.。！!？?]+");
        for (String keyword : keywords) {
            if (keyword.length() >= 2 && content.contains(keyword)) {
                score++;
            }
        }
        return score;
    }

    /**
     * Save file to disk
     */
    private String saveFile(MultipartFile file, String fileType) {
        try {
            // Create upload directory
            Path uploadDir = Paths.get(uploadPath);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            // Generate unique filename
            String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            String uniqueName = dateStr + "_" + UUID.randomUUID().toString().substring(0, 8) + "." + fileType;
            Path filePath = uploadDir.resolve(uniqueName);

            // Save file
            file.transferTo(filePath.toFile());

            log.info("Saved file: {}", filePath);
            return filePath.toString();
        } catch (IOException e) {
            log.error("Failed to save file: {}", e.getMessage());
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED);
        }
    }

    /**
     * Update knowledge base doc count
     */
    private void updateDocCount(Long kbId) {
        Long docCount = documentMapper.selectCount(
                new LambdaQueryWrapper<Document>()
                        .eq(Document::getKbId, kbId)
        );

        knowledgeBaseMapper.update(null,
                new LambdaUpdateWrapper<KnowledgeBase>()
                        .eq(KnowledgeBase::getId, kbId)
                        .set(KnowledgeBase::getDocCount, docCount.intValue())
        );
    }

    /**
     * Convert KnowledgeBase entity to VO
     */
    private KnowledgeBaseVO toVO(KnowledgeBase entity) {
        KnowledgeBaseVO vo = new KnowledgeBaseVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    /**
     * Get document content for preview
     */
    @Override
    public DocumentVO getDocumentContent(Long docId) {
        Long userId = StpUtil.getLoginIdAsLong();

        Document doc = documentMapper.selectById(docId);
        if (doc == null) {
            throw new BusinessException(ErrorCode.DOCUMENT_NOT_FOUND);
        }

        // Verify KB ownership
        KnowledgeBase kb = knowledgeBaseMapper.selectById(doc.getKbId());
        if (kb == null || !kb.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.KB_NOT_FOUND);
        }

        DocumentVO vo = new DocumentVO();
        BeanUtils.copyProperties(doc, vo);
        return vo;
    }

    /**
     * Convert Document entity to VO
     */
    private DocumentVO toVO(Document entity) {
        DocumentVO vo = new DocumentVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}