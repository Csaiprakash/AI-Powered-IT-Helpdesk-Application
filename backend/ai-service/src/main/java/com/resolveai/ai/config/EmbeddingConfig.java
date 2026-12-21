package com.resolveai.ai.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.google.genai.embedding.GoogleGenAiEmbeddingConnectionDetails;
import org.springframework.ai.google.genai.text.GoogleGenAiTextEmbeddingModel;
import org.springframework.ai.google.genai.text.GoogleGenAiTextEmbeddingOptions;
import org.springframework.ai.google.genai.text.GoogleGenAiTextEmbeddingOptions.TaskType;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore.PgIndexType;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore.PgDistanceType;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class EmbeddingConfig {

    @Value("${spring.ai.google.genai.embedding.api-key}")
    private String apiKey;

    @Value("${spring.ai.google.genai.embedding.text.model}")
    private String model;

    @Value("${spring.ai.google.genai.embedding.text.dimensions}")
    private int dimensions;

    // Document embedding model
    @Bean
    @Primary
    public EmbeddingModel documentEmbeddingModel() {
        return createEmbeddingModel(TaskType.RETRIEVAL_DOCUMENT);
    }

    // Query embedding model
    @Bean
    public EmbeddingModel queryEmbeddingModel() {
        return createEmbeddingModel(TaskType.RETRIEVAL_QUERY);
    }

    // Common embedding model creation
    private EmbeddingModel createEmbeddingModel(TaskType taskType) {

        GoogleGenAiEmbeddingConnectionDetails connectionDetails =
                GoogleGenAiEmbeddingConnectionDetails.builder()
                        .apiKey(apiKey)
                        .build();

        GoogleGenAiTextEmbeddingOptions options =
                GoogleGenAiTextEmbeddingOptions.builder()
                        .model(model)
                        .dimensions(dimensions)
                        .taskType(taskType)
                        .build();

        return new GoogleGenAiTextEmbeddingModel(
                connectionDetails, options);
    }

    // VectorStore for document ingestion
    @Bean
    @Primary
    public VectorStore ingestionVectorStore(
            JdbcTemplate jdbcTemplate,
            @Qualifier("documentEmbeddingModel")
            EmbeddingModel embeddingModel) {

        return createVectorStore(
                jdbcTemplate, embeddingModel, true);
    }

    // VectorStore for semantic search
    @Bean
    public VectorStore retrievalVectorStore(
            JdbcTemplate jdbcTemplate,
            @Qualifier("queryEmbeddingModel")
            EmbeddingModel embeddingModel) {

        return createVectorStore(
                jdbcTemplate, embeddingModel, false);
    }

    // Common VectorStore creation
    private VectorStore createVectorStore(
            JdbcTemplate jdbcTemplate,
            EmbeddingModel embeddingModel,
            boolean initializeSchema) {

        return PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .dimensions(dimensions)
                .indexType(PgIndexType.HNSW)
                .distanceType(PgDistanceType.COSINE_DISTANCE)
                .schemaName("public")
                .vectorTableName("vector_store")
                .initializeSchema(initializeSchema)
                .removeExistingVectorStoreTable(false)
                .build();
    }
}