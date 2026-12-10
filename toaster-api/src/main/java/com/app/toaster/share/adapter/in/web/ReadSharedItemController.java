package com.app.toaster.share.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.share.application.port.in.ReadSharedItemUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 클라이언트가 아이템을 열 때 호출한다. 여러 번 호출해도 결과는 같다.
 */
@RestController
class ReadSharedItemController {

    private final ReadSharedItemUseCase readSharedItemUseCase;

    ReadSharedItemController(ReadSharedItemUseCase readSharedItemUseCase) {
        this.readSharedItemUseCase = readSharedItemUseCase;
    }

    @PostMapping("/api/v1/shared-collections/{collectionId}/items/{itemId}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void read(@CurrentUser AuthUser user, @PathVariable long collectionId, @PathVariable long itemId) {
        readSharedItemUseCase.read(user.userId(), collectionId, itemId);
    }
}
