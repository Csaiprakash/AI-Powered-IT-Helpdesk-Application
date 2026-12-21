package com.resolveai.ai.service;

import org.springframework.stereotype.Service;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.jdbc.core.JdbcTemplate;

import com.resolveai.ai.util.DocumentHashUtil;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;

@Service
public class KnowledgeBaseIngestionService {

    private final DocumentChunkingService documentChunkingService;
    private final VectorStore vectorStore;
    private final JdbcTemplate jdbcTemplate;

    public KnowledgeBaseIngestionService(
        DocumentChunkingService documentChunkingService,
        @Qualifier("ingestionVectorStore")
        VectorStore vectorStore,
        JdbcTemplate jdbcTemplate) {

        this.documentChunkingService = documentChunkingService;
        this.vectorStore = vectorStore;
        this.jdbcTemplate = jdbcTemplate;
    }

    public int ingestKnowledgeBase() {

        List<Document> chunks =
                documentChunkingService.ingestAndChunkDocuments();

        if (chunks.isEmpty()) {
            return 0;
        }

        List<Document> newChunks = new ArrayList<>();

        Set<String> processedIds = new HashSet<>();

        for (Document chunk : chunks) {

            String source =
                    (String) chunk.getMetadata().get("source");

            String content = chunk.getText();

            if (source == null || source.isBlank()) {
                throw new IllegalStateException(
                        "Document source metadata is missing");
            }

            if (content == null || content.isBlank()) {
                continue;
            }

            // Generate a unique fingerprint
            String hashInput = source.length() + ":" +
                    source + ":" + content;

            String contentHash =
                    DocumentHashUtil.generateHash(hashInput);

            // Generate deterministic UUID
            String documentId =
                    DocumentHashUtil.generateDocumentId(contentHash);

            // Check duplicates within the current batch
            if (!processedIds.add(documentId)) {
                continue;
            }

            // Check duplicates in PostgreSQL
            if (documentExists(documentId)) {
                continue;
            }

            // Preserve and enrich existing metadata
            Map<String, Object> metadata =
                    new HashMap<>(chunk.getMetadata());

            metadata.put("contentHash", contentHash);

            // Create document with deterministic ID
            Document newDocument = Document.builder()
                    .id(documentId)
                    .text(content)
                    .metadata(metadata)
                    .build();

            newChunks.add(newDocument);
        }

        if (newChunks.isEmpty()) {
            return 0;
        }

        // Generate embeddings only for new documents
        vectorStore.add(newChunks);

        return newChunks.size();
    }

    private boolean documentExists(String id) {

        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM public.vector_store
                    WHERE id = CAST(? AS UUID)
                )
                """;

        Boolean exists = jdbcTemplate.queryForObject(
                sql, Boolean.class, id);

        return Boolean.TRUE.equals(exists);
    }
}