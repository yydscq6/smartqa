package com.smartqa.controller;

import com.smartqa.common.Result;
import com.smartqa.dto.KnowledgeBaseDTO;
import com.smartqa.dto.RagQueryDTO;
import com.smartqa.entity.DocumentChunk;
import com.smartqa.service.KnowledgeBaseService;
import com.smartqa.vo.DocumentVO;
import com.smartqa.vo.KnowledgeBaseVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Knowledge Base Controller
 * Manages knowledge bases, documents, and RAG queries
 */
@RestController
@RequestMapping("/kb")
@RequiredArgsConstructor
public class KnowledgeBaseController {

    private final KnowledgeBaseService knowledgeBaseService;

    // ==================== Knowledge Base CRUD ====================

    /**
     * Create a knowledge base
     */
    @PostMapping
    public Result<KnowledgeBaseVO> create(@Valid @RequestBody KnowledgeBaseDTO dto) {
        KnowledgeBaseVO vo = knowledgeBaseService.createKnowledgeBase(dto);
        return Result.success(vo);
    }

    /**
     * List knowledge bases for current user
     */
    @GetMapping
    public Result<List<KnowledgeBaseVO>> list() {
        List<KnowledgeBaseVO> list = knowledgeBaseService.listKnowledgeBases();
        return Result.success(list);
    }

    /**
     * Delete a knowledge base
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") Long id) {
        knowledgeBaseService.deleteKnowledgeBase(id);
        return Result.success();
    }

    // ==================== Document Management ====================

    /**
     * Upload document to a knowledge base
     */
    @PostMapping("/{id}/documents")
    public Result<DocumentVO> uploadDocument(
            @PathVariable("id") Long kbId,
            @RequestParam("file") MultipartFile file) {
        DocumentVO vo = knowledgeBaseService.uploadDocument(kbId, file);
        return Result.success(vo);
    }

    /**
     * List documents in a knowledge base
     */
    @GetMapping("/{id}/documents")
    public Result<List<DocumentVO>> listDocuments(@PathVariable("id") Long kbId) {
        List<DocumentVO> list = knowledgeBaseService.listDocuments(kbId);
        return Result.success(list);
    }

    /**
     * Delete a document
     */
    @DeleteMapping("/documents/{id}")
    public Result<Void> deleteDocument(@PathVariable("id") Long docId) {
        knowledgeBaseService.deleteDocument(docId);
        return Result.success();
    }

    // ==================== RAG Query ====================

    /**
     * RAG retrieval query
     */
    @PostMapping("/rag/query")
    public Result<List<DocumentChunk>> ragQuery(@Valid @RequestBody RagQueryDTO dto) {
        List<DocumentChunk> chunks = knowledgeBaseService.retrieveRelevantChunks(dto);
        return Result.success(chunks);
    }

    // ==================== Document Preview ====================

    /**
     * Get document content for preview
     */
    @GetMapping("/documents/{id}/content")
    public Result<DocumentVO> getDocumentContent(@PathVariable("id") Long docId) {
        DocumentVO vo = knowledgeBaseService.getDocumentContent(docId);
        return Result.success(vo);
    }
}