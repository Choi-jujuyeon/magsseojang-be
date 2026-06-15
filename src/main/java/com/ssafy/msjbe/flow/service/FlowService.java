package com.ssafy.msjbe.flow.service;

import com.ssafy.msjbe.flow.dto.FlowAnalyzeRequest;
import com.ssafy.msjbe.flow.dto.FlowAnalyzeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FlowService {

    //AI 분석하는 함수 만들기
    //분석 요청을 보내는 함수
    public FlowAnalyzeResponse analyze(FlowAnalyzeRequest req){

        //AI 호출예정
        return new FlowAnalyzeResponse("임시 요약", "임시 유형");
    }

}
