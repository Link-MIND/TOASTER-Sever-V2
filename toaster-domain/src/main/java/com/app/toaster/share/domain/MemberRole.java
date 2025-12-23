package com.app.toaster.share.domain;

/**
 * 선언 순서가 권한 순서다 (앞이 더 높다).
 */
public enum MemberRole {
    OWNER,
    EDITOR,
    VIEWER;

    public boolean canAddItems() {
        return this != VIEWER;
    }

    public boolean canManage() {
        return this == OWNER;
    }

    public boolean outranks(MemberRole other) {
        return ordinal() < other.ordinal();
    }
}
