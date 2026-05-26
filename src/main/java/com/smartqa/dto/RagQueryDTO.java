package com.smartqa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RagQueryDTO {

    @NotNull(message = "knowledge base ID is required")
    private Long kbId;

    @NotBlank(message = "question is required")
    private String question;

    /** Max chunks to retrieve (default 5) */
    private Integer topK = 5;
}
