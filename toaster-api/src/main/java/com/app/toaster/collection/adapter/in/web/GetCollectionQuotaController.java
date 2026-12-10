package com.app.toaster.collection.adapter.in.web;

import com.app.toaster.collection.CollectionApi.Quota;
import com.app.toaster.collection.application.port.in.GetCollectionQuotaUseCase;
import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class GetCollectionQuotaController {

    private final GetCollectionQuotaUseCase getCollectionQuotaUseCase;

    GetCollectionQuotaController(GetCollectionQuotaUseCase getCollectionQuotaUseCase) {
        this.getCollectionQuotaUseCase = getCollectionQuotaUseCase;
    }

    /**
     * {used, limit, max}. 기본 10개, 리워드 광고 한 번에 +5, 최대 200.
     */
    @GetMapping("/api/v1/collections/quota")
    Quota getQuota(@CurrentUser AuthUser user) {
        return getCollectionQuotaUseCase.getQuota(user.userId());
    }
}
