package com.RobinNotBad.BiliClient.ui.widget.recycler;

import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

import com.RobinNotBad.BiliClient.R;
import com.RobinNotBad.BiliClient.util.SharedPreferencesUtil;

/**
 * qookie「页面样式」：让列表第一个 / 最后一个卡片也能滚动到屏幕正中。
 *
 * <p>圆屏上首尾卡片会被圆弧裁掉一角，根源是列表滚动到顶/底时第一张卡只能贴着列表上沿、
 * 最后一张卡只能贴着下沿，永远到不了视觉中心。做法是给列表上下各加一段 padding
 * （= (可视高 - 卡片高) / 2），并 {@code setClipToPadding(false)}，这样首卡能滚到正中、
 * 末卡也能滚到正中——中间卡片照常排列，不改变数据或卡片样式。
 *
 * <p>只在 qookie 主题开启、且「首尾卡片滚到正中」设置项开启时生效；关闭时无条件还原
 * 原始 padding。幂等：进入效果前的 padding 存在 {@code R.id.first_last_center_original_padding}，
 * 重复调用永远从原始值重算，不累加。
 */
public final class FirstLastCenterScroll {

    private FirstLastCenterScroll() { }

    /** 是否启用：qookie 主题 + 页面样式开关都开。 */
    public static boolean enabled() {
        return SharedPreferencesUtil.getBoolean(
                SharedPreferencesUtil.PLAYER_QOOKIE_GLOBAL_ENABLE, false)
                && SharedPreferencesUtil.getBoolean(
                SharedPreferencesUtil.QOOKIE_FIRST_LAST_CENTER, true);
    }

    /**
     * 每段 padding = (可视高 - 卡片高) / 2，最小 0。纯算术，供单测钉住。
     */
    public static int computePadding(int viewHeight, int cardHeight) {
        if (viewHeight <= 0) return 0;
        //列表还没数据（卡片高度未知）时按视高 40% 估算卡片，留出一个居中位置
        int card = cardHeight > 0 ? cardHeight : Math.round(viewHeight * 0.4f);
        if (card >= viewHeight) return 0;
        return (viewHeight - card) / 2;
    }

    /** 估算卡片高度：取第一个可见子 View 的高度；列表为空返回 0（调用方用默认值）。 */
    private static int firstCardHeight(RecyclerView list) {
        View child = list.getChildAt(0);
        return child != null ? child.getHeight() : 0;
    }

    /**
     * 应用效果。列表尚未布局完成时内部挂一次 OnPreDrawListener，布局好后再算 padding。
     * 关闭时立即还原原始 padding（不依赖布局完成）。
     */
    public static void apply(final RecyclerView list) {
        if (list == null) return;
        if (!enabled()) {
            restore(list);
            return;
        }
        //已经进入过效果就别重复挂监听；尺寸变化由外面再次调用时统一处理
        if (list.getWidth() <= 0 || list.getHeight() <= 0) {
            list.post(() -> applyWhenLaidOut(list));
            return;
        }
        applyWhenLaidOut(list);
    }

    private static void applyWhenLaidOut(RecyclerView list) {
        if (!enabled()) {
            restore(list);
            return;
        }
        int[] original = originalPadding(list);
        int pad = computePadding(list.getHeight() - original[1] - original[3],
                firstCardHeight(list));
        if (pad <= 0) return;
        list.setClipToPadding(false);
        list.setPadding(original[0], original[1] + pad, original[2], original[3] + pad);
    }

    /** 还原到进入效果前的 padding，并恢复裁剪模式。 */
    public static void restore(RecyclerView list) {
        if (list == null) return;
        int[] original = (int[]) list.getTag(R.id.first_last_center_original_padding);
        if (original == null) return;
        list.setClipToPadding(true);
        list.setPadding(original[0], original[1], original[2], original[3]);
        list.setTag(R.id.first_last_center_original_padding, null);
    }

    /** 读取（必要时初始化）原始 padding。 */
    private static int[] originalPadding(RecyclerView list) {
        int[] original = (int[]) list.getTag(R.id.first_last_center_original_padding);
        if (original == null) {
            original = new int[]{list.getPaddingLeft(), list.getPaddingTop(),
                    list.getPaddingRight(), list.getPaddingBottom()};
            list.setTag(R.id.first_last_center_original_padding, original);
        }
        return original;
    }
}
