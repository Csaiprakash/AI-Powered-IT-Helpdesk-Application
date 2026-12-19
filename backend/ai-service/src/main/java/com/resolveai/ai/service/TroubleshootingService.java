package com.resolveai.ai.service;

import org.springframework.stereotype.Service;
import org.springframework.ai.chat.client.ChatClient;
import com.resolveai.ai.dto.TroubleshootingRequest;
import com.resolveai.ai.dto.TroubleshootingResponse;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TroubleshootingService{

    private final ChatClient chatClient;

    public TroubleshootingService(ChatClient chatClient){
        this.chatClient=chatClient;
    }

    public TroubleshootingResponse troubleshoot(TroubleshootingRequest request){
        String problem = request.getProblem().trim();
        String response=chatClient.prompt()
                            .user(problem)
                            .call()
                            .content();
        if (response == null || response.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "AI model returned an empty response"
            );
        }
        return new TroubleshootingResponse(
                                    problem,
                                    response,
                                    Instant.now()
                                );
    }
}