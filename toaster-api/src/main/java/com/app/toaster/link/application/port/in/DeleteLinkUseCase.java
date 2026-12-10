package com.app.toaster.link.application.port.in;

public interface DeleteLinkUseCase {

    void delete(long ownerId, long linkId);
}
