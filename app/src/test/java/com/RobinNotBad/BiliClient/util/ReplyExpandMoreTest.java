package com.RobinNotBad.BiliClient.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.RobinNotBad.BiliClient.api.ReplyApi;
import com.RobinNotBad.BiliClient.model.Reply;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ReplyExpandMoreTest {

    private static Reply root(long rpid, int childCount) {
        Reply r = new Reply();
        r.rpid = rpid;
        r.childCount = childCount;
        return r;
    }

    @Test
    public void countLoadedCommentsIncludesRootAndChildReplies() {
        List<Reply> roots = Arrays.asList(root(1, 3), root(2, 0), root(3, 7));
        assertEquals(13L, ReplyApi.countLoadedComments(roots));
        assertEquals(0L, ReplyApi.countLoadedComments(null));
    }

    @Test
    public void countLoadedCommentsUsesPreviewWhenLargerThanChildCount() {
        Reply r = root(1, 1);
        r.childMsgList = new ArrayList<>(Arrays.asList(new Reply(), new Reply(), new Reply()));
        assertEquals(4L, ReplyApi.countLoadedComments(Arrays.asList(r)));
    }

    @Test
    public void gapWhenAllCountMatchesLoadedIsZero() {
        List<Reply> roots = Arrays.asList(root(1, 9), root(2, 29));
        assertEquals(0L, ReplyExpandMore.gap(40L, roots));
        assertFalse(ReplyExpandMore.shouldShow(40L, roots, true));
    }

    @Test
    public void shouldShowWhenHotSequenceEndsButCountIsFarShort() {
        // 用户反馈场景：总数 40，只加载 11 条（含回复）
        List<Reply> roots = Arrays.asList(root(1, 4), root(2, 4), root(3, 0));
        assertEquals(11L, ReplyApi.countLoadedComments(roots));
        assertEquals(29L, ReplyExpandMore.gap(40L, roots));
        assertTrue(ReplyExpandMore.shouldShow(40L, roots, true));
    }

    @Test
    public void shouldShowFalseBeforeEndEvenWithLargeGap() {
        List<Reply> roots = Arrays.asList(root(1, 4));
        assertFalse(ReplyExpandMore.shouldShow(40L, roots, false));
    }

    @Test
    public void shouldShowFalseWhenGapBelowTolerance() {
        List<Reply> roots = Arrays.asList(root(1, 4), root(2, 4), root(3, 0));
        // 11 已加载，13 总数，差 2 属于计数口径波动，不提示
        assertEquals(2L, ReplyExpandMore.gap(13L, roots));
        assertFalse(ReplyExpandMore.shouldShow(13L, roots, true));
    }

    @Test
    public void shouldShowFalseWhenAllCountUnknown() {
        assertFalse(ReplyExpandMore.shouldShow(0L, Arrays.asList(root(1, 0)), true));
        assertTrue(ReplyExpandMore.shouldShow(40L, null, true));
    }

    @Test
    public void gapIsNeverNegative() {
        List<Reply> roots = Arrays.asList(root(1, 20), root(2, 30));
        assertEquals(0L, ReplyExpandMore.gap(10L, roots));
    }
}
