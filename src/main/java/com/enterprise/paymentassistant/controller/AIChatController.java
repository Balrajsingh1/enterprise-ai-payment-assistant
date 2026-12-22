package com.enterprise.paymentassistant.controller;

import com.enterprise.paymentassistant.dto.AIChatRequest;
import com.enterprise.paymentassistant.dto.AIChatResponse;
import com.enterprise.paymentassistant.service.AIChatService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AIChatController {

    private final AIChatService aiChatService;

    public AIChatController(AIChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    @PostMapping("/chat")
    public ResponseEntity<AIChatResponse> chat(
            @RequestBody AIChatRequest request) {

        AIChatResponse response =
                aiChatService.ask(request.message());

        return ResponseEntity.ok(response);
    }
}