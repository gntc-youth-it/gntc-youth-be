package com.gntcyouthbe.treasure.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.gntcyouthbe.treasure.domain.TreasureBox;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
@ActiveProfiles("test")
class TreasureBoxRepositoryTest {

    @Autowired
    private TreasureBoxRepository treasureBoxRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @BeforeEach
    @AfterEach
    void clear() {
        treasureBoxRepository.deleteAllInBatch();
    }

    // 처음 채우는 요청이 겹치면 늦은 쪽도 상자가 없다고 보고 새 상자를 저장한다. 그때 먼저 만든 상자를 덮어쓰면
    // 그 사이에 센 뽑기가 0으로 지워지므로, 덮어쓰지 않고 무결성 오류가 나야 다시 시도할 수 있다.
    @Test
    @DisplayName("상자가 이미 있으면 새 상자를 저장해도 덮어쓰지 않고 무결성 오류가 난다")
    void saveNewBox_whenBoxExists() {
        treasureBoxRepository.saveAndFlush(new TreasureBox(10, 1.0));
        transactionTemplate.executeWithoutResult(status -> treasureBoxRepository.takeOne(TreasureBox.ID));

        assertThatThrownBy(() -> treasureBoxRepository.saveAndFlush(new TreasureBox(5, 0.5)))
                .isInstanceOf(DataIntegrityViolationException.class);

        TreasureBox box = treasureBoxRepository.findById(TreasureBox.ID).orElseThrow();
        assertThat(box.getRemaining()).isEqualTo(9);
        assertThat(box.getWinProbability()).isEqualTo(1.0);
        assertThat(box.getDrawCount()).isEqualTo(1);
        assertThat(box.getWinCount()).isEqualTo(1);
    }
}
