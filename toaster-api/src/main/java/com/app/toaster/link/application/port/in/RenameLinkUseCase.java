package com.app.toaster.link.application.port.in;

public interface RenameLinkUseCase {

    void rename(long ownerId, long linkId, String title);
}
