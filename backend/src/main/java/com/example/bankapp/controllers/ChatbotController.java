package com.example.bankapp.controllers;

import com.example.bankapp.services.ai.RagService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * @author Chahrazad Khatiri
 * Expose l'agent AI (RAG) côté web, en plus du client Telegram (voir BankTelegramBot).
 */
@RestController
@RequestMapping("/chatbot")
@RequiredArgsConstructor
@Tag(name = "Chatbot", description = "Agent AI (RAG) intégré à l'application")
public class ChatbotController {

    private final RagService ragService;

    public record QuestionRequest(@NotBlank String question) {}
    public record AnswerResponse(String answer) {}

    @PostMapping("/ask")
    public AnswerResponse ask(@RequestBody QuestionRequest request) {
        return new AnswerResponse(ragService.askQuestion(request.question()));
    }
}
