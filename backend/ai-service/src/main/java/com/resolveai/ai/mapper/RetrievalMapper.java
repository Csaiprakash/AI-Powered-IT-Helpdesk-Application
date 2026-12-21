package com.resolveai.ai.mapper;

import java.util.List;
import java.util.Objects;

import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;

import com.resolveai.ai.dto.RetrievedDocumentResponse;
import com.resolveai.ai.dto.RetrievalResponse;
import com.resolveai.ai.enums.KnowledgeBaseCategory;

@Component
public class RetrievalMapper {

    public RetrievedDocumentResponse toRetrievedDocumentResponse(
            Document document) {

        return new RetrievedDocumentResponse(
                document.getId(),
                document.getText(),
                Objects.toString(
                        document.getMetadata().get("source"), null),
                Objects.toString(
                        document.getMetadata().get("category"), null),
                document.getScore()
        );
    }

    public RetrievalResponse toRetrievalResponse(
            String query,
            KnowledgeBaseCategory category,
            List<Document> documents) {

        List<RetrievedDocumentResponse> retrievedDocuments =
                documents.stream()
                        .map(this::toRetrievedDocumentResponse)
                        .toList();

        return new RetrievalResponse(
                query,
                category,
                retrievedDocuments.size(),
                retrievedDocuments
        );
    }
}