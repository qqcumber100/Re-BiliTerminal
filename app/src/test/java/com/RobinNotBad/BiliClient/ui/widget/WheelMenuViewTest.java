package com.RobinNotBad.BiliClient.ui.widget;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.view.MotionEvent;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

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

    // —— 交互：仅点击跳转，长按不跳转，长按拖动显示悬停名称 ——
    private static WheelMenuView viewWith(int size, final List<String> clicked) {
        WheelMenuView v = new WheelMenuView(org.robolectric.RuntimeEnvironment.getApplication());
        v.layout(0, 0, size, size);
        List<WheelMenuView.WheelItem> items = new ArrayList<>();
        for (int i = 0; i < 8; i++) items.add(new WheelMenuView.WheelItem("k" + i, "按钮" + i, 0));
        v.setItems(items);
        v.setListener(new WheelMenuView.Listener() {
            @Override public void onItemClick(String key) { clicked.add(key); }
            @Override public void onCancel() { }
        });
        return v;
    }

    /** 按钮 i 中心像素坐标（size=440、圆心 220、scale 含放大系数）。 */
    private static float[] btnXY(int i) {
        double a = Math.toRadians(WheelMenuView.START_ANGLE + i * WheelMenuView.STEP_ANGLE);
        float s = 440f / WheelMenuView.DESIGN * WheelMenuView.MENU_SCALE_BOOST;
        return new float[]{
                WheelMenuView.CENTER + (float) (WheelMenuView.BUTTON_RING * Math.cos(a)) * s,
                WheelMenuView.CENTER + (float) (WheelMenuView.BUTTON_RING * Math.sin(a)) * s};
    }

    @Test
    public void shortClickJumps() {
        List<String> clicked = new ArrayList<>();
        WheelMenuView v = viewWith(440, clicked);
        float[] p = btnXY(0);
        v.dispatchTouchEvent(MotionEvent.obtain(0, 0, MotionEvent.ACTION_DOWN, p[0], p[1], 0));
        v.dispatchTouchEvent(MotionEvent.obtain(0, 50, MotionEvent.ACTION_UP, p[0], p[1], 0));
        assertEquals(1, clicked.size());
        assertEquals("k0", clicked.get(0));
    }

    @Test
    public void longPressDoesNotJump() {
        List<String> clicked = new ArrayList<>();
        WheelMenuView v = viewWith(440, clicked);
        float[] p = btnXY(0);
        v.dispatchTouchEvent(MotionEvent.obtain(0, 0, MotionEvent.ACTION_DOWN, p[0], p[1], 0));
        // 长按超过阈值
        v.dispatchTouchEvent(MotionEvent.obtain(0, 500, MotionEvent.ACTION_UP, p[0], p[1], 0));
        assertTrue("长按不应跳转", clicked.isEmpty());
    }

    @Test
    public void longPressDragShowsHoverNameButNoJump() {
        List<String> clicked = new ArrayList<>();
        WheelMenuView v = viewWith(440, clicked);
        float[] a = btnXY(0), b = btnXY(2);
        v.dispatchTouchEvent(MotionEvent.obtain(0, 0, MotionEvent.ACTION_DOWN, a[0], a[1], 0));
        // 长按时拖到另一个按钮
        v.dispatchTouchEvent(MotionEvent.obtain(0, 500, MotionEvent.ACTION_MOVE, b[0], b[1], 0));
        assertTrue("长按拖动应显示悬停名称", v.isLongPressMode());
        assertEquals("按钮2", v.getSelectedLabel());
        v.dispatchTouchEvent(MotionEvent.obtain(0, 600, MotionEvent.ACTION_UP, b[0], b[1], 0));
        assertTrue("长按拖动不应跳转", clicked.isEmpty());
    }

    // —— qookie 增强：按压反馈 + 未读红点 ——
    @Test
    public void pressShowsFeedbackAndClearsOnUp() {
        List<String> clicked = new ArrayList<>();
        WheelMenuView v = viewWith(440, clicked);
        float[] p = btnXY(3);
        v.dispatchTouchEvent(MotionEvent.obtain(0, 0, MotionEvent.ACTION_DOWN, p[0], p[1], 0));
        assertEquals("按下应高亮当前按钮", 3, v.getPressedIndex());
        v.dispatchTouchEvent(MotionEvent.obtain(0, 50, MotionEvent.ACTION_UP, p[0], p[1], 0));
        assertEquals("抬起后按压反馈清除", -1, v.getPressedIndex());
    }

    @Test
    public void cancelKeyPressFeedback() {
        List<String> clicked = new ArrayList<>();
        WheelMenuView v = viewWith(440, clicked);
        //圆心即取消键
        v.dispatchTouchEvent(MotionEvent.obtain(0, 0, MotionEvent.ACTION_DOWN,
                WheelMenuView.CENTER, WheelMenuView.CENTER, 0));
        assertTrue("按下取消键应有按压态", v.isPressedCancel());
        v.dispatchTouchEvent(MotionEvent.obtain(0, 50, MotionEvent.ACTION_CANCEL,
                WheelMenuView.CENTER, WheelMenuView.CENTER, 0));
        assertTrue("取消后按压态清除", !v.isPressedCancel());
    }

    @Test
    public void setBadgeUpdatesItemWithoutCrash() {
        List<String> clicked = new ArrayList<>();
        WheelMenuView v = viewWith(440, clicked);
        v.setBadge("k1", 12);
        v.setBadge("dynamic", 5); // key 不存在也不应崩
        v.invalidate();
        assertTrue(true);
    }
}
