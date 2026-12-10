package com.app.toaster.link.application.port.in;

import com.app.toaster.link.domain.Link;
import com.app.toaster.link.domain.LinkPreview;

/**
 * @param preview 아직 가져오지 못했으면 null
 */
public record LinkView(Link link, LinkPreview preview) {

    public String displayTitle() {
        if (link.title() != null) {
            return link.title();
        }
        if (preview != null && preview.title() != null) {
            return preview.title();
        }
        return link.url().host();
    }
}
