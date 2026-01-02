package com.app.toaster.share.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.share.application.port.in.ReportSharedItemUseCase;
import com.app.toaster.share.application.port.in.ReportSharedItemUseCase.ReportResult;
import com.app.toaster.share.domain.ReportReason;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ReportSharedItemController {

    private final ReportSharedItemUseCase reportSharedItemUseCase;

    ReportSharedItemController(ReportSharedItemUseCase reportSharedItemUseCase) {
        this.reportSharedItemUseCase = reportSharedItemUseCase;
    }

    @PostMapping("/api/v1/shared-collections/{collectionId}/items/{itemId}/reports")
    ReportResult report(@CurrentUser AuthUser user, @PathVariable long collectionId, @PathVariable long itemId,
                        @Valid @RequestBody ReportRequest request) {
        return reportSharedItemUseCase.report(user.userId(), collectionId, itemId, request.reason());
    }

    record ReportRequest(@NotNull ReportReason reason) {
    }
}
