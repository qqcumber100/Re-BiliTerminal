package com.RobinNotBad.BiliClient.activity.settings;

import android.content.Context;
import android.os.Bundle;

import com.RobinNotBad.BiliClient.activity.base.RefreshListActivity;
import com.RobinNotBad.BiliClient.adapter.SettingsAdapter;
import com.RobinNotBad.BiliClient.model.SettingSection;
import com.RobinNotBad.BiliClient.util.SharedPreferencesUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * qookie 页面样式设置：让列表首个/末个卡片也能滚动到屏幕正中。
 *
 * <p>圆屏上列表首尾卡片会被圆弧裁掉一角；开启本项后，给列表上下加一段padding
 * 并允许卡片滚入其中，首卡与末卡都能到正中。作用于推荐、设置、评论、视频详情
 * 相关列表及所有同类列表页，仅 qookie 主题开启时生效。
 */
public class SettingQookiePageActivity extends RefreshListActivity {

    public static List<SettingSection> buildSections(Context context) {
        List<SettingSection> list = new ArrayList<>();
        list.add(new SettingSection("title", "页面样式", "", "", ""));
        list.add(new SettingSection("divider",
                "以下设置仅在开启 qookie 主题时生效，改后重进对应页面生效。",
                "", "", ""));
        list.add(new SettingSection("switch", "首尾卡片滚到正中",
                SharedPreferencesUtil.QOOKIE_FIRST_LAST_CENTER,
                "开启后列表第一个和最后一个卡片也能滚动到屏幕正中，避免圆屏裁剪首尾卡片；默认开",
                "true"));
        return list;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setPageName("页面样式");
        List<SettingSection> sections = buildSections(this);
        setAdapter(new SettingsAdapter(this, sections));
        scrollToSettingTitle(sections);
        setRefreshing(false);
    }
}
