package com.resolveai.ai.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;

import java.util.List;

@Service
public class DocumentChunkingService {

    private final DocumentIngestionService documentIngestionService;
    private final TokenTextSplitter tokenTextSplitter;

    public DocumentChunkingService(
            DocumentIngestionService documentIngestionService,
            @Value("${resolveai.chunking.chunk-size}") int chunkSize) {

        this.documentIngestionService = documentIngestionService;

        this.tokenTextSplitter = TokenTextSplitter.builder()
                .withChunkSize(chunkSize)
                .withMinChunkSizeChars(100)
                .withMinChunkLengthToEmbed(10)
                .withMaxNumChunks(10000)
                .withKeepSeparator(true)
                .build();
    }

    public List<Document> chunkDocuments(List<Document> documents) {

        if (documents.isEmpty()) {
            return List.of();
        }

        for (Document document : documents) {
            document.getMetadata().put(
                    "parentDocumentId", document.getId());
        }

        return tokenTextSplitter.apply(documents);
    }

    public List<Document> ingestAndChunkDocuments() {

        List<Document> documents =
                documentIngestionService.ingestDocuments();

        return chunkDocuments(documents);
    }
}