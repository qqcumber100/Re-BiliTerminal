package com.RobinNotBad.BiliClient.ui.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import com.RobinNotBad.BiliClient.ui.theme.ThemeManager;

import java.util.ArrayList;
import java.util.List;

/**
 * qookie 环形主菜单（-UI- 图纸 gen_第12次修正.py / gen_wheel() 轮盘式、gen_fan() 扇叶式）。
 *
 * <p>设计域 440×440、圆屏圆心 (220,220)、R=175。几何严格按图纸逐点还原：
 * <pre>
 *   外圈双线：circle(R=175) 主色 + circle(R-8=167) 次色
 *   8 按钮：中径 rr=111，角度 -90+i*45，按钮半径 br=38，图标 place(f,x,y,1.25)
 *   中心取消键：circle(56) 主色 + circle(48) 次色，两条对角线 ±27（X）
 * </pre>
 * 扇叶式（gen_fan）：外圈双线相同，8 等分径向分隔线（分界在扇区间 +22.5°），
 * 图标置中径 112、scale 1.35，中心取消键 rin=56。
 *
 * <p>呼出后铺满并遮盖页面内容（README ①）。单击/双击由 {@link #setDoubleTap(boolean)} 决定，
 * 选中按钮时把名称显示在中心取消键处（README 选中反馈）。
 */
public class WheelMenuView extends View {

    // —— 图纸设计域常量（供测试断言）——
    public static final float DESIGN = 440f;
    public static final float CENTER = 220f;
    public static final float R_OUT = 175f;
    public static final float R_INNER_LINE = 167f;    // R-8
    public static final float BUTTON_RING = 111f;     // 轮盘按钮中径
    public static final float BUTTON_R = 38f;         // 轮盘按钮半径
    public static final float FAN_RING = 112f;        // 扇叶图标中径
    public static final int BUTTON_COUNT = 8;
    public static final float START_ANGLE = -90f;
    public static final float STEP_ANGLE = 45f;
    public static final float CANCEL_R = 56f;         // 中心取消键半径
    public static final float CANCEL_INNER_R = 48f;   // 取消键内圈次线
    public static final float CANCEL_X = 27f;         // 取消键 X 半长
    public static final float ICON_SCALE = 1.4375f;   // 1.25 * ICON_SCALE(1.15)

    public static final int STYLE_WHEEL = 0; // gen_wheel 轮盘式
    public static final int STYLE_FAN = 1;   // gen_fan 扇叶式

    public static class WheelItem {
        public final String key;
        public final String label;
        public WheelItem(String key, String label) {
            this.key = key;
            this.label = label;
        }
    }

    public interface Listener {
        void onItemClick(String key);
        void onCancel();
    }

    private final List<WheelItem> items = new ArrayList<>();
    private Listener listener;
    private int style = STYLE_WHEEL;
    private boolean doubleTap = false;

    private int hoverIndex = -1;     // 当前按下/选中的按钮，-1=无
    private boolean cancelHover = false;
    private String selectedLabel = "";
    private long lastTapTime;
    private String lastTapKey;

    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint light = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public WheelMenuView(Context context) { super(context); init(); }
    public WheelMenuView(Context context, @Nullable AttributeSet attrs) { super(context, attrs); init(); }
    public WheelMenuView(Context context, @Nullable AttributeSet attrs, int defStyle) { super(context, attrs, defStyle); init(); }

    private void init() {
        int primary = ThemeManager.getPrimary();
        main.setStyle(Paint.Style.STROKE);
        main.setColor(primary);
        main.setStrokeWidth(2.6f);
        main.setStrokeCap(Paint.Cap.ROUND);
        main.setStrokeJoin(Paint.Join.ROUND);
        light.setStyle(Paint.Style.STROKE);
        light.setColor(primary);
        light.setAlpha(150);
        light.setStrokeWidth(1.6f);
        light.setStrokeCap(Paint.Cap.ROUND);
        light.setStrokeJoin(Paint.Join.ROUND);
        labelPaint.setColor(0xFFFFFFFF);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(11f * getResources().getDisplayMetrics().density);
    }

    public void setItems(List<WheelItem> list) {
        items.clear();
        if (list != null) items.addAll(list);
        hoverIndex = -1;
        selectedLabel = "";
        invalidate();
    }

    public void setListener(Listener l) { this.listener = l; }
    public void setStyle(int s) { this.style = (s == STYLE_FAN) ? STYLE_FAN : STYLE_WHEEL; invalidate(); }
    public void setDoubleTap(boolean b) { this.doubleTap = b; }

    /** 设计域→像素的等比缩放与圆心（取较短边居中）。 */
    private float scale() { return Math.min(getWidth(), getHeight()) / DESIGN; }
    private float cx() { return getWidth() / 2f; }
    private float cy() { return getHeight() / 2f; }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (getWidth() <= 0 || getHeight() <= 0) return;
        float s = scale(), ox = cx(), cy0 = cy();

        // 外圈双线（R=175 / R-8=167）
        canvas.drawCircle(ox, cy0, R_OUT * s, main);
        canvas.drawCircle(ox, cy0, R_INNER_LINE * s, light);

        int n = Math.min(items.size(), BUTTON_COUNT);
        float ring = (style == STYLE_FAN) ? FAN_RING : BUTTON_RING;

        if (style == STYLE_FAN) {
            // 扇叶式：8 等分径向分隔线，分界在扇区之间（START + i*45 + 22.5）
            for (int i = 0; i < BUTTON_COUNT; i++) {
                double a = Math.toRadians(START_ANGLE + i * STEP_ANGLE + STEP_ANGLE / 2f);
                float ix = ox + (float) (CANCEL_R * Math.cos(a)) * s;
                float iy = cy0 + (float) (CANCEL_R * Math.sin(a)) * s;
                float ix2 = ox + (float) (R_INNER_LINE * Math.cos(a)) * s;
                float iy2 = cy0 + (float) (R_INNER_LINE * Math.sin(a)) * s;
                canvas.drawLine(ix, iy, ix2, iy2, light);
            }
        }

        for (int i = 0; i < n; i++) {
            double a = Math.toRadians(START_ANGLE + i * STEP_ANGLE);
            float bx = ox + (float) (ring * Math.cos(a)) * s;
            float by = cy0 + (float) (ring * Math.sin(a)) * s;
            if (style == STYLE_WHEEL) {
                // 轮盘式：描边圆钮（半径 38），选中态加粗底色环
                canvas.drawCircle(bx, by, BUTTON_R * s, (i == hoverIndex) ? main : light);
            }
            float iconS = (style == STYLE_FAN ? 1.35f : ICON_SCALE) * s;
            drawIcon(canvas, items.get(i).key, bx, by, iconS);
            if (i == hoverIndex) selectedLabel = items.get(i).label;
        }

        // 中心取消键：外圆 R56 + 内圈 R48 + X(±27)
        canvas.drawCircle(ox, cy0, CANCEL_R * s, main);
        canvas.drawCircle(ox, cy0, CANCEL_INNER_R * s, light);
        float x = CANCEL_X * s;
        if (hoverIndex < 0) {
            // 无选中：绘制图纸的 X 取消键
            canvas.drawLine(ox - x, cy0 - x, ox + x, cy0 + x, main);
            canvas.drawLine(ox - x, cy0 + x, ox + x, cy0 - x, main);
        } else if (!selectedLabel.isEmpty()) {
            // 选中反馈（README）：在关闭按钮处显示当前按钮名称
            Paint.FontMetrics fm = labelPaint.getFontMetrics();
            float base = cy0 - (fm.ascent + fm.descent) / 2f;
            canvas.drawText(selectedLabel, ox, base, labelPaint);
        }
    }

    /**
     * 以图纸线稿风格绘制图标：坐标以 (0,0) 为中心、约 ±8 单位，整体乘 iconS。
     * 覆盖图纸 gen_wheel 的 8 类（home/search/gear/download/more/login/chat/person）
     * 及翻页键，与主菜单 key 对齐。
     */
    private void drawIcon(Canvas c, String key, float bx, float by, float k) {
        Paint p = main;
        switch (key == null ? "" : key) {
            case "recommend": // ico_home：屋顶 + 房身 + 门
                c.drawLine(bx - 7*k, by - 1*k, bx, by - 7*k, p);
                c.drawLine(bx, by - 7*k, bx + 7*k, by - 1*k, p);
                c.drawLine(bx - 5*k, by - 2*k, bx - 5*k, by + 6*k, p);
                c.drawLine(bx - 5*k, by + 6*k, bx + 5*k, by + 6*k, p);
                c.drawLine(bx + 5*k, by + 6*k, bx + 5*k, by - 2*k, p);
                c.drawLine(bx - 1.5f*k, by + 6*k, bx - 1.5f*k, by + 1*k, p);
                c.drawLine(bx + 1.5f*k, by + 1*k, bx + 1.5f*k, by + 6*k, p);
                c.drawLine(bx - 1.5f*k, by + 1*k, bx + 1.5f*k, by + 1*k, p);
                break;
            case "search": // ico_search：放大镜
                c.drawCircle(bx - 2*k, by - 2*k, 5*k, p);
                c.drawLine(bx + 2*k, by + 2*k, bx + 7*k, by + 7*k, p);
                break;
            case "settings": // ico_gear：中心圆 + 8 条齿
                c.drawCircle(bx, by, 3*k, p);
                for (int i = 0; i < 8; i++) {
                    double a = Math.toRadians(i * 45);
                    c.drawLine(bx + (float)(5*k*Math.cos(a)), by + (float)(5*k*Math.sin(a)),
                            bx + (float)(8*k*Math.cos(a)), by + (float)(8*k*Math.sin(a)), p);
                }
                break;
            case "local": // ico_download：下箭头 + 底线
                c.drawLine(bx, by - 7*k, bx, by + 3*k, p);
                c.drawLine(bx - 4*k, by - 1*k, bx, by + 3*k, p);
                c.drawLine(bx, by + 3*k, bx + 4*k, by - 1*k, p);
                c.drawLine(bx - 7*k, by + 6*k, bx + 7*k, by + 6*k, p);
                break;
            case "more": // ico_more：九点
                for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++)
                    c.drawCircle(bx + dx*4*k, by + dy*4*k, 1.3f*k, p);
                break;
            case "login": // ico_login：门 + 进入箭头
                c.drawLine(bx - 2*k, by - 7*k, bx - 6*k, by - 7*k, p);
                c.drawLine(bx - 6*k, by - 7*k, bx - 6*k, by + 7*k, p);
                c.drawLine(bx - 6*k, by + 7*k, bx - 2*k, by + 7*k, p);
                c.drawLine(bx - 3*k, by, bx + 6*k, by, p);
                c.drawLine(bx + 3*k, by - 3*k, bx + 6*k, by, p);
                c.drawLine(bx + 6*k, by, bx + 3*k, by + 3*k, p);
                break;
            case "message": // ico_chat：对话框 + 三点
                c.drawLine(bx - 7*k, by - 5*k, bx + 7*k, by - 5*k, p);
                c.drawLine(bx + 7*k, by - 5*k, bx + 7*k, by + 3*k, p);
                c.drawLine(bx + 7*k, by + 3*k, bx - 2*k, by + 3*k, p);
                c.drawLine(bx - 2*k, by + 3*k, bx - 6*k, by + 7*k, p);
                c.drawLine(bx - 6*k, by + 7*k, bx - 6*k, by + 3*k, p);
                c.drawLine(bx - 6*k, by + 3*k, bx - 7*k, by + 3*k, p);
                c.drawLine(bx - 7*k, by + 3*k, bx - 7*k, by - 5*k, p);
                c.drawCircle(bx - 3*k, by, 0.9f*k, p);
                c.drawCircle(bx, by, 0.9f*k, p);
                c.drawCircle(bx + 3*k, by, 0.9f*k, p);
                break;
            case "myspace": // ico_person：头 + 肩（描边半圆）
                c.drawCircle(bx, by - 3*k, 3*k, p);
                {
                    android.graphics.RectF shoulder = new android.graphics.RectF(
                            bx - 6*k, by + 0*k, bx + 6*k, by + 12*k);
                    c.drawArc(shoulder, 180, 180, false, p);
                }
                break;
            case "__next": // ico_down_arrow
                c.drawLine(bx, by - 7*k, bx, by + 5*k, p);
                c.drawLine(bx - 4*k, by + 1*k, bx, by + 5*k, p);
                c.drawLine(bx, by + 5*k, bx + 4*k, by + 1*k, p);
                break;
            case "__prev": // ico_up_arrow
                c.drawLine(bx, by + 7*k, bx, by - 5*k, p);
                c.drawLine(bx - 4*k, by - 1*k, bx, by - 5*k, p);
                c.drawLine(bx, by - 5*k, bx + 4*k, by - 1*k, p);
                break;
            case "exit": // ico_logout：门 + 出箭头（复用 login 反向）
                c.drawLine(bx - 2*k, by - 7*k, bx - 6*k, by - 7*k, p);
                c.drawLine(bx - 6*k, by - 7*k, bx - 6*k, by + 7*k, p);
                c.drawLine(bx - 6*k, by + 7*k, bx - 2*k, by + 7*k, p);
                c.drawLine(bx - 2*k, by, bx + 6*k, by, p);
                c.drawLine(bx + 3*k, by - 3*k, bx + 6*k, by, p);
                c.drawLine(bx + 6*k, by, bx + 3*k, by + 3*k, p);
                break;
            default: // ico_menu：三横线
                for (int dy = -4; dy <= 4; dy += 4)
                    c.drawLine(bx - 5*k, by + dy*k, bx + 5*k, by + dy*k, p);
                break;
        }
    }

    /** 命中检测：返回按钮下标 0..7，中心取消键返回 -2，未命中返回 -1。 */
    int hitTest(float px, float py) {
        float s = scale(), dx = px - cx(), dy = py - cy();
        if (Math.hypot(dx, dy) <= CANCEL_R * s) return -2;
        int n = Math.min(items.size(), BUTTON_COUNT);
        float ring = (style == STYLE_FAN) ? FAN_RING : BUTTON_RING;
        int best = -1;
        float bestD = (BUTTON_R + 6f) * s;
        for (int i = 0; i < n; i++) {
            double a = Math.toRadians(START_ANGLE + i * STEP_ANGLE);
            float bx = (float) (ring * Math.cos(a)) * s;
            float by = (float) (ring * Math.sin(a)) * s;
            float d = (float) Math.hypot(dx - bx, by - dy);
            if (d < bestD) { bestD = d; best = i; }
        }
        return best;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        float px = e.getX(), py = e.getY();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: {
                int hit = hitTest(px, py);
                hoverIndex = hit >= 0 ? hit : -1;
                cancelHover = (hit == -2);
                if (hoverIndex >= 0 && hoverIndex < items.size())
                    selectedLabel = items.get(hoverIndex).label;
                invalidate();
                return true;
            }
            case MotionEvent.ACTION_UP: {
                int hit = hitTest(px, py);
                hoverIndex = -1;
                cancelHover = false;
                invalidate();
                if (hit == -2) {
                    if (listener != null) listener.onCancel();
                    return true;
                }
                if (hit >= 0 && hit < items.size()) {
                    String key = items.get(hit).key;
                    long now = android.os.SystemClock.uptimeMillis();
                    if (doubleTap) {
                        if (key.equals(lastTapKey) && now - lastTapTime < 1500) {
                            lastTapKey = null;
                            if (listener != null) listener.onItemClick(key);
                        } else {
                            lastTapKey = key;
                            lastTapTime = now;
                        }
                    } else if (listener != null) {
                        listener.onItemClick(key);
                    }
                }
                return true;
            }
            case MotionEvent.ACTION_CANCEL:
                hoverIndex = -1;
                cancelHover = false;
                invalidate();
                return true;
            default:
                return true;
        }
    }

    /** 中心取消键处当前显示的按钮名称（选中反馈）。 */
    public String getSelectedLabel() { return selectedLabel; }
}
