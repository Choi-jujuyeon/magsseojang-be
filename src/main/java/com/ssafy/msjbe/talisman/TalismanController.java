package com.ssafy.msjbe.talisman;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.msjbe.common.CurrentUser;
import com.ssafy.msjbe.talisman.dto.ReceivedTalismanGroupResponse;
import com.ssafy.msjbe.talisman.dto.TalismanCreateRequest;
import com.ssafy.msjbe.talisman.dto.UnreadTalismanResponse;
import com.ssafy.msjbe.talisman.service.TalismanService;
import com.ssafy.msjbe.user.domain.User;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 부적(응원). 발송/부적북/안읽음/읽음. 모두 토큰 주인(나) 기준.
 */
@Tag(name = "Talisman", description = "부적(응원) 발송 / 수신")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/talismans")
@RequiredArgsConstructor
public class TalismanController {

    private final TalismanService talismanService;
    private final CurrentUser currentUser;

    @Operation(summary = "부적 보내기", description = "ACCEPTED 친구에게 발송. 같은 리포트 중복 발송 불가.")
    @PostMapping
    public ResponseEntity<Void> send(Authentication authentication,
                                     @Valid @RequestBody TalismanCreateRequest request) {
        User me = currentUser.get(authentication);
        talismanService.send(me, request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "받은 부적(부적북)",
            description = "하루에 1칸으로 묶어서 최신순 반환. senderCount>1 이면 '○○ 외 N명'으로 표시.")
    @GetMapping("/received")
    public ResponseEntity<List<ReceivedTalismanGroupResponse>> received(Authentication authentication) {
        Long meId = currentUser.id(authentication);
        return ResponseEntity.ok(talismanService.getReceivedGrouped(meId));
    }

    @Operation(summary = "안 읽은 부적", description = "개수 + 최신 목록(발송마다 계속 뜨는 새 부적 알림용).")
    @GetMapping("/unread")
    public ResponseEntity<UnreadTalismanResponse> unread(Authentication authentication) {
        Long meId = currentUser.id(authentication);
        return ResponseEntity.ok(talismanService.getUnread(meId));
    }

    @Operation(summary = "부적 읽음 처리(개별)", description = "부적 1건 읽음. 받는 사람 본인만 가능.")
    @PatchMapping("/{id}/read")
    public ResponseEntity<Void> read(Authentication authentication, @PathVariable Long id) {
        Long meId = currentUser.id(authentication);
        talismanService.markAsRead(meId, id);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "부적북 한 칸(하루치) 읽음 처리",
            description = "그 날 받은 부적을 한꺼번에 읽음 처리. date 형식: yyyy-MM-dd")
    @PatchMapping("/received/read")
    public ResponseEntity<Void> readDay(Authentication authentication,
                                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        Long meId = currentUser.id(authentication);
        talismanService.markDayAsRead(meId, date);
        return ResponseEntity.ok().build();
    }
}
