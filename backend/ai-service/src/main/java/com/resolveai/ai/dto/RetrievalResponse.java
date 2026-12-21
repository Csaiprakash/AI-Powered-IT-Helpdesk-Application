package com.resolveai.ai.dto;

import java.util.List;

import com.resolveai.ai.enums.KnowledgeBaseCategory;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RetrievalResponse {

    private String query;

    private KnowledgeBaseCategory category;

    private int totalResults;

    private List<RetrievedDocumentResponse> documents;
}