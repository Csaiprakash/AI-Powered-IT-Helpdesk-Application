package com.resolveai.ai.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SourceReference {

    private int sourceNumber;

    private String documentId;

    private String source;

    private String category;

    private Double score;
}