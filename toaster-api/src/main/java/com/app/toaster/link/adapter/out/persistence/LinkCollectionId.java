package com.app.toaster.link.adapter.out.persistence;

import jakarta.persistence.Embeddable;
import java.io.Serializable;

@Embeddable
record LinkCollectionId(Long linkId, Long collectionId) implements Serializable {
}
