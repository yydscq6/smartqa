package com.smartqa.service;

import com.smartqa.entity.DocumentChunk;

import java.util.List;

/**
 * Vector Search Service for semantic retrieval
 */
public interface VectorSearchService {

    /**
     * Index a document chunk (generate and store vector)
     */
    void indexChunk(Long chunkId, Long docId, Long kbId, String content);

    /**
     * Index all chunks for a document
     */
    void indexDocument(Long docId, Long kbId);

    /**
     * Remove vectors for a document
     */
    void removeDocumentVectors(Long docId);

    /**
     * Remove vectors for a knowledge base
     */
    void removeKnowledgeBaseVectors(Long kbId);

    /**
     * Semantic search: find similar chunks using vector similarity
     */
    List<DocumentChunk> semanticSearch(Long kbId, String query, int topK);

    /**
     * Hybrid search: combine keyword and vector search
     */
    List<DocumentChunk> hybridSearch(Long kbId, String query, int topK);
}