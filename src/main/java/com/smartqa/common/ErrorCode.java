package com.smartqa.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Error Code Enum
 */
@Getter
@AllArgsConstructor
public enum ErrorCode {

    SUCCESS(200, "success"),
    BAD_REQUEST(400, "invalid request"),
    UNAUTHORIZED(401, "not logged in"),
    FORBIDDEN(403, "no permission"),
    NOT_FOUND(404, "resource not found"),
    INTERNAL_ERROR(500, "internal server error"),

    // User: 1xxx
    USER_NOT_FOUND(1001, "user not found"),
    USERNAME_EXISTS(1002, "username already exists"),
    PASSWORD_ERROR(1003, "incorrect password"),
    EMAIL_EXISTS(1004, "email already registered"),

    // Chat: 2xxx
    CONVERSATION_NOT_FOUND(2001, "conversation not found"),
    AI_SERVICE_ERROR(2002, "AI service unavailable"),
    TOKEN_INSUFFICIENT(2003, "insufficient token balance"),

    // Knowledge Base: 3xxx
    KB_NOT_FOUND(3001, "knowledge base not found"),
    KB_NAME_DUPLICATE(3002, "knowledge base name already exists"),
    DOCUMENT_NOT_FOUND(3003, "document not found"),
    DOCUMENT_PARSE_FAILED(3004, "document parse failed"),
    FILE_TYPE_NOT_SUPPORTED(3005, "file type not supported"),
    FILE_UPLOAD_FAILED(3006, "file upload failed"),

    // Prompt Template: 4xxx
    TEMPLATE_NOT_FOUND(4001, "template not found"),
    TEMPLATE_NAME_DUPLICATE(4002, "template name already exists"),

    // Model Config: 5xxx
    MODEL_NOT_FOUND(5001, "model configuration not found"),
    MODEL_NAME_DUPLICATE(5002, "model name already exists");

    private final int code;
    private final String message;
}
