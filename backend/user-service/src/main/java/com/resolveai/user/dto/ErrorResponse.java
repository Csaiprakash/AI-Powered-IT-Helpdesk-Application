package com.resolveai.user.dto;

import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse{

    private Instant timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
}