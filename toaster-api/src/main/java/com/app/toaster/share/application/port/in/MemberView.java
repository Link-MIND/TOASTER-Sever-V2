package com.app.toaster.share.application.port.in;

import com.app.toaster.share.domain.MemberRole;
import java.time.Instant;

public record MemberView(long userId, String nickname, MemberRole role, Instant joinedAt) {
}
