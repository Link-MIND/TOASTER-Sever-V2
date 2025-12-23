package com.app.toaster.share.application.port.out;

import com.app.toaster.share.domain.Invite;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface InvitePort {

    Optional<Invite> findByToken(String token);

    Optional<Invite> findById(long inviteId);

    List<Invite> findActiveByCollection(long collectionId);

    Invite save(Invite invite);

    void revokeAllActive(long collectionId, Instant now);
}
