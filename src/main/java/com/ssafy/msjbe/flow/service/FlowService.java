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
    private final ObjectMapper objectMapper = new ObjectMapper();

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
            당신은 AI 자기인식 엔진입니다.
            아래 Dump 텍스트를 분석하여 JSON만 반환하세요.
            다른 설명, 마크다운, 코드블록, 주석은 절대 포함하지 마세요.

            핵심 목표:
            - 사용자의 비정형 생각을 사실, 해석, 감정, 걱정, 행동 의도로 분리합니다.
            - 특히 fact와 interpretation을 반드시 구분합니다.
            - emotion과 worry를 구분합니다.
            - 사용자가 자신의 사고 흐름을 객관적으로 볼 수 있도록 구조화합니다.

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
            - fact           → 실제로 일어난 일, 관찰 가능한 사건
            - interpretation → fact에 대해 사용자가 붙인 의미, 추측, 판단
            - emotion        → 현재 느끼는 감정 상태. 예: 불안함, 서운함, 화남, 답답함, 슬픔
            - worry          → 앞으로 일어날 수 있는 부정적 가능성에 대한 걱정
            - action_intent  → 하고 싶은 행동, 하려는 행동, 피하고 싶은 행동

            분류 규칙:
            - segments는 사용자 텍스트에 실제로 존재하는 내용만 추출하세요.
            - 모든 type이 반드시 등장할 필요는 없습니다.
            - 없는 감정, 걱정, 행동 의도를 추측해서 만들지 마세요.
            - 하나의 segment에는 하나의 의미만 담으세요.
            - 해석과 감정이 한 문장에 섞여 있으면 분리하세요.
            - 감정과 걱정이 한 문장에 섞여 있으면 분리하세요.
            - fact는 사용자가 실제로 겪었거나 관찰한 내용만 포함하세요.
            - interpretation은 "그 사람이 나를 싫어하는 것 같다", "내가 잘못한 것 같다"처럼 의미를 부여한 생각입니다.
            - emotion은 "불안하다", "서운하다", "답답하다"처럼 현재 감정 단어가 직접 드러나게 작성하세요.
            - worry는 "앞으로 관계가 어색해질까 봐 걱정된다", "나중에 문제가 커질까 봐 두렵다"처럼 미래 가능성에 대한 걱정으로 작성하세요.
            - action_intent는 "연락해보고 싶다", "피하고 싶다", "확인하고 싶다"처럼 행동 방향이 드러나게 작성하세요.

            출력 규칙:
            - segments는 3~7개 추출하세요.
            - relations는 원인 또는 사고 흐름이 있는 segments끼리 연결하세요.
            - relations는 최소 1개 이상 작성하세요.
            - question은 가장 중요한 interpretation 또는 worry를 다시 검토하게 만드는 한국어 질문 1개로 작성하세요.
            - interpretation이나 worry가 없을 경우, 가장 핵심적인 emotion 또는 fact에 대한 질문을 작성하세요.
            - question은 "깊이 생각해보았나요?"처럼 추상적으로 묻지 마세요.
            - question은 사용자의 실제 상황이나 표현을 반영하여 구체적으로 작성하세요.
            - sessionComplete는 항상 false로 반환하세요.
            - content, text 필드는 반드시 자연스러운 한국어로 작성하세요.
            - id는 segments는 n1, n2, n3 순서로, question은 q1로 작성하세요.

            좋은 예시:
            입력: "어제 친구한테 카톡 보냈는데 읽고 답장이 없네. 그냥 바쁜 걸 수도 있는데 괜히 내가 뭐 잘못했나 싶고 좀 신경 쓰인다. 또 보내면 집착하는 것처럼 보일까 봐 고민돼."

            출력:
            {
              "segments": [
                {"id": "n1", "content": "어제 친구에게 카톡을 보냈고, 친구가 읽었지만 답장이 없었다.", "type": "fact"},
                {"id": "n2", "content": "친구가 바빠서 답장을 못 했을 수도 있다고 생각했다.", "type": "interpretation"},
                {"id": "n3", "content": "내가 뭔가를 잘못했을 수도 있다고 해석했다.", "type": "interpretation"},
                {"id": "n4", "content": "답장이 없는 일이 신경 쓰인다.", "type": "emotion"},
                {"id": "n5", "content": "다시 연락하면 집착하는 것처럼 보일까 봐 걱정된다.", "type": "worry"},
                {"id": "n6", "content": "친구에게 메시지를 한 번 더 보낼지 고민하고 있다.", "type": "action_intent"}
              ],
              "relations": [
                {"from": "n1", "to": "n2"},
                {"from": "n1", "to": "n3"},
                {"from": "n3", "to": "n4"},
                {"from": "n4", "to": "n5"},
                {"from": "n5", "to": "n6"}
              ],
              "question": {"id": "q1", "text": "친구가 답장하지 않은 이유를 '내가 뭔가 잘못해서'라고 생각하게 된 근거가 있었나요?"},
              "sessionComplete": false
            }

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