package com.app.toaster.link.adapter.in.web;

import com.app.toaster.common.web.AuthUser;
import com.app.toaster.common.web.CurrentUser;
import com.app.toaster.link.application.port.in.SaveLinkCommand;
import com.app.toaster.link.application.port.in.SaveLinkUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
class SaveLinkController {

    private final SaveLinkUseCase saveLinkUseCase;

    SaveLinkController(SaveLinkUseCase saveLinkUseCase) {
        this.saveLinkUseCase = saveLinkUseCase;
    }

    @PostMapping("/api/v1/links")
    LinkResponse save(@CurrentUser AuthUser user, @Valid @RequestBody SaveLinkRequest request) {
        return LinkResponse.from(saveLinkUseCase.save(new SaveLinkCommand(
                user.userId(), request.url(), request.title(), request.collectionIds())));
    }

    /**
     * @param collectionIds 저장하면서 바로 담을 컬렉션 (공유 시트에서 폴더 선택)
     */
    record SaveLinkRequest(
            @NotBlank @Size(max = 2048) String url,
            @Size(max = 200) String title,
            @Size(max = 20) Set<@NotNull Long> collectionIds
    ) {
    }
}
