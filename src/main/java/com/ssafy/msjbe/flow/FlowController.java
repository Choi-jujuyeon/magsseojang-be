package com.ssafy.msjbe.flow;


import com.ssafy.msjbe.flow.dto.request.FlowAnalyzeRequest;
import com.ssafy.msjbe.flow.dto.request.FlowQuestionRequest;
import com.ssafy.msjbe.flow.dto.request.FlowSaveRequest;
import com.ssafy.msjbe.flow.dto.request.FlowUpdateRequest;
import com.ssafy.msjbe.flow.dto.response.*;
import com.ssafy.msjbe.flow.service.FlowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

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
    @GetMapping("/{id}")
    public ResponseEntity<FlowDetailResponse> getDetail(
            @PathVariable Long id,
            Authentication authentication) {

        FlowDetailResponse resp = flowService.getDetail(id, authentication.getName());

        return ResponseEntity.ok(resp);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            Authentication authentication) {

        flowService.delete(id, authentication.getName());

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Void> update(
            @PathVariable Long id,
            @RequestBody FlowUpdateRequest request,
            Authentication authentication) {

        flowService.update(id, request, authentication.getName());

        return ResponseEntity.noContent().build();
    }
    @GetMapping
    public ResponseEntity<FlowListResponse> getList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean bookmarked,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        FlowListResponse resp = flowService.getList(
                authentication.getName(),
                keyword,
                bookmarked,
                page,
                size
        );

        return ResponseEntity.ok(resp);
    }


}
