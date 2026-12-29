package com.lqr.wechat.ui.adapter;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import com.lqr.wechat.ui.base.BaseFragment;

import java.util.List;

/**
 * @创建者 GitLqr
 * @描述 通用的ViewPager适配器(FragmentPagerAdapter)
 */
public class CommonFragmentPagerAdapter extends FragmentPagerAdapter {

    private final List<BaseFragment> mFragments;

    public CommonFragmentPagerAdapter(FragmentManager fm, List<BaseFragment> fragments) {
        super(fm);
        mFragments = fragments;
    }

    @Override
    public Fragment getItem(int position) {
        return mFragments.get(position);
    }

    @Override
    public int getCount() {
        return mFragments != null ? mFragments.size() : 0;
    }
}
