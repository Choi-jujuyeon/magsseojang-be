package com.ssafy.msjbe.flow;


import com.ssafy.msjbe.flow.dto.*;
import com.ssafy.msjbe.flow.service.FlowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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

    @PostMapping
    public ResponseEntity<FlowSaveResponse> save(
            @RequestBody FlowSaveRequest req,
            Authentication authentication) {

        Long flowId = flowService.save(req, authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new FlowSaveResponse(flowId));
    }
}
