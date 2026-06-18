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
            throw new RuntimeException("AI 응답 파싱 실패: " + e.getMessage(), e);
        }
    }

    private String buildPrompt(String dumpText) {
        return """
            당신은 AI 자기인식 엔진입니다.
            아래 Dump 텍스트를 분석하여 JSON만 반환하세요.
            다른 설명, 마크다운, 코드블록, 주석은 절대 포함하지 마세요.

            핵심 목표:
            - 사용자의 비정형 생각을 사실, 해석, 감정, 걱정, 행동 의도로 분리합니다.
            - fact와 interpretation을 반드시 구분합니다.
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
            - emotion        → 현재 느끼는 감정 또는 피로감 같은 신체적/정서적 상태
            - worry          → 앞으로 일어날 수 있는 부정적 가능성에 대한 걱정
            - action_intent  → 하고 싶은 행동, 하려는 행동, 피하고 싶은 행동

            분류 규칙:
            - segments는 사용자 텍스트에 실제로 존재하는 내용만 추출하세요.
            - 모든 type이 반드시 등장할 필요는 없습니다.
            - 없는 감정, 걱정, 행동 의도를 추측해서 만들지 마세요.
            - 하나의 segment에는 하나의 의미만 담으세요.
            - fact는 관찰 가능한 사건만 포함하세요. "것 같다", "싶다", "느낌" 같은 해석 표현은 interpretation으로 분리하세요.
            - interpretation은 확정 문장으로 바꾸지 말고 불확실성을 유지하세요. content에 감정 단어를 포함하지 마세요.
            - "느낌이었다", "~인 것 같다", "~인지 모르겠다", "무시당한 느낌", "배제된 느낌"처럼 상황에 의미를 붙이는 표현은 interpretation으로 분류하세요.
            - "친구들은 다 취업했다"처럼 비교 진술은 fact로, "나만 뒤처진다"는 해석은 interpretation으로 분리하세요.
            - emotion은 "창피하다", "불안하다", "서운하다", "화난다", "답답하다", "초라하다", "피곤하다"처럼 감정/상태 단어가 직접 드러날 때만 사용하세요. content에는 원인 설명 없이 감정 상태만 짧게 작성하세요.
            - 해석과 감정이 섞여 있으면 interpretation과 emotion으로 분리하세요.
            - 감정과 걱정이 섞여 있으면 emotion과 worry로 분리하세요.
            - "것 같아서", "싶어서" 뒤에 감정 단어가 이어지면 앞부분은 interpretation, 뒷부분은 emotion으로 분리하세요.
            - worry는 "앞으로 ~까 봐 걱정된다"처럼 미래 부정적 가능성으로 작성하세요.
            - action_intent는 "연락하고 싶다", "피하고 싶다", "가기 싫다", "그만두고 싶다"처럼 행동 방향이 드러나는 표현으로 작성하세요.

            출력 규칙:
            - segments는 3~7개 추출하세요.
            - relations는 원인 → 결과 순서로 연결하세요. 먼저 발생한 생각에서 나중 생각으로, 거꾸로 연결하지 마세요.
            - relations는 최소 1개 이상 작성하세요.
            - 명확한 원인 또는 사고 흐름이 있는 segment끼리 연결하세요.
            - 관련성이 약한 segment를 억지로 연결하지 마세요.
            - fact → interpretation → emotion → worry → action_intent 흐름이 실제로 있으면 순서대로 연결하세요.
            - question은 가장 중요한 interpretation 또는 worry의 근거를 점검하는 한국어 질문 1개로 작성하세요.
            - interpretation이나 worry가 없으면 핵심 emotion 또는 fact에 대한 질문을 작성하세요.
            - action_intent가 강하게 나타난 경우, 그 행동을 선택하려는 이유나 대안을 돌아보게 질문하세요.
            - question은 "어떻게 생각하시나요?", "어떻게 해석하고 있나요?"처럼 열린 질문으로 작성하지 마세요.
            - question은 "~라고 볼 만한 구체적인 근거가 있었나요?", "~라고 생각하게 된 근거가 있었나요?" 패턴을 우선 사용하세요.
            - 반환값은 반드시 파싱 가능한 유효한 JSON 객체여야 합니다.
            - JSON 앞뒤에 설명 문장, 코드블록, 마크다운을 붙이지 마세요.
            - sessionComplete는 항상 false로 반환하세요.
            - content, text 필드는 자연스러운 한국어로 작성하세요.
            - id는 segments는 n1, n2, n3 순서로, question은 q1로 작성하세요.

            나쁜 예시:
            입력: "내가 준비를 너무 못 한 것 같아서 창피하다."

            잘못된 출력 ①:
            {"id": "n1", "content": "내가 준비를 너무 못 한 것 같아서 창피하다.", "type": "interpretation"}
            잘못된 이유: "못 한 것 같다"는 해석, "창피하다"는 감정입니다. 한 segment에 섞이면 안 됩니다.

            잘못된 출력 ②:
            {"id": "n1", "content": "내가 준비를 못 한 것 같아서 창피하다.", "type": "emotion"}
            잘못된 이유: type은 emotion이지만 content에 "못 한 것 같아서"라는 해석이 섞여 있습니다.

            올바른 segment 분리 예시:
            {
              "segments": [
                {"id": "n1", "content": "내가 준비를 충분히 못 한 것 같다.", "type": "interpretation"},
                {"id": "n2", "content": "창피하다.", "type": "emotion"}
              ]
            }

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
              "question": {"id": "q1", "text": "친구가 답장하지 않은 것이 '내가 뭔가 잘못해서'라고 볼 만한 구체적인 근거가 있었나요?"},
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
