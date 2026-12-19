package com.resolveai.ai.controller;

import com.resolveai.ai.dto.TroubleshootingRequest;
import com.resolveai.ai.dto.TroubleshootingResponse;
import com.resolveai.ai.service.TroubleshootingService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/ai")
public class TroubleshootingController {

    private final TroubleshootingService troubleshootingService;

    public TroubleshootingController(
            TroubleshootingService troubleshootingService) {
        this.troubleshootingService = troubleshootingService;
    }

    @PostMapping("/troubleshoot")
    public ResponseEntity<TroubleshootingResponse> troubleshoot(
            @Valid @RequestBody TroubleshootingRequest request) {

        TroubleshootingResponse response =
                troubleshootingService.troubleshoot(request);

        return ResponseEntity.ok(response);
    }
}