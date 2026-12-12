package com.RobinNotBad.BiliClient.ui.widget;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * qookie 环形菜单图纸几何回归（gen_第12次修正.py / gen_wheel、gen_fan）。
 * 逐点核对设计域常量与图纸一致，避免后续误改按钮尺寸/位置。
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class WheelMenuViewTest {

    @Test
    public void wheelGeometryMatchesBlueprint() {
        // 圆屏 R=175、外双线 R-8=167
        assertEquals(440f, WheelMenuView.DESIGN, 0f);
        assertEquals(220f, WheelMenuView.CENTER, 0f);
        assertEquals(175f, WheelMenuView.R_OUT, 0f);
        assertEquals(167f, WheelMenuView.R_INNER_LINE, 0f);
        // 8 按钮：中径 111、半径 38、45° 均分、起始 -90°
        assertEquals(8, WheelMenuView.BUTTON_COUNT);
        assertEquals(111f, WheelMenuView.BUTTON_RING, 0f);
        assertEquals(38f, WheelMenuView.BUTTON_R, 0f);
        assertEquals(45f, WheelMenuView.STEP_ANGLE, 0f);
        assertEquals(-90f, WheelMenuView.START_ANGLE, 0f);
        // 内缘 111-38=73 > 取消键 56；外缘 111+38=149 < 内线 167（不越界）
        assertTrue(WheelMenuView.BUTTON_RING - WheelMenuView.BUTTON_R > WheelMenuView.CANCEL_R);
        assertTrue(WheelMenuView.BUTTON_RING + WheelMenuView.BUTTON_R < WheelMenuView.R_INNER_LINE);
    }

    @Test
    public void cancelKeyGeometryMatchesBlueprint() {
        assertEquals(56f, WheelMenuView.CANCEL_R, 0f);
        assertEquals(48f, WheelMenuView.CANCEL_INNER_R, 0f);
        assertEquals(27f, WheelMenuView.CANCEL_X, 0f);
        // 图标缩放 1.25 * ICON_SCALE(1.15)
        assertEquals(1.4375f, WheelMenuView.ICON_SCALE, 0.0001f);
    }

    @Test
    public void fanStyleUsesBlueprintRing() {
        assertEquals(112f, WheelMenuView.FAN_RING, 0f);
        assertEquals(0, WheelMenuView.STYLE_WHEEL);
        assertEquals(1, WheelMenuView.STYLE_FAN);
    }

    @Test
    public void eightButtonsWithinScreen() {
        // 8 个按钮中心距屏心均为 111，相邻夹角 45°，落在 R=175 圆屏内
        for (int i = 0; i < WheelMenuView.BUTTON_COUNT; i++) {
            double a = Math.toRadians(WheelMenuView.START_ANGLE + i * WheelMenuView.STEP_ANGLE);
            float bx = (float) (WheelMenuView.BUTTON_RING * Math.cos(a));
            float by = (float) (WheelMenuView.BUTTON_RING * Math.sin(a));
            double dist = Math.hypot(bx, by);
            assertEquals(WheelMenuView.BUTTON_RING, dist, 0.01f);
            assertTrue(dist + WheelMenuView.BUTTON_R < WheelMenuView.R_OUT);
        }
    }
}
