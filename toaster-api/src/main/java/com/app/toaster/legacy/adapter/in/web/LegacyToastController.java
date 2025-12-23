package com.app.toaster.legacy.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.legacy.application.port.in.LegacyToast;
import com.app.toaster.legacy.application.port.in.LegacyToastUseCase;
import com.app.toaster.legacy.application.port.in.LegacyToastUseCase.ModifiedCategory;
import com.app.toaster.legacy.application.port.in.LegacyToastUseCase.ModifiedTitle;
import com.app.toaster.legacy.application.port.in.LegacyToastUseCase.ReadStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 구 앱의 토스트 = v2 링크. 같은 /toast 아래지만 "이주의 링크"(/toast/week)는 안내용이라 LegacyNoticeController 에 있다.
 */
@RestController
class LegacyToastController {

    private final LegacyToastUseCase legacyToastUseCase;

    LegacyToastController(LegacyToastUseCase legacyToastUseCase) {
        this.legacyToastUseCase = legacyToastUseCase;
    }

    @PostMapping("/toast/save")
    @ResponseStatus(HttpStatus.CREATED)
    LegacyResponse<Void> save(@CurrentUser AuthUser user, @RequestBody SaveRequest request) {
        legacyToastUseCase.save(user.userId(), request.linkUrl(), request.categoryId());
        return LegacyResponse.created("토스트 저장이 완료 되었습니다.");
    }

    @PatchMapping("/toast/is-read")
    LegacyResponse<ReadStatus> changeReadStatus(@CurrentUser AuthUser user, @Valid @RequestBody ReadRequest request) {
        return LegacyResponse.ok("열람여부 수정 완료",
                legacyToastUseCase.changeReadStatus(user.userId(), request.toastId(), request.isRead()));
    }

    @DeleteMapping("/toast/delete")
    LegacyResponse<Void> delete(@CurrentUser AuthUser user, @RequestParam long toastId) {
        legacyToastUseCase.delete(user.userId(), toastId);
        return LegacyResponse.ok("토스트 삭제 성공");
    }

    @PatchMapping("/toast/title")
    LegacyResponse<ModifiedTitle> rename(@CurrentUser AuthUser user, @Valid @RequestBody RenameRequest request) {
        return LegacyResponse.ok("토스트 제목 수정 성공",
                legacyToastUseCase.rename(user.userId(), request.toastId(), request.title()));
    }

    @PatchMapping("/toast/category")
    LegacyResponse<ModifiedCategory> move(@CurrentUser AuthUser user, @Valid @RequestBody MoveRequest request) {
        return LegacyResponse.ok("카테고리 이동 성공",
                legacyToastUseCase.move(user.userId(), request.toastId(), request.categoryId()));
    }

    @GetMapping("/toast/recent-saved")
    LegacyResponse<List<LegacyToast>> recentlySaved(@CurrentUser AuthUser user) {
        return LegacyResponse.ok("최근 저장한 토스트 조회 성공", legacyToastUseCase.recentlySaved(user.userId()));
    }

    record SaveRequest(String linkUrl, Long categoryId) {
    }

    record ReadRequest(@NotNull Long toastId, @NotNull Boolean isRead) {
    }

    record RenameRequest(@NotNull Long toastId, String title) {
    }

    record MoveRequest(@NotNull Long toastId, @NotNull Long categoryId) {
    }
}
