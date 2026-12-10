package com.app.toaster.share.adapter.out.persistence;

import jakarta.persistence.Embeddable;
import java.io.Serializable;

@Embeddable
record SharedMemberId(Long collectionId, Long userId) implements Serializable {
}
