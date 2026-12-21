package com.resolveai.ai.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.resolveai.ai.dto.RetrievalRequest;
import com.resolveai.ai.dto.RetrievalResponse;
import com.resolveai.ai.service.KnowledgeBaseRetrievalService;

@RestController
@RequestMapping("/api/ai")
public class KnowledgeBaseRetrievalController {

    private final KnowledgeBaseRetrievalService retrievalService;

    public KnowledgeBaseRetrievalController(
            KnowledgeBaseRetrievalService retrievalService) {

        this.retrievalService = retrievalService;
    }

    @PostMapping("/retrieve")
    public ResponseEntity<RetrievalResponse> retrieve(
            @Valid @RequestBody RetrievalRequest request) {

        RetrievalResponse response = retrievalService.retrieve(request);

        return ResponseEntity.ok(response);
    }
}