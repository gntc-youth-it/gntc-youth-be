package com.gntcyouthbe.treasure.domain;

public enum TreasureDrawResult {
    // 당첨. 남은 보물이 하나 줄었다
    WIN,
    // 꽝
    LOSE,
    // 보물이 다 나갔거나 아직 상자를 채우지 않았다. 뽑은 횟수에 넣지 않으므로 FE도 이 QR의 기회를 쓴 것으로 치지 않는다
    SOLD_OUT
}
