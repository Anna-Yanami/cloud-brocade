package com.yikai.cloudbrocade.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@Tag(name = "AI问答")
public class AIController {

    private static final String DASHSCOPE_API_URL = "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions";
    private static final String MODEL = "qwen-plus";

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostMapping("/chat")
    @Operation(summary = "AI对话")
    public Map<String, Object> chat(@RequestBody Map<String, Object> requestBody) {
        Map<String, Object> result = new HashMap<>();

        try {
            String apiKey = System.getenv("DASHSCOPE_API_KEY");
            if (apiKey == null || apiKey.isEmpty()) {
                result.put("code", 500);
                result.put("message", "API Key未配置");
                return result;
            }

            String userMessage = (String) requestBody.get("message");
            String context = (String) requestBody.get("context");

            if (userMessage == null || userMessage.trim().isEmpty()) {
                result.put("code", 400);
                result.put("message", "消息不能为空");
                return result;
            }

            // 构建系统提示词
            String systemPrompt = "你是云锦文化的专业助手，精通南京云锦的历史、工艺、文化内涵等知识。" +
                    "请用专业、热情、富有文化底蕴的语言回答用户关于云锦的问题。" +
                    "回答要简洁明了，避免过长，保持亲和力。";

            // 如果有上下文（图鉴详情），加入系统提示
            if (context != null && !context.trim().isEmpty()) {
                systemPrompt = "你是云锦文化的专业助手。当前用户正在查看一件云锦藏品，以下是该藏品的详细信息：\n\n" +
                        context + "\n\n" +
                        "请基于这个藏品的背景，结合你的专业知识回答用户的问题。" +
                        "回答要专业、热情、简洁，突出这件藏品的文化价值。";
            }

            // 构建请求体
            Map<String, Object> requestJson = new HashMap<>();
            requestJson.put("model", MODEL);

            // 构建消息列表 (Java 8兼容写法)
            java.util.List<Map<String, String>> messages = new java.util.ArrayList<>();

            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", systemPrompt);
            messages.add(systemMsg);

            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);
            messages.add(userMsg);

            requestJson.put("messages", messages);
            requestJson.put("max_tokens", 1000);
            requestJson.put("temperature", 0.7);

            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<String> entity = new HttpEntity<>(objectMapper.writeValueAsString(requestJson), headers);

            // 调用API
            ResponseEntity<String> response = restTemplate.exchange(
                    DASHSCOPE_API_URL,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode jsonResponse = objectMapper.readTree(response.getBody());
                JsonNode choices = jsonResponse.path("choices");

                if (choices.isArray() && choices.size() > 0) {
                    String aiResponse = choices.get(0).path("message").path("content").asText();
                    result.put("code", 200);
                    result.put("message", "success");
                    result.put("data", aiResponse);
                } else {
                    result.put("code", 500);
                    result.put("message", "AI响应格式错误");
                }
            } else {
                result.put("code", 500);
                result.put("message", "AI服务调用失败");
            }

        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("message", "AI服务异常: " + e.getMessage());
        }

        return result;
    }
}
