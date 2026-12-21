package com.resolveai.ai.dto;

import com.resolveai.ai.enums.KnowledgeBaseCategory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RetrievalRequest {

    @NotBlank(message = "Query must not be empty")
    @Size(max = 2000, message = "Query must not exceed 2000 characters")
    private String query;

    private KnowledgeBaseCategory category;
}