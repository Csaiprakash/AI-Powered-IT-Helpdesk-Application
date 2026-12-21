package com.resolveai.ai.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RetrievedDocumentResponse {

    private String id;

    private String content;

    private String source;

    private String category;

    private Double score;
}