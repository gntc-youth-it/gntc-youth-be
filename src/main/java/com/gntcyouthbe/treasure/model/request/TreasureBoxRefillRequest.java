package com.gntcyouthbe.treasure.model.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record TreasureBoxRefillRequest(
        @NotNull(message = "남은 보물 개수를 적어 주세요.")
        @Min(value = 0, message = "남은 보물 개수는 0개 이상이어야 해요.")
        Integer remaining,

        // 25%면 0.25로 보낸다
        @NotNull(message = "당첨 확률을 적어 주세요.")
        @DecimalMin(value = "0.0", message = "당첨 확률은 0 이상 1 이하로 적어 주세요.")
        @DecimalMax(value = "1.0", message = "당첨 확률은 0 이상 1 이하로 적어 주세요.")
        Double winProbability
) {
}
