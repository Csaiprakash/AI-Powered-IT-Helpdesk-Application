package com.resolveai.ai.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.retry.TransientAiException;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.resolveai.ai.dto.TroubleshootingRequest;
import com.resolveai.ai.dto.TroubleshootingResponse;
import com.resolveai.ai.dto.SourceReference;
import com.resolveai.ai.enums.KnowledgeBaseCategory;
import com.resolveai.ai.rag.KnowledgeBaseContextBuilder;
import com.resolveai.ai.rag.RagPromptBuilder;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TroubleshootingService {

    private final ChatClient chatClient;
    private final KnowledgeBaseRetrievalService retrievalService;
    private final KnowledgeBaseContextBuilder contextBuilder;
    private final RagPromptBuilder ragPromptBuilder;

    public TroubleshootingService(
            ChatClient chatClient,
            KnowledgeBaseRetrievalService retrievalService,
            KnowledgeBaseContextBuilder contextBuilder,
            RagPromptBuilder ragPromptBuilder) {

        this.chatClient = chatClient;
        this.retrievalService = retrievalService;
        this.contextBuilder = contextBuilder;
        this.ragPromptBuilder = ragPromptBuilder;
    }

    public TroubleshootingResponse troubleshoot(
            TroubleshootingRequest request) {

        // Step 1: Extract problem and category
        String problem = request.getProblem().trim();
        KnowledgeBaseCategory category = request.getCategory();

        // Step 2: Retrieve relevant documents
        List<Document> documents;

        try {
            documents = retrievalService.retrieveRelevantDocuments(
                    problem, category
            );

        } catch (TransientAiException
                | TransientDataAccessException
                | CannotGetJdbcConnectionException ex) {

            log.error("Knowledge base retrieval failed: {}",
                    ex.getClass().getSimpleName());

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Knowledge base retrieval is temporarily unavailable. "
                    + "Please try again later.",
                    ex
            );
        }

        log.info("Retrieved {} relevant documents", documents.size());

        // Step 3: Construct knowledge base context
        String context = contextBuilder.buildContext(documents);

        // Step 4: Handle insufficient knowledge
        if (context.isBlank()) {

            log.info("No usable knowledge base context found");

            return buildFallbackResponse(problem);
        }

        // Step 5: Construct augmented prompt
        String augmentedPrompt =
                ragPromptBuilder.buildPrompt(context, problem);

        // Step 6: Generate AI response
        String response;

        try {
            response = chatClient.prompt()
                    .user(augmentedPrompt)
                    .call()
                    .content();

        } catch (TransientAiException ex) {

            log.error("AI response generation failed: {}",
                    ex.getClass().getSimpleName());

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "AI troubleshooting service is temporarily unavailable. "
                    + "Please try again later.",
                    ex
            );
        }

        // Step 7: Validate AI response
        if (response == null || response.isBlank()) {

            log.warn("AI model returned an empty response");

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "AI model returned an empty response"
            );
        }

        // Step 8: Construct source references
        List<SourceReference> sources =
                buildSourceReferences(documents);

        log.info("RAG response generated with {} source references",
                sources.size());

        // Step 9: Return final response
        return new TroubleshootingResponse(
                problem,
                response,
                Instant.now(),
                sources
        );
    }

    // Fallback response for insufficient knowledge
    private TroubleshootingResponse buildFallbackResponse(
            String problem) {

        return new TroubleshootingResponse(
                problem,
                "No relevant information was found in the knowledge "
                + "base for your issue. Please provide additional details "
                + "or contact IT support for further assistance.",
                Instant.now(),
                List.of()
        );
    }

    // Convert retrieved documents into source references
    private List<SourceReference> buildSourceReferences(
            List<Document> documents) {

        List<SourceReference> sources = new ArrayList<>();

        int sourceNumber = 1;

        for (Document document : documents) {

            String content = document.getText();

            if (content == null || content.isBlank()) {
                continue;
            }

            String source = Objects.toString(
                    document.getMetadata().get("source"),
                    "Unknown source"
            );

            if (source.isBlank()) {
                source = "Unknown source";
            }

            String category = Objects.toString(
                    document.getMetadata().get("category"),
                    null
            );

            SourceReference sourceReference = new SourceReference(
                    sourceNumber,
                    document.getId(),
                    source,
                    category,
                    document.getScore()
            );

            sources.add(sourceReference);

            sourceNumber++;
        }

        return sources;
    }
}