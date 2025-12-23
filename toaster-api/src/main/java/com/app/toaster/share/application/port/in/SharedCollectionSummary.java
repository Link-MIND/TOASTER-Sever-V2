package com.app.toaster.share.application.port.in;

import com.app.toaster.share.domain.MemberRole;
import com.app.toaster.share.domain.SharedCollection;

public record SharedCollectionSummary(SharedCollection collection, MemberRole myRole, int memberCount) {
}
