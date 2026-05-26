package com.smartqa.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DocumentVO {

    private Long id;
    private Long kbId;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private String content;
    private Integer chunkCount;
    private Integer status;
    private LocalDateTime createdAt;
}
