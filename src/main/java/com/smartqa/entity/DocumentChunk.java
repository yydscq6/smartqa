package com.smartqa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartqa.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Document Chunk Entity (text chunk for RAG retrieval)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("document_chunk")
public class DocumentChunk extends BaseEntity {

    private Long docId;

    private Long kbId;

    /** Chunk index within the document */
    private Integer chunkIndex;

    /** Chunk text content */
    private String content;

    /** Chunk character length */
    private Integer charLength;
}
