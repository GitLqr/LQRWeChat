package com.lqr.wechat.ui.adapter;

import android.content.Context;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.lqr.ninegridimageview.LQRNineGridImageViewAdapter;
import com.lqr.wechat.db.model.GroupMember;

/**
 * Loads a group member portrait for the nine-grid avatar view.
 */
public class GroupPortraitAdapter extends LQRNineGridImageViewAdapter<GroupMember> {

    @Override
    protected void onDisplayImage(Context context, ImageView imageView, GroupMember groupMember) {
        Glide.with(context).load(groupMember.getPortraitUri()).centerCrop().into(imageView);
    }
}
