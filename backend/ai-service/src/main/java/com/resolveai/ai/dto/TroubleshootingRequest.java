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
public class TroubleshootingRequest {

    @NotBlank(message = "Problem must not be empty")
    @Size(max = 2000, message = "Problem must not exceed 2000 characters")
    private String problem;

    private KnowledgeBaseCategory category;
}