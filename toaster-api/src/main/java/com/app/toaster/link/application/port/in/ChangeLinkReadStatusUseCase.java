package com.app.toaster.link.application.port.in;

public interface ChangeLinkReadStatusUseCase {

    void changeReadStatus(long ownerId, long linkId, boolean read);
}
