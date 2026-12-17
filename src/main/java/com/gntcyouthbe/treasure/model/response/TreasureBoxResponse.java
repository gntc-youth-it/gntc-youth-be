package com.gntcyouthbe.treasure.model.response;

import com.gntcyouthbe.treasure.domain.TreasureBox;

// 관리자용 상자 현황. 상자를 아직 채우지 않았으면 모두 0이다
public record TreasureBoxResponse(
        int remaining,
        double winProbability,
        long drawCount,
        long winCount
) {

    public static final TreasureBoxResponse EMPTY = new TreasureBoxResponse(0, 0, 0, 0);

    public static TreasureBoxResponse from(TreasureBox box) {
        return new TreasureBoxResponse(box.getRemaining(), box.getWinProbability(), box.getDrawCount(), box.getWinCount());
    }
}
