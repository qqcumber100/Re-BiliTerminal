package com.RobinNotBad.BiliClient.util;

import com.RobinNotBad.BiliClient.api.ReplyApi;
import com.RobinNotBad.BiliClient.model.Reply;

import java.util.List;

/**
 * 「展开更多评论」入口的判定逻辑。
 *
 * <p>B 站自 2025 年 6 月起把部分疑似违规的回复折叠到移动版评论区末尾，
 * 主游标序列 {@code is_end=true} 时 {@code cursor.all_count} 仍可能远大于实际加载到的评论数
 * （含楼中楼回复）。终端按热度序拉到底后若不再请求，就会出现「总数 40、只显示 11」的落差。
 *
 * <p>本类只做纯数据判定，不含 Android 依赖，供 {@code ReplyFragment} 决定是否在列表末尾
 * 给出「展开更多评论」入口；入口点击后按时间序补拉并去重合并。
 */
public final class ReplyExpandMore {
    /** 总条数与已加载条数的容差：仅在口径差异达到此值才显示入口，避免误报 */
    public static final long MIN_GAP = 3;

    private ReplyExpandMore() {}

    /** all_count 与已加载评论总数的差值，不小于 0 */
    public static long gap(long allCount, List<Reply> loadedRoots) {
        if (allCount <= 0) return 0L;
        long missing = allCount - ReplyApi.countLoadedComments(loadedRoots);
        return missing > 0 ? missing : 0L;
    }

    /** 评论区已到底、但总条数仍明显多于已加载条数时返回 true */
    public static boolean shouldShow(long allCount, List<Reply> loadedRoots, boolean isEnd) {
        return isEnd && gap(allCount, loadedRoots) >= MIN_GAP;
    }
}
