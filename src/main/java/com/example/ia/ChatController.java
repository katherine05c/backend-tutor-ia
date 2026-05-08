package com.example.ia;
import java.nio.charset.StandardCharsets;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;

import java.util.*;

@RestController
@RequestMapping("/chat")
@CrossOrigin("*")
public class ChatController {

    private final RestTemplate restTemplate = new RestTemplate();

    @PostMapping
    public Map<String, String> chat(@RequestBody Map<String, String> body) {

        try {
            String mensaje = body.get("mensaje");
            String apiKey = System.getenv("OPENAI_API_KEY");

            if (apiKey == null || apiKey.isBlank()) {
                return Map.of("respuesta", "ERROR: No se encontro OPENAI_API_KEY");
            }

            String url = "https://api.openai.com/v1/responses";

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "gpt-4o-mini");
            requestBody.put("input",
                    "Eres un tutor educativo para niños de primaria con TDAH. " +
                    "Responde de forma corta, clara, amigable y divertida. " +
                     "Usa ejemplos simples y emojis moderados. " +
                     "Explica paso a paso cuando sea necesario. " +
                     "No uses palabras difíciles. " +
                    "Pregunta del niño: " + mensaje
);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(new MediaType("application", "json", java.nio.charset.StandardCharsets.UTF_8));
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            Map response = restTemplate.postForObject(url, entity, Map.class);

            String respuesta = "No pude generar una respuesta.";

            if (response != null && response.get("output_text") != null) {
                respuesta = response.get("output_text").toString();
            } else if (response != null && response.get("output") instanceof List<?> output) {
                Map first = (Map) output.get(0);
                List content = (List) first.get("content");
                Map textObj = (Map) content.get(0);
                respuesta = textObj.get("text").toString();
            }

            return Map.of("respuesta", respuesta);

        } catch (HttpClientErrorException e) {
            return Map.of("respuesta", "ERROR OPENAI: " + e.getResponseBodyAsString());
        } catch (Exception e) {
            return Map.of("respuesta", "ERROR BACKEND: " + e.getMessage());
        }
    }
}