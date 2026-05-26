package com.smartqa.util;

import java.util.*;

/**
 * Vector utility class for local vector operations.
 * Simple in-memory vector search without external dependencies.
 */
public class VectorUtils {

    /**
     * Calculate cosine similarity between two vectors
     */
    public static double cosineSimilarity(float[] vec1, float[] vec2) {
        if (vec1 == null || vec2 == null || vec1.length != vec2.length) {
            return 0.0;
        }

        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (int i = 0; i < vec1.length; i++) {
            dotProduct += vec1[i] * vec2[i];
            norm1 += vec1[i] * vec1[i];
            norm2 += vec2[i] * vec2[i];
        }

        if (norm1 == 0.0 || norm2 == 0.0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /**
     * Simple text to vector conversion using TF-IDF like approach
     * This is a simplified version - in production, use a proper embedding model
     */
    public static float[] textToVector(String text, int dimensions) {
        if (text == null || text.isEmpty()) {
            return new float[dimensions];
        }

        float[] vector = new float[dimensions];
        String[] words = text.toLowerCase().split("\\W+");

        for (String word : words) {
            int hash = word.hashCode();
            int index = Math.abs(hash % dimensions);
            vector[index] += 1.0f;
        }

        // Normalize
        double norm = 0.0;
        for (float v : vector) {
            norm += v * v;
        }
        norm = Math.sqrt(norm);

        if (norm > 0) {
            for (int i = 0; i < vector.length; i++) {
                vector[i] /= norm;
            }
        }

        return vector;
    }

    /**
     * Find top K most similar vectors
     */
    public static List<VectorSearchResult> findTopK(
            float[] queryVector,
            Map<Long, float[]> documentVectors,
            int topK) {

        List<VectorSearchResult> results = new ArrayList<>();

        for (Map.Entry<Long, float[]> entry : documentVectors.entrySet()) {
            double similarity = cosineSimilarity(queryVector, entry.getValue());
            results.add(new VectorSearchResult(entry.getKey(), similarity));
        }

        // Sort by similarity descending
        results.sort((a, b) -> Double.compare(b.score, a.score));

        // Return top K
        return results.subList(0, Math.min(topK, results.size()));
    }

    /**
     * Search result class
     */
    public static class VectorSearchResult {
        public final Long id;
        public final double score;

        public VectorSearchResult(Long id, double score) {
            this.id = id;
            this.score = score;
        }
    }
}