package com.ssafy.msjbe.flow.service;

import com.ssafy.msjbe.flow.dto.FlowAnalyzeRequest;
import com.ssafy.msjbe.flow.dto.FlowAnalyzeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FlowService {
    private final ChatClient chatClient;


    //AI 분석하는 함수 만들기
    //분석 요청을 보내는 함수
    public FlowAnalyzeResponse analyze(FlowAnalyzeRequest req){
        String prompt = "다음 텍스트를 분석해줘: " +req.getDumpText();

        String result = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        return new FlowAnalyzeResponse(result,"분석완료");
    }

}
