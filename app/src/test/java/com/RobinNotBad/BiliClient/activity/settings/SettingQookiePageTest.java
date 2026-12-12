package com.RobinNotBad.BiliClient.activity.settings;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import com.RobinNotBad.BiliClient.model.SettingSection;
import com.RobinNotBad.BiliClient.util.SharedPreferencesUtil;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** qookie「页面样式」设置页：首尾卡片滚到正中开关存在且默认开。 */
@RunWith(RobolectricTestRunner.class)
public class SettingQookiePageTest {

    @Test
    public void pageHasFirstLastCenterSwitch() {
        Context ctx = ApplicationProvider.getApplicationContext();
        List<SettingSection> s = SettingQookiePageActivity.buildSections(ctx);
        boolean found = false;
        for (SettingSection item : s) {
            if ("switch".equals(item.type)
                    && SharedPreferencesUtil.QOOKIE_FIRST_LAST_CENTER.equals(item.id)) {
                found = true;
                assertEquals("默认应开启", "true", item.defaultValue);
                assertEquals("首尾卡片滚到正中", item.name);
            }
        }
        assertTrue("页面样式页应含「首尾卡片滚到正中」开关", found);
    }
}
