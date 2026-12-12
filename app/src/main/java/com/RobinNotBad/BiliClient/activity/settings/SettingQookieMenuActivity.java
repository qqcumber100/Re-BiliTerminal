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
 * qookie 环形菜单设置（图纸 gen_wheel 轮盘式 / gen_fan 扇叶式，README ①）。
 *
 * <p>仅在 qookie 主题开启时，主菜单才会用环形布局。本页提供样式切换、触发方式、
 * 呼出是否遮盖内容、呼出灵敏度（数值项，题目旁显示默认值与当前值）。
 */
public class SettingQookieMenuActivity extends RefreshListActivity {

    /** 呼出灵敏度默认值（dp）。 */
    public static final int SENSITIVITY_DEFAULT = 24;

    public static List<SettingSection> buildSections(Context context) {
        List<SettingSection> list = new ArrayList<>();
        list.add(new SettingSection("title", "菜单样式", "", "", ""));
        list.add(new SettingSection("divider",
                "环形菜单仅在开启 qookie 主题后用于主菜单。单页最多 8 个按钮，超出自动翻页。",
                "", "", ""));

        //样式：0=轮盘式(gen_wheel)、1=扇叶式(gen_fan)，用数值项直接输入 0/1（简洁稳定）
        list.add(new SettingSection("input_int", "菜单样式",
                SharedPreferencesUtil.QOOKIE_MENU_STYLE,
                "0 = 轮盘式（图纸 gen_wheel）；1 = 扇叶式（图纸 gen_fan）。默认 0", "0"));

        //双击触发（README：松手不跳转，可设置为双击触发）
        list.add(new SettingSection("switch", "双击才跳转",
                SharedPreferencesUtil.QOOKIE_MENU_DOUBLE_TAP,
                "开启后单击仅选中，需双击同一按钮才跳转；默认关=单击跳转", "false"));

        //呼出隐藏页面内容（README：避免半透明重叠导致观感杂乱）
        list.add(new SettingSection("switch", "呼出时隐藏页面内容",
                SharedPreferencesUtil.QOOKIE_MENU_HIDE_CONTENT,
                "开启后呼出菜单遮盖底层内容；默认开", "true"));

        //呼出灵敏度（数值类：desc 同时给出默认值与当前值说明）
        list.add(new SettingSection("input_int", "呼出灵敏度",
                SharedPreferencesUtil.QOOKIE_MENU_SENSITIVITY,
                "滑动呼出的判定阈值，单位 dp；默认 " + SENSITIVITY_DEFAULT + "，越小越灵敏",
                String.valueOf(SENSITIVITY_DEFAULT)));
        return list;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setPageName("菜单样式");
        List<SettingSection> sections = buildSections(this);
        setAdapter(new SettingsAdapter(this, sections));
        scrollToSettingTitle(sections);
        setRefreshing(false);
    }
}
