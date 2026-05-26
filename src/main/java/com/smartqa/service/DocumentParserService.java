package com.smartqa.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/**
 * Document parsing service using Apache Tika.
 * Supports PDF, DOCX, TXT, and many other formats.
 */
@Slf4j
@Service
public class DocumentParserService {

    private final Tika tika = new Tika();

    /**
     * Extract text from uploaded file
     */
    public String extractText(MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        log.info("Parsing document: {}", fileName);

        try (InputStream is = file.getInputStream()) {
            String text = tika.parseToString(is);
            log.info("Parsed document '{}', extracted {} characters", fileName, text.length());
            return text;
        } catch (Exception e) {
            log.error("Failed to parse document '{}': {}", fileName, e.getMessage());
            throw new IOException("Document parsing failed: " + e.getMessage(), e);
        }
    }

    /**
     * Detect file type
     */
    public String detectFileType(MultipartFile file) {
        try {
            String mimeType = tika.detect(file.getInputStream());
            return switch (mimeType) {
                case "application/pdf" -> "pdf";
                case "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> "docx";
                case "application/msword" -> "doc";
                case "text/plain" -> "txt";
                case "text/markdown" -> "md";
                case "text/html" -> "html";
                default -> {
                    String fileName = file.getOriginalFilename();
                    if (fileName != null && fileName.contains(".")) {
                        yield fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
                    }
                    yield "unknown";
                }
            };
        } catch (IOException e) {
            log.warn("Failed to detect file type: {}", e.getMessage());
            return "unknown";
        }
    }

    /**
     * Check if file type is supported
     */
    public boolean isSupported(String fileType) {
        return switch (fileType) {
            case "pdf", "docx", "doc", "txt", "md", "html" -> true;
            default -> false;
        };
    }
}
