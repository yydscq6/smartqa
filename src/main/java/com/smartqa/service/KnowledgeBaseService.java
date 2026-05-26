package com.smartqa.service;

import com.smartqa.dto.KnowledgeBaseDTO;
import com.smartqa.dto.RagQueryDTO;
import com.smartqa.entity.DocumentChunk;
import com.smartqa.vo.DocumentVO;
import com.smartqa.vo.KnowledgeBaseVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface KnowledgeBaseService {

    /**
     * Create a knowledge base
     */
    KnowledgeBaseVO createKnowledgeBase(KnowledgeBaseDTO dto);

    /**
     * List knowledge bases for current user
     */
    List<KnowledgeBaseVO> listKnowledgeBases();

    /**
     * Delete a knowledge base and all its documents
     */
    void deleteKnowledgeBase(Long kbId);

    /**
     * Upload a document to a knowledge base
     */
    DocumentVO uploadDocument(Long kbId, MultipartFile file);

    /**
     * List documents in a knowledge base
     */
    List<DocumentVO> listDocuments(Long kbId);

    /**
     * Delete a document
     */
    void deleteDocument(Long docId);

    /**
     * RAG retrieval: find relevant chunks for a question
     */
    List<DocumentChunk> retrieveRelevantChunks(RagQueryDTO dto);

    /**
     * Get document content for preview
     */
    DocumentVO getDocumentContent(Long docId);
}
