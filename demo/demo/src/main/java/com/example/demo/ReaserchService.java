package com.example.demo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import reactor.core.publisher.Mono;

import java.util.Map;

@Service
public class ReaserchService {

    @Value("${gemini.api.url}")
    private String geminiApiUrl;

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    public ReaserchService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.webClient = webClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    public Mono<String> processContent(Request request) {

        String prompt = buildprompt(request);

        Map<String, Object> requestBody = Map.of(
                "contents", new Object[]{
                        Map.of("parts", new Object[]{
                                Map.of("text", prompt)
                        })
                }
        );

        return webClient.post()
                .uri(geminiApiUrl + geminiApiKey)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .map(this::extract);
    }

    public String extract(String response) {

        try {

            GeminiResponse geminiResponse =
                    objectMapper.readValue(response, GeminiResponse.class);

            if (geminiResponse.getCandidates() != null &&
                    !geminiResponse.getCandidates().isEmpty()) {

                GeminiResponse.Candidate firstCandidate =
                        geminiResponse.getCandidates().get(0);

                if (firstCandidate.getContent() != null &&
                        firstCandidate.getContent().getParts() != null &&
                        !firstCandidate.getContent().getParts().isEmpty()) {

                    return firstCandidate.getContent().getParts().get(0).getText();
                }
            }

        } catch (Exception e) {
            return "Error Parsing: " + e.getMessage();
        }

        return "No response from AI";
    }

    public String buildprompt(Request request) {

        StringBuilder prompt = new StringBuilder();

        switch (request.getOperation()) {

            case "summarize":
                prompt.append("Provide the concise summary of the following text:\n\n");
                break;

            case "suggest":
                prompt.append("Suggest related topics and analyze them deeply:\n\n");
                break;
            case "explain in hinglish":
                prompt.append("Kindly explain the topics breifly in proper hinglish langague and explain our all the matter and clearly we gonna understand all the cirumstances\n\n");
                break;
            default:
                throw new IllegalArgumentException("Unknown Operation " + request.getOperation());
        }

        prompt.append(request.getContent());

        return prompt.toString();
    }
}