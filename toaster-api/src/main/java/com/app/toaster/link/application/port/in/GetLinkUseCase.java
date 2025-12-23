package com.app.toaster.link.application.port.in;

public interface GetLinkUseCase {

    LinkView getLink(long ownerId, long linkId);
}
