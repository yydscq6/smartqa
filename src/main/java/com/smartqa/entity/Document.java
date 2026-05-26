package com.smartqa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartqa.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Document Entity (a file uploaded to a Knowledge Base)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("document")
public class Document extends BaseEntity {

    private Long kbId;

    /** Original file name */
    private String fileName;

    /** File type: pdf / docx / txt */
    private String fileType;

    /** File size in bytes */
    private Long fileSize;

    /** Stored file path */
    private String filePath;

    /** Extracted plain text content */
    private String content;

    /** Chunk count */
    private Integer chunkCount;

    /** Status: 0=pending 1=indexed 2=failed */
    private Integer status;
}
