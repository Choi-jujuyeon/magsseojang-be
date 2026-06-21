package com.ssafy.msjbe.flow;


import com.ssafy.msjbe.flow.dto.FlowAnalyzeRequest;
import com.ssafy.msjbe.flow.dto.FlowAnalyzeResponse;
import com.ssafy.msjbe.flow.dto.FlowQuestionRequest;
import com.ssafy.msjbe.flow.dto.FlowQuestionResponse;
import com.ssafy.msjbe.flow.service.FlowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/flows")
@RequiredArgsConstructor
public class FlowController {
    private final FlowService flowService;

    //POST 요청 받을 메서드 만들기
    @PostMapping("/analyze")
    public ResponseEntity<FlowAnalyzeResponse> analyze(@RequestBody FlowAnalyzeRequest req){
        FlowAnalyzeResponse resp = flowService.analyze(req);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/question")
    public ResponseEntity<FlowQuestionResponse> question(@RequestBody FlowQuestionRequest req) {
        FlowQuestionResponse resp = flowService.askQuestion(req);
        return ResponseEntity.ok(resp);
    }
}
