package com.lqr.wechat.util;

import android.text.TextUtils;

import com.alibaba.fastjson.JSONException;
import com.lqr.wechat.R;
import com.lqr.wechat.manager.JsonManager;
import com.lqr.wechat.model.cache.UserCache;
import com.lqr.wechat.model.data.GroupNotificationMessageData;
import com.lqr.wechat.model.message.RedPacketMessage;

import java.util.ArrayList;
import java.util.List;

import io.rong.imlib.model.MessageContent;
import io.rong.message.FileMessage;
import io.rong.message.GroupNotificationMessage;
import io.rong.message.ImageMessage;
import io.rong.message.LocationMessage;
import io.rong.message.TextMessage;
import io.rong.message.VoiceMessage;

/**
 * Builds the one-line description shown for a message in the conversation list.
 */
public final class MessageSummaryUtils {

    private MessageSummaryUtils() {
    }

    public static String getSummary(MessageContent content) {
        if (content instanceof TextMessage) {
            return ((TextMessage) content).getContent();
        }
        if (content instanceof ImageMessage) {
            return bracket(R.string.picture);
        }
        if (content instanceof VoiceMessage) {
            return bracket(R.string.voice);
        }
        if (content instanceof FileMessage) {
            FileMessage fileMessage = (FileMessage) content;
            if (MediaFileUtils.isImageFileType(fileMessage.getName())) {
                return bracket(R.string.sticker);
            }
            if (MediaFileUtils.isVideoFileType(fileMessage.getName())) {
                return bracket(R.string.video);
            }
            return bracket(R.string.no_support_msg_type);
        }
        if (content instanceof LocationMessage) {
            return bracket(R.string.location);
        }
        if (content instanceof GroupNotificationMessage) {
            return getGroupNotificationSummary((GroupNotificationMessage) content);
        }
        if (content instanceof RedPacketMessage) {
            return bracket(R.string.wx_red_pack) + ((RedPacketMessage) content).getContent();
        }
        return "";
    }

    /**
     * Group notification text, also used by the message bubble.
     */
    public static String getGroupNotificationSummary(GroupNotificationMessage message) {
        try {
            GroupNotificationMessageData data = JsonManager.jsonToBean(message.getData(), GroupNotificationMessageData.class);
            String operation = message.getOperation();
            String currentUserId = UserCache.getId();
            boolean isOperatorSelf = currentUserId != null && currentUserId.equals(message.getOperatorUserId());
            String operatorName = isOperatorSelf ? UIUtils.getString(R.string.you) : data.getOperatorNickname();

            List<String> targetNames = new ArrayList<>();
            List<String> targetUserDisplayNames = data.getTargetUserDisplayNames();
            List<String> targetUserIds = data.getTargetUserIds();
            if (targetUserDisplayNames != null) {
                for (int i = 0; i < targetUserDisplayNames.size(); i++) {
                    boolean isTargetSelf = currentUserId != null && targetUserIds != null
                            && i < targetUserIds.size() && currentUserId.equals(targetUserIds.get(i));
                    String name = targetUserDisplayNames.get(i);
                    targetNames.add(isTargetSelf ? UIUtils.getString(R.string.you) : name == null ? "" : name);
                }
            }
            String targets = TextUtils.join("、", targetNames);

            if (operation.equalsIgnoreCase(GroupNotificationMessage.GROUP_OPERATION_CREATE)) {
                return UIUtils.getString(R.string.created_group, operatorName);
            }
            if (operation.equalsIgnoreCase(GroupNotificationMessage.GROUP_OPERATION_DISMISS)) {
                return operatorName + UIUtils.getString(R.string.dismiss_groups);
            }
            if (operation.equalsIgnoreCase(GroupNotificationMessage.GROUP_OPERATION_KICKED)) {
                return isOperatorSelf
                        ? UIUtils.getString(R.string.remove_group_member, operatorName, targets)
                        : UIUtils.getString(R.string.remove_self, targets, operatorName);
            }
            if (operation.equalsIgnoreCase(GroupNotificationMessage.GROUP_OPERATION_ADD)) {
                return UIUtils.getString(R.string.invitation, operatorName, targets);
            }
            if (operation.equalsIgnoreCase(GroupNotificationMessage.GROUP_OPERATION_QUIT)) {
                return operatorName + UIUtils.getString(R.string.quit_groups);
            }
            if (operation.equalsIgnoreCase(GroupNotificationMessage.GROUP_OPERATION_RENAME)) {
                return UIUtils.getString(R.string.change_group_name, operatorName, data.getTargetGroupName());
            }
        } catch (JSONException e) {
            LogUtils.e(TextUtils.isEmpty(message.getData()) ? "empty group notification" : "invalid group notification", e);
        }
        return "";
    }

    private static String bracket(int resId) {
        return UIUtils.getString(R.string.message_summary_bracket, UIUtils.getString(resId));
    }
}
