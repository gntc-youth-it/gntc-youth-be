package com.gntcyouthbe.treasure.model.request;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TreasureBoxRefillRequestTest {

    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    @ParameterizedTest
    @ValueSource(doubles = {0.0, 0.25, 1.0})
    @DisplayName("확률은 0과 1을 포함해 그 사이면 받는다")
    void winProbability(double winProbability) {
        assertThat(messagesOf(new TreasureBoxRefillRequest(3, winProbability))).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(doubles = {-0.01, 1.01})
    @DisplayName("확률이 0보다 작거나 1보다 크면 받지 않는다")
    void winProbability_outOfRange(double winProbability) {
        assertThat(messagesOf(new TreasureBoxRefillRequest(3, winProbability)))
                .containsExactly("당첨 확률은 0 이상 1 이하로 적어 주세요.");
    }

    @Test
    @DisplayName("남은 개수는 0개도 받는다")
    void remaining_zero() {
        assertThat(messagesOf(new TreasureBoxRefillRequest(0, 0.5))).isEmpty();
    }

    @Test
    @DisplayName("남은 개수가 음수면 받지 않는다")
    void remaining_negative() {
        assertThat(messagesOf(new TreasureBoxRefillRequest(-1, 0.5)))
                .containsExactly("남은 보물 개수는 0개 이상이어야 해요.");
    }

    @Test
    @DisplayName("남은 개수와 확률이 없으면 받지 않는다")
    void nulls() {
        assertThat(messagesOf(new TreasureBoxRefillRequest(null, null)))
                .containsExactlyInAnyOrder("남은 보물 개수를 적어 주세요.", "당첨 확률을 적어 주세요.");
    }

    private List<String> messagesOf(TreasureBoxRefillRequest request) {
        return VALIDATOR.validate(request).stream()
                .map(ConstraintViolation::getMessage)
                .toList();
    }
}
