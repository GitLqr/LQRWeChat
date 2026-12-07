package com.lqr.wechat.app;

/**
 * Intent extra keys shared between activities.
 */
public final class IntentKeys {

    private IntentKeys() {
    }

    // Session
    public static final String SESSION_ID = "sessionId";
    public static final String SESSION_TYPE = "sessionType";

    // User
    public static final String USER_ID = "userId";
    public static final String USER_INFO = "userInfo";

    // Group
    public static final String GROUP_ID = "groupId";
    public static final String GROUP_NAME = "group_name";
    public static final String SELECTED_MEMBER = "selectedMember";
    public static final String SELECTED_IDS = "selectedIds";

    // Image and web
    public static final String URL = "url";
    public static final String TITLE = "title";
    public static final String PATH = "path";
    public static final String TAKE_PHOTO = "take_photo";
    public static final String LOCATION = "location";
}
