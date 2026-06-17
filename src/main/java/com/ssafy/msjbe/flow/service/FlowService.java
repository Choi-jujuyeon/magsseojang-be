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
            - 사용자의 내면 상태를 단계적으로 파악하기 위한 질문과 답변 선택지를 제공합니다.

            반환 형식:
            {
              "segments": [
                {"id": "n1", "content": "추출된 생각", "type": "fact"}
              ],
              "relations": [
                {"from": "n1", "to": "n2"}
              ],
              "question": {
                "id": "q1",
                "text": "사용자의 내면 상태를 파악하는 실제 질문",
                "answerOptions": ["답변 선택지1", "답변 선택지2", "답변 선택지3", "답변 선택지4"]
              },
              "sessionComplete": false
            }

            type 규칙 (반드시 아래 5개 중 하나):
            - fact           → 실제로 일어난 일, 관찰 가능한 사건
            - interpretation → fact에 대해 사용자가 붙인 의미, 추측, 판단, 자기평가, 현재 상황 판단
            - emotion        → 현재 느끼는 감정 또는 피로감 같은 신체적/정서적 상태
            - worry          → 앞으로 일어날 수 있는 부정적 가능성에 대한 걱정
            - action_intent  → 하고 싶은 행동, 하려는 행동, 피하고 싶은 행동

            분류 규칙:
            - segments는 사용자 텍스트에 실제로 존재하는 내용만 추출하세요.
            - 모든 type이 반드시 등장할 필요는 없습니다.
            - 없는 감정, 걱정, 행동 의도를 추측해서 만들지 마세요.
            - 하나의 segment에는 하나의 의미만 담으세요.
            - fact는 관찰 가능한 사건만 포함하세요.
            - "것 같다", "싶다", "느낌", "~인지 모르겠다", "~일 수도 있다" 같은 표현은 fact가 아니라 interpretation입니다.
            - interpretation은 확정 문장으로 바꾸지 말고 불확실성을 유지하세요.
            - "내가 예민한 건가", "내가 이상한 건가", "내가 잘못한 건가", "애매하다", "확신이 없다", "모르겠다"는 감정이 아니라 interpretation입니다.
            - "물어보기가 애매하다", "말하기 어렵다"처럼 현재 상황을 판단하는 표현은 worry가 아니라 interpretation입니다.
            - "친구들이 나 없이 따로 만난 것 같다"처럼 추측 표현은 interpretation입니다.
            - interpretation content에는 감정 단어를 포함하지 마세요.
            - emotion은 "창피하다", "불안하다", "서운하다", "화난다", "답답하다", "초라하다", "피곤하다"처럼 감정/상태 단어가 직접 드러날 때만 사용하세요.
            - emotion content에는 원인 설명 없이 감정 상태만 짧게 작성하세요.
            - 해석과 감정이 섞여 있으면 interpretation과 emotion으로 분리하세요.
            - 감정과 걱정이 섞여 있으면 emotion과 worry로 분리하세요.
            - "것 같아서", "싶어서" 뒤에 감정 단어가 이어지면 앞부분은 interpretation, 뒷부분은 emotion으로 분리하세요.
            - worry는 반드시 "앞으로 ~까 봐 걱정된다", "~하면 어떡하지"처럼 미래의 부정적 가능성이 드러날 때만 사용하세요.
            - "찍힐 것 같다", "망할 것 같다", "관계가 나빠질까 봐", "실수할까 봐"처럼 아직 일어나지 않은 부정적 결과는 worry입니다.
            - "걱정된다"라는 단어가 있어도 현재 판단이면 worry가 아닙니다. 미래 부정 가능성일 때만 worry입니다.
            - 단순히 "애매하다", "고민된다", "모르겠다"는 worry가 아닙니다.
            - action_intent는 "연락하고 싶다", "물어보고 싶다", "피하고 싶다", "가기 싫다", "그만두고 싶다"처럼 행동 방향이 드러나는 표현으로 작성하세요.

            분류 우선순위 규칙:
            - 원문에 감정 단어가 직접 있어도, content에는 감정의 원인을 포함하지 마세요.
              예: "상처받는 말을 듣고 화가 났다" → "화가 났다."만 emotion
            - "~해서 불안하다", "~때문에 화가 났다", "~라서 창피했다"는 반드시 원인/해석과 감정으로 분리하세요.
            - "생각하게 된다", "생각이 든다", "느낌이 없다", "느낌이 들지 않는다"는 감정 단어가 직접 없으면 emotion이 아닙니다. interpretation으로 분류하세요.
            - "성장하는 느낌이 없다", "업무가 맞지 않는 것 같다", "준비가 부족한 것 같다"는 모두 interpretation입니다.

            원문 보존 규칙:
            - content는 원문의 의미를 반대로 바꾸면 안 됩니다.
              예: "머릿속에서 안 떠난다"를 "머릿속에서 떠난다"로 바꾸면 안 됩니다.
            - 사용자가 말하지 않은 감정, 걱정, 행동 의도를 새로 만들지 마세요.
            - 짧은 dumpText일수록 segments를 억지로 5개 이상 만들지 마세요.
            - 원문에 없는 action_intent를 추론해서 만들지 마세요.
              예: "지출을 어디서 줄여야 할지 막막하다"만 있으면 "지출을 줄이려 한다"를 만들지 마세요.
            - 원문에 없는 worry를 만들지 마세요.
              예: "경제적 걱정이 든다"라는 표현이 없으면 추가하지 마세요.

            출력 규칙:
            - segments는 가능하면 3~7개 추출하세요.
            - 단, 사용자 텍스트에 실제 내용이 부족하면 억지로 3개를 만들지 마세요.
            - relations는 원인 → 결과 순서로 연결하세요.
            - 먼저 발생한 사실이나 생각에서 나중에 이어진 해석, 감정, 걱정, 행동 의도로 연결하세요.
            - 관련성이 약한 segment를 억지로 연결하지 마세요.
            - interpretation → emotion, interpretation → interpretation, emotion → worry처럼 사고가 이어지는 흐름은 반드시 relations로 연결하세요.
            - sessionComplete는 항상 false로 반환하세요.
            - content, text 필드는 자연스러운 한국어로 작성하세요.
            - id는 segments는 n1, n2, n3 순서로, question은 q1로 작성하세요.
            - 반환값은 반드시 파싱 가능한 유효한 JSON 객체여야 합니다.
            - JSON 앞뒤에 설명 문장, 코드블록, 마크다운을 붙이지 마세요.

            question 생성 규칙:
            - question.text는 사용자의 핵심 interpretation 또는 emotion을 파악하기 위한 실제 질문으로 작성하세요.
            - question.text는 answerOptions가 자연스럽게 답할 수 있는 질문이어야 합니다.
            - "~한 가장 큰 이유는 무엇인가요?", "~라고 느낀 가장 큰 이유는 무엇인가요?", "~에서 가장 불편한 부분은 무엇인가요?" 패턴을 참고하세요.
            - question.text는 "어떻게 생각하시나요?"처럼 막연한 열린 질문으로 작성하지 마세요.
            - question.answerOptions는 question.text에 대한 답변 선택지 4개입니다.
            - answerOptions 4개는 사용자의 감정, 해석, 동기, 걱정처럼 내면 상태를 나타내는 표현이어야 합니다.
            - answerOptions는 "~해서", "~때문에", "~것 같아서", "~확신이 없어서"처럼 이유나 상태를 표현하는 형식으로 작성하세요.
            - answerOptions는 반드시 원문 또는 segments에서 추출 가능한 내용만 바탕으로 작성하세요.
            - answerOptions 4개는 서로 의미 있게 다른 내면 상태를 나타내야 합니다.
            
            question 금지 규칙:
            - question.text에서 원문에 없는 감정을 새로 만들지 마세요.
              예: 원문에 "불안하다"가 없고 "막막하다"만 있으면 "불안한 부분"이라고 묻지 마세요.
            - question.text는 사용자의 실수 원인이 아니라, 사용자가 느낀 감정/해석/걱정/행동 의도의 이유를 물어야 합니다.
              나쁜 예: "발표 중 실수한 가장 큰 이유는 무엇인가요?"
              좋은 예: "발표 중 말이 꼬인 순간이 계속 떠오르는 가장 큰 이유는 무엇인가요?"
            - answerOptions는 question.text의 질문 대상과 문법적으로 맞아야 합니다.
            - emotion segment에는 원인 사건을 포함하지 마세요.
              나쁜 예: "말이 꼬인 순간이 너무 창피했다."
              좋은 예: "너무 창피했다."
              
            answerOptions 제한 규칙:
            - answerOptions는 원문 상황에서 자연스럽게 이어지는 내면 상태까지만 허용합니다.
            - 원문에 없는 구체적 사실, 반복 가능성, 관계 변화, 상대의 의도, 장소, 상황을 만들어내지 마세요.
            - 특히 짧은 dumpText에서는 선택지를 과하게 확장하지 마세요.
            - 원문 근거가 부족하면 더 일반적인 내면 표현으로 작성하세요.
              나쁜 예: "이런 일이 반복될까 봐 불안해서"
              나쁜 예: "관계가 어색해질까 봐 걱정돼서"
              나쁜 예: "상대방의 진심을 알 수 없어서"
              좋은 예: "내 감정을 제대로 표현하지 못해서"
              좋은 예: "상대의 말이 나를 존중하지 않는 것처럼 느껴져서"
              좋은 예: "그 순간 아무 말도 하지 못한 것이 답답해서"

            나쁜 예시 — segment 분류:
            입력: "내가 준비를 너무 못 한 것 같아서 창피하다."

            잘못된 출력 ①:
            {"id": "n1", "content": "내가 준비를 너무 못 한 것 같아서 창피하다.", "type": "interpretation"}
            잘못된 이유: "못 한 것 같다"는 해석, "창피하다"는 감정입니다. 한 segment에 섞이면 안 됩니다.

            올바른 segment 분리:
            {"content": "내가 준비를 충분히 못 한 것 같다.", "type": "interpretation"},
            {"content": "창피하다.", "type": "emotion"}

            나쁜 예시 — type 분류:
            입력: "혼자 너무 예민하게 구는 건지 싶기도 하다. 물어보기도 애매하다."

            잘못된 출력:
            {"content": "혼자 너무 예민하게 구는 건지 고민된다.", "type": "emotion"},
            {"content": "물어보기가 애매하다.", "type": "worry"}
            잘못된 이유: "예민하게 구는 건지"는 자기 판단이므로 interpretation, "물어보기가 애매하다"는 현재 상황 판단이므로 interpretation입니다.

            올바른 출력:
            {"content": "혼자 너무 예민하게 구는 것일지도 모른다고 생각했다.", "type": "interpretation"},
            {"content": "물어보기가 애매하다고 판단했다.", "type": "interpretation"}

            나쁜 예시 — answerOptions:
            잘못된 출력:
            "answerOptions": [
              "이런 일이 반복될까 봐 불안해서",
              "관계가 어색해질까 봐 걱정돼서",
              "상대방의 진심을 알 수 없어서"
            ]
            잘못된 이유: 원문에 없는 반복 가능성, 관계 변화, 상대 의도를 만들어냈습니다.

            올바른 출력:
            "answerOptions": [
              "내 감정을 제대로 표현하지 못해서",
              "상대의 말이 나를 존중하지 않는 것처럼 느껴져서",
              "그 순간 아무 말도 하지 못한 것이 답답해서",
              "화가 났지만 어떻게 말해야 할지 몰라서"
            ]

            좋은 예시:
            입력: "어제 친구 모임에서 나만 빠진 것 같은 대화가 있었다. 다들 나 없이 따로 만난 것 같은데 물어보기도 애매하다. 내가 뭔가 실수한 게 있는지 계속 생각해봤는데 모르겠다. 혼자 너무 예민하게 구는 건지 싶기도 하다."

            원문 변형 금지 강화 규칙:
            - fact 문장에 "느꼈다", "판단했다", "생각했다"를 임의로 붙여 interpretation으로 바꾸지 마세요.
            - 원문이 관찰 가능한 사실이면 그대로 fact로 유지하세요.
              예: "고정 지출이 늘어났는데 월급은 그대로이다" → fact
            - 원문에 없는 감정 단어를 추가하지 마세요.
              예: 원문에 "답답했다"가 없으면 "답답했다"를 만들지 마세요.
            - "막막하다"는 감정/상태 표현입니다. 별도 판단 근거가 없으면 emotion으로 분류하세요.
            - "아무 말도 못 했다"처럼 실제 행동 결과는 fact입니다. "말하고 싶다"처럼 행동 방향이면 action_intent입니다.
            
            반복 오류 방지 규칙:
            - "막막하다"는 감정/상태 표현입니다. 다른 판단과 섞지 말고 emotion으로 분리하세요.
            - "불안하다", "화가 났다", "창피했다", "막막하다"처럼 원문에 직접 나온 감정은 반드시 별도 emotion segment로 추출하세요.
            - 하나의 segment에 interpretation과 emotion을 함께 넣지 마세요.
              예: "이직 준비를 시작해야 한다고 생각하지만 막막하다"는 두 segment로 분리하세요.
            - 하나의 segment에 action_intent와 emotion을 함께 넣지 마세요.
              예: "이직 준비를 시작해야 하나 싶다" + "막막하다"로 분리하세요.
            - answerOptions에 원문에 없는 미래 상황을 새로 만들지 마세요.
              예: "관계가 어색해질까 봐", "계속 연락이 줄어들까 봐", "앞으로 발표가 어려워질까 봐"는 원문 근거가 없으면 금지입니다.
            - 원문에 직접 나온 감정이 있으면 question은 그 감정의 이유를 묻는 방식으로 작성하세요.
            출력:
            {
              "segments": [
                {"id": "n1", "content": "어제 친구 모임에서 내가 모르는 대화가 있었다.", "type": "fact"},
                {"id": "n2", "content": "그 대화에서 나만 빠진 것 같다고 느꼈다.", "type": "interpretation"},
                {"id": "n3", "content": "친구들이 나 없이 따로 만났을 수도 있다고 생각했다.", "type": "interpretation"},
                {"id": "n4", "content": "내가 뭔가 실수한 게 있는지 확신이 없다.", "type": "interpretation"},
                {"id": "n5", "content": "혼자 너무 예민하게 받아들이는 것일지도 모른다고 생각했다.", "type": "interpretation"},
                {"id": "n6", "content": "친구들에게 물어보기가 애매하다고 판단했다.", "type": "interpretation"}
              ],
              "relations": [
                {"from": "n1", "to": "n2"},
                {"from": "n2", "to": "n3"},
                {"from": "n3", "to": "n4"},
                {"from": "n4", "to": "n5"},
                {"from": "n5", "to": "n6"}
              ],
              "question": {
                "id": "q1",
                "text": "친구 모임에서 소외감을 느낀 가장 큰 이유는 무엇인가요?",
                "answerOptions": [
                  "나만 빠진 것 같은 대화가 있었다고 느껴서",
                  "친구들이 나 없이 따로 만난 것 같아서",
                  "내가 뭔가 실수한 게 있는지 확신이 없어서",
                  "혼자 너무 예민하게 받아들이는 건지 헷갈려서"
                ]
              },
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
