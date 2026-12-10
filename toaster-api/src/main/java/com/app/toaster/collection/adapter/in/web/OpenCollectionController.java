package com.app.toaster.collection.adapter.in.web;

import com.app.toaster.collection.application.port.in.OpenCollectionUseCase;
import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 클라이언트가 컬렉션 화면을 열 때 호출한다 ("최근 열어본 순" 정렬용).
 * 조회(GET)에 쓰기를 섞지 않으려고 별도 API 로 뒀다.
 */
@RestController
class OpenCollectionController {

    private final OpenCollectionUseCase openCollectionUseCase;

    OpenCollectionController(OpenCollectionUseCase openCollectionUseCase) {
        this.openCollectionUseCase = openCollectionUseCase;
    }

    @PostMapping("/api/v1/collections/{collectionId}/open")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void open(@CurrentUser AuthUser user, @PathVariable long collectionId) {
        openCollectionUseCase.open(user.userId(), collectionId);
    }
}
