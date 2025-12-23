package com.app.toaster.share.adapter.out.persistence;

import jakarta.persistence.Embeddable;
import java.io.Serializable;

@Embeddable
record SharedItemReadId(Long itemId, Long userId) implements Serializable {
}
