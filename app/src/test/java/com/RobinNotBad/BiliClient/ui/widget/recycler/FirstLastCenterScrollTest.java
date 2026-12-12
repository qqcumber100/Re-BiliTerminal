package com.RobinNotBad.BiliClient.ui.widget.recycler;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** 首尾卡片滚到正中的 padding 计算（纯算术）。 */
public class FirstLastCenterScrollTest {

    @Test
    public void paddingIsHalfOfFreeSpace() {
        //视高 400、卡片高 120 → 上下各 (400-120)/2=140
        assertEquals(140, FirstLastCenterScroll.computePadding(400, 120));
    }

    @Test
    public void paddingUsesEstimateWhenCardUnknown() {
        //卡片高度未知(<=0)时按视高40%估算 → (500-200)/2=150
        assertEquals(150, FirstLastCenterScroll.computePadding(500, 0));
    }

    @Test
    public void noPaddingWhenCardAsTallAsView() {
        //卡片和列表一样高（或更高）无处滚动 → 0
        assertEquals(0, FirstLastCenterScroll.computePadding(300, 300));
        assertEquals(0, FirstLastCenterScroll.computePadding(300, 400));
    }

    @Test
    public void zeroOrInvalidHeight_noPadding() {
        assertEquals(0, FirstLastCenterScroll.computePadding(0, 100));
        assertEquals(0, FirstLastCenterScroll.computePadding(-100, 100));
    }

    @Test
    public void paddingSymmetric() {
        //首段与末段 padding 相等 → 首卡与末卡都能到正中
        int pad = FirstLastCenterScroll.computePadding(500, 100);
        assertEquals(200, pad);
    }
}
