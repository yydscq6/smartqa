package com.smartqa.util;

import java.util.ArrayList;
import java.util.List;

/**
 * Text chunking utility for RAG.
 * Splits long text into overlapping chunks for better retrieval.
 */
public class TextChunker {

    /** Default chunk size in characters */
    private static final int DEFAULT_CHUNK_SIZE = 500;

    /** Default overlap in characters */
    private static final int DEFAULT_OVERLAP = 100;

    /**
     * Split text into chunks with overlap
     */
    public static List<String> chunk(String text, int chunkSize, int overlap) {
        List<String> chunks = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return chunks;
        }

        // Clean text: normalize whitespace
        text = text.replaceAll("\s+", " ").trim();

        if (text.length() <= chunkSize) {
            chunks.add(text);
            return chunks;
        }

        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + chunkSize, text.length());

            // Try to break at sentence boundary
            if (end < text.length()) {
                int lastPeriod = findBreakPoint(text, start, end);
                if (lastPeriod > start) {
                    end = lastPeriod;
                }
            }

            String chunk = text.substring(start, end).trim();
            if (!chunk.isEmpty()) {
                chunks.add(chunk);
            }

            start = end - overlap;
            if (start <= 0) start = end;
        }

        return chunks;
    }

    /**
     * Split text into chunks with default settings
     */
    public static List<String> chunk(String text) {
        return chunk(text, DEFAULT_CHUNK_SIZE, DEFAULT_OVERLAP);
    }

    /**
     * Find a good break point (sentence end or paragraph)
     */
    private static int findBreakPoint(String text, int start, int end) {
        // Look for sentence endings near the end
        for (int i = end - 1; i > start + (end - start) / 2; i--) {
            char c = text.charAt(i);
            if (c == '。' || c == '.' || c == '！' || c == '!' || c == '？' || c == '?') {
                return i + 1;
            }
        }
        // Fall back to space or newline
        for (int i = end - 1; i > start + (end - start) / 2; i--) {
            char c = text.charAt(i);
            if (c == ' ' || c == '\n') {
                return i + 1;
            }
        }
        return end;
    }
}
