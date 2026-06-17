package com.ssafy.msjbe.flow.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.msjbe.flow.dto.FlowAnalyzeRequest;
import com.ssafy.msjbe.flow.dto.FlowAnalyzeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FlowService {
    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    public FlowAnalyzeResponse analyze(FlowAnalyzeRequest req) {
        String prompt = buildPrompt(req.getDumpText());

        String aiResponse = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        String cleanJson = cleanJson(aiResponse);

        try {
            return objectMapper.readValue(cleanJson, FlowAnalyzeResponse.class);
        } catch (Exception e) {
            throw new RuntimeException("AI 응답 파싱 실패: " + e.getMessage());
        }
    }

    private String buildPrompt(String dumpText) {
        return """
                당신은 AI 자기인식 엔진입니다. 아래 Dump 텍스트를 분석하여 JSON만 반환하세요.
                다른 텍스트는 절대 포함하지 마세요.
                
                반환 형식:
                {
                  "segments": [
                    {"id": "n1", "content": "추출된 생각", "type": "fact"}
                  ],
                  "relations": [
                    {"from": "n1", "to": "n2"}
                  ],
                  "question": {"id": "q1", "text": "한국어 질문"},
                  "sessionComplete": false
                }
                
                type 규칙 (반드시 아래 5개 중 하나):
                - fact           → 실제 일어난 일
                - interpretation → 본인의 해석/판단
                - emotion        → 감정 상태
                - worry          → 걱정/불안
                - action_intent  → 하고 싶은 행동
                
                규칙:
                - segments 3~7개 추출
                - 인과관계 있는 segments끼리 relations로 연결
                - question은 자기인식을 깊게 하는 한국어 질문 1개
                - sessionComplete는 항상 false
                - content, text 필드는 반드시 한국어
                
                Dump 텍스트:
                """ + dumpText;
    }

    private String cleanJson(String response) {
        String cleaned = response.trim();
        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceAll("^```(?:json)?\\n?", "")
                    .replaceAll("\\n?```$", "")
                    .trim();
        }
        return cleaned;
    }
}