package com.planchella.membership.enums;

public enum MembershipType {
    GUEST("guest"),
    MEMBER("memeber"),
    TOP_CONTRIBUTOR("top_contributor"),
    CREATOR("creator");

    private final String val;

    MembershipType(String val) {
        this.val = val;
    }

    public boolean canPost() {
        return this == MEMBER || this == TOP_CONTRIBUTOR || this == CREATOR;
    }
}
