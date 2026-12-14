package com.gamecommunity.common;

/**
 * 全局常量。
 */
public final class Constants {

    private Constants() {
    }

    public static final String TARGET_NEWS = "NEWS";
    public static final String TARGET_GUIDE = "GUIDE";
    public static final String TARGET_POST = "POST";

    public static final int CONTENT_PENDING = 0;
    public static final int CONTENT_PUBLISHED = 1;
    public static final int CONTENT_REJECTED = 2;
    public static final int CONTENT_OFFLINE = 3;

    public static final int NEWS_DRAFT = 0;
    public static final int NEWS_PUBLISHED = 1;
    public static final int NEWS_OFFLINE = 2;

    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";

    public static final String ACTION_APPROVE = "APPROVE";
    public static final String ACTION_REJECT = "REJECT";
    public static final String ACTION_OFFLINE = "OFFLINE";
    public static final String ACTION_RESTORE = "RESTORE";
    public static final String ACTION_CREATE = "CREATE";
    public static final String ACTION_UPDATE = "UPDATE";
    public static final String ACTION_DELETE = "DELETE";
}
