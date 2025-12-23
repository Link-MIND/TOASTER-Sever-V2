package com.app.toaster.legacy.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.legacy.application.port.in.LegacyCategoryUseCase;
import com.app.toaster.legacy.application.port.in.LegacyCategoryUseCase.Categories;
import com.app.toaster.legacy.application.port.in.LegacyCategoryUseCase.CategoryLinks;
import com.app.toaster.legacy.application.port.in.LegacyCategoryUseCase.Duplicated;
import com.app.toaster.legacy.application.port.in.LegacyCategoryUseCase.Filter;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 구 앱의 클립 = v2 컬렉션.
 */
@RestController
class LegacyCategoryController {

    private final LegacyCategoryUseCase legacyCategoryUseCase;

    LegacyCategoryController(LegacyCategoryUseCase legacyCategoryUseCase) {
        this.legacyCategoryUseCase = legacyCategoryUseCase;
    }

    @PostMapping("/category")
    @ResponseStatus(HttpStatus.CREATED)
    LegacyResponse<Void> create(@CurrentUser AuthUser user, @RequestBody CreateRequest request) {
        legacyCategoryUseCase.create(user.userId(), request.categoryTitle());
        return LegacyResponse.created("새 카테고리 추가 성공");
    }

    @DeleteMapping("/category")
    LegacyResponse<Void> delete(@CurrentUser AuthUser user, @RequestParam("deleteCategoryDto") List<Long> categoryIds) {
        legacyCategoryUseCase.delete(user.userId(), categoryIds);
        return LegacyResponse.ok("카테고리 삭제 성공");
    }

    @GetMapping("/category/all")
    LegacyResponse<Categories> all(@CurrentUser AuthUser user) {
        return LegacyResponse.ok("전체 카테고리 조회 성공", legacyCategoryUseCase.all(user.userId()));
    }

    @GetMapping("/category/check")
    LegacyResponse<Duplicated> checkDuplicated(@CurrentUser AuthUser user, @RequestParam("title") String title) {
        return LegacyResponse.ok("중복 여부 체크 성공", legacyCategoryUseCase.checkDuplicated(user.userId(), title));
    }

    @GetMapping("/category/{categoryId}")
    LegacyResponse<CategoryLinks> links(@CurrentUser AuthUser user, @PathVariable long categoryId,
                                        @RequestParam("filter") Filter filter) {
        return LegacyResponse.ok("세부 카테고리 조회 성공", legacyCategoryUseCase.links(user.userId(), categoryId, filter));
    }

    @PatchMapping("/category/priority")
    LegacyResponse<Void> move(@CurrentUser AuthUser user, @Valid @RequestBody MoveRequest request) {
        legacyCategoryUseCase.move(user.userId(), request.categoryId(), request.newPriority());
        return LegacyResponse.ok("카테고리 수정 완료");
    }

    @PatchMapping("/category/title")
    LegacyResponse<Void> rename(@CurrentUser AuthUser user, @Valid @RequestBody RenameRequest request) {
        legacyCategoryUseCase.rename(user.userId(), request.categoryId(), request.newTitle());
        return LegacyResponse.ok("카테고리 수정 완료");
    }

    record CreateRequest(String categoryTitle) {
    }

    record MoveRequest(@NotNull Long categoryId, @NotNull Integer newPriority) {
    }

    record RenameRequest(@NotNull Long categoryId, String newTitle) {
    }
}
