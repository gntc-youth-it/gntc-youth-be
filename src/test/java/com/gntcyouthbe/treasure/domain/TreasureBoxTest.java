package com.gntcyouthbe.treasure.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TreasureBoxTest {

    @Test
    @DisplayName("난수가 확률보다 작으면 당첨이고, 같거나 크면 꽝이다")
    void isWinningRoll() {
        TreasureBox box = new TreasureBox(10, 0.25);

        assertThat(box.isWinningRoll(0.0)).isTrue();
        assertThat(box.isWinningRoll(0.2499)).isTrue();
        assertThat(box.isWinningRoll(0.25)).isFalse();
        assertThat(box.isWinningRoll(0.9999)).isFalse();
    }

    @Test
    @DisplayName("확률이 0이면 어떤 난수든 꽝이다")
    void isWinningRoll_zero() {
        TreasureBox box = new TreasureBox(10, 0.0);

        assertThat(box.isWinningRoll(0.0)).isFalse();
    }

    @Test
    @DisplayName("확률이 1이면 1 미만의 어떤 난수든 당첨이다")
    void isWinningRoll_one() {
        TreasureBox box = new TreasureBox(10, 1.0);

        assertThat(box.isWinningRoll(Math.nextDown(1.0))).isTrue();
    }

    @Test
    @DisplayName("다시 채우면 남은 개수와 확률만 바뀌고 id는 늘 1이다")
    void refill() {
        TreasureBox box = new TreasureBox(10, 0.25);

        box.refill(3, 0.5);

        assertThat(box.getId()).isEqualTo(TreasureBox.ID);
        assertThat(box.getRemaining()).isEqualTo(3);
        assertThat(box.getWinProbability()).isEqualTo(0.5);
        assertThat(box.getDrawCount()).isZero();
        assertThat(box.getWinCount()).isZero();
    }
}
