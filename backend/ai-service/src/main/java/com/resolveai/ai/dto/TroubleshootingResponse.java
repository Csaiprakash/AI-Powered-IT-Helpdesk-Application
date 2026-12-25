package com.resolveai.ai.dto;

import java.time.Instant;
import java.util.List;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TroubleshootingResponse {

    private String problem;

    private String solution;

    private Instant generatedAt;

    private List<SourceReference> sources;
}