package com.bai1.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class SystemConfigController {

    @Value("${spring.application.name}")
    private String applicationName;

    @Value("${spring.profiles.active}")
    private String activeProfile;

    @Value("${spring.ai.model.chat}")
    private String provider;

    @Value("${spring.ai.ollama.chat.model:}")
    private String ollamaModel;

    @Value("${spring.ai.openai.chat.model:}")
    private String openAiModel;

    @GetMapping("/api/v1/incident/config")
    public Map<String, String> getSystemConfig() {

        String currentModel =
                !ollamaModel.isBlank()
                        ? ollamaModel
                        : openAiModel;

        return Map.of(
                "application", applicationName,
                "activeProfile", activeProfile,
                "provider", provider,
                "llmModel", currentModel
        );
    }
}