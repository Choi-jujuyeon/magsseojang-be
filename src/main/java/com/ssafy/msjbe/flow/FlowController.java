package com.ssafy.msjbe.flow;

import com.ssafy.msjbe.flow.dto.request.FlowAnalyzeRequest;
import com.ssafy.msjbe.flow.dto.request.FlowQuestionRequest;
import com.ssafy.msjbe.flow.dto.request.FlowSaveRequest;
import com.ssafy.msjbe.flow.dto.request.FlowUpdateRequest;
import com.ssafy.msjbe.flow.dto.response.*;
import com.ssafy.msjbe.flow.service.FlowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Flow", description = "감정 흐름 분석 / 기록 CRUD")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/flows")
@RequiredArgsConstructor
public class FlowController {
    private final FlowService flowService;

    @Operation(summary = "Dump 분석", description = "원문 텍스트를 분석해 segments/relations와 첫 질문을 생성한다. (인증 불필요)")
    @PostMapping("/analyze")
    public ResponseEntity<FlowAnalyzeResponse> analyze(@RequestBody FlowAnalyzeRequest req){
        FlowAnalyzeResponse resp = flowService.analyze(req);
        return ResponseEntity.ok(resp);
    }

    @Operation(summary = "후속 질문 생성", description = "이전 답변을 바탕으로 다음 질문을 생성한다. (인증 불필요)")
    @PostMapping("/question")
    public ResponseEntity<FlowQuestionResponse> question(@RequestBody FlowQuestionRequest req) {
        FlowQuestionResponse resp = flowService.askQuestion(req);
        return ResponseEntity.ok(resp);
    }

    @Operation(summary = "Flow 저장", description = "분석/질문이 끝난 최종 결과를 저장한다.")
    @PostMapping
    public ResponseEntity<FlowSaveResponse> save(
            @RequestBody FlowSaveRequest req,
            Authentication authentication) {

        Long flowId = flowService.save(req, authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new FlowSaveResponse(flowId));
    }

    @Operation(summary = "Flow 상세 조회", description = "본인 소유의 flow를 id로 조회한다.")
    @GetMapping("/{id}")
    public ResponseEntity<FlowDetailResponse> getDetail(
            @PathVariable Long id,
            Authentication authentication) {

        FlowDetailResponse resp = flowService.getDetail(id, authentication.getName());

        return ResponseEntity.ok(resp);
    }

    @Operation(summary = "Flow 삭제", description = "본인 소유의 flow를 삭제한다.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            Authentication authentication) {

        flowService.delete(id, authentication.getName());

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Flow 수정", description = "title, bookmarked만 부분 수정한다. (PATCH)")
    @PatchMapping("/{id}")
    public ResponseEntity<Void> update(
            @PathVariable Long id,
            @RequestBody FlowUpdateRequest request,
            Authentication authentication) {

        flowService.update(id, request, authentication.getName());

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "추천 행동 생성", description = "AI가 기록을 분석해 작은 행동 추천 3개를 반환한다.")
    @PostMapping("/{id}/recommend")
    public ResponseEntity<RecommendationResponse> recommend(
            @PathVariable Long id,
            Authentication authentication) {

        RecommendationResponse resp = flowService.getRecommendations(id, authentication.getName());
        return ResponseEntity.ok(resp);
    }

    @Operation(summary = "Flow 목록 조회", description = "키워드 검색, 북마크 필터, 페이지네이션을 지원한다.")
    @GetMapping
    public ResponseEntity<FlowListResponse> getList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String emotionCategory,
            @RequestParam(required = false) Boolean bookmarked,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication
    ) {
        FlowListResponse resp = flowService.getList(
                authentication.getName(),
                keyword,
                emotionCategory,
                bookmarked,
                page,
                size
        );

        return ResponseEntity.ok(resp);
    }
}