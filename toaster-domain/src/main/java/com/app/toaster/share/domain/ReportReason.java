package com.app.toaster.share.domain;

/**
 * 공용 아이템 신고 이유.
 */
public enum ReportReason {
    /** 광고·도배 */
    SPAM,
    /** 피싱·악성코드·사기 */
    PHISHING_OR_MALWARE,
    /** 음란·폭력·혐오 등 */
    INAPPROPRIATE,
    OTHER
}
