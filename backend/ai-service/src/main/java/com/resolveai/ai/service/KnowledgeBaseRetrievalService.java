package com.resolveai.ai.service;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.resolveai.ai.dto.RetrievalRequest;
import com.resolveai.ai.dto.RetrievalResponse;
import com.resolveai.ai.enums.KnowledgeBaseCategory;
import com.resolveai.ai.mapper.RetrievalMapper;

@Service
public class KnowledgeBaseRetrievalService {

    private final VectorStore vectorStore;
    private final int topK;
    private final double similarityThreshold;
    private final RetrievalMapper retrievalMapper;

    public KnowledgeBaseRetrievalService(
            @Qualifier("retrievalVectorStore")
            VectorStore vectorStore,
            @Value("${resolveai.retrieval.top-k}")
            int topK,
            @Value("${resolveai.retrieval.similarity-threshold}")
            double similarityThreshold,
            RetrievalMapper retrievalMapper) {

        this.vectorStore = vectorStore;
        this.topK = topK;
        this.similarityThreshold = similarityThreshold;
        this.retrievalMapper = retrievalMapper;
    }

    // Semantic search without metadata filtering
    public List<Document> retrieveRelevantDocuments(String query) {

        return retrieveRelevantDocuments(query, null);
    }

    // Semantic search with optional metadata filtering
    public List<Document> retrieveRelevantDocuments(
            String query, KnowledgeBaseCategory category) {

        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException(
                    "Search query must not be empty");
        }

        SearchRequest.Builder builder = SearchRequest.builder()
                .query(query.trim())
                .topK(topK)
                .similarityThreshold(similarityThreshold);

        if (category != null) {

            FilterExpressionBuilder filterBuilder =
                    new FilterExpressionBuilder();

            builder.filterExpression(
                    filterBuilder.eq("category", category.name())
                            .build());
        }

        SearchRequest searchRequest = builder.build();

        return vectorStore.similaritySearch(searchRequest);
    }

    // Retrieve documents and convert them into API response
    public RetrievalResponse retrieve(RetrievalRequest request) {

        String query = request.getQuery();

        KnowledgeBaseCategory category = request.getCategory();

        List<Document> documents =
                retrieveRelevantDocuments(query, category);

        return retrievalMapper.toRetrievalResponse(
                query.trim(),
                category,
                documents
        );
    }
}