package com.app.toaster.link.application.service;

import com.app.toaster.link.LinkSaveApi;
import com.app.toaster.link.application.port.in.SaveLinkCommand;
import com.app.toaster.link.application.port.in.SaveLinkUseCase;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
class LinkSaveApiService implements LinkSaveApi {

    private final SaveLinkUseCase saveLinkUseCase;

    LinkSaveApiService(SaveLinkUseCase saveLinkUseCase) {
        this.saveLinkUseCase = saveLinkUseCase;
    }

    @Override
    public long save(long ownerId, String url, String title) {
        return saveLinkUseCase.save(new SaveLinkCommand(ownerId, url, title, Set.of())).link().id();
    }
}
