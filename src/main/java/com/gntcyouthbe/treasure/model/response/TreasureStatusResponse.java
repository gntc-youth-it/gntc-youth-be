package com.gntcyouthbe.treasure.model.response;

// 누구나 보는 남은 보물 개수. 상자를 아직 채우지 않았으면 0이다
public record TreasureStatusResponse(
        int remaining
) {
}
