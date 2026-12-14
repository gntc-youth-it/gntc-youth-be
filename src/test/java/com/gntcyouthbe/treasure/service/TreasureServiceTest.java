package com.gntcyouthbe.treasure.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

import com.gntcyouthbe.treasure.domain.TreasureBox;
import com.gntcyouthbe.treasure.model.request.TreasureBoxRefillRequest;
import com.gntcyouthbe.treasure.model.response.TreasureBoxResponse;
import com.gntcyouthbe.treasure.repository.TreasureBoxRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@ExtendWith(MockitoExtension.class)
class TreasureServiceTest {

    @Mock
    private TreasureBoxRepository treasureBoxRepository;

    @Mock
    private PlatformTransactionManager transactionManager;

    private TreasureService treasureService;

    @BeforeEach
    void setUp() {
        treasureService = new TreasureService(treasureBoxRepository, new TransactionTemplate(transactionManager));
    }

    // --- 처음 채우는 요청이 겹칠 때 ---

    @Test
    @DisplayName("새 상자의 INSERT가 기본 키에 걸리면 그 트랜잭션을 되돌리고, 새 트랜잭션에서 먼저 만든 상자를 바꾼다")
    void refill_primaryKeyViolation() {
        // given
        TreasureBox createdFirst = new TreasureBox(10, 1.0);
        given(treasureBoxRepository.findByIdForUpdate(TreasureBox.ID))
                .willReturn(Optional.empty())
                .willReturn(Optional.of(createdFirst));
        given(treasureBoxRepository.saveAndFlush(any())).willThrow(new DataIntegrityViolationException("기본 키 위반"));

        // when
        TreasureBoxResponse response = treasureService.refill(new TreasureBoxRefillRequest(50, 0.25));

        // then
        assertThat(createdFirst.getRemaining()).isEqualTo(50);
        assertThat(createdFirst.getWinProbability()).isEqualTo(0.25);
        assertThat(response.remaining()).isEqualTo(50);
        then(treasureBoxRepository).should(times(1)).saveAndFlush(any());
        then(transactionManager).should(times(2)).getTransaction(any());
        then(transactionManager).should().rollback(any());
        then(transactionManager).should().commit(any());
    }

    @Test
    @DisplayName("다시 해도 무결성 오류가 나면 그대로 던지고, 더 시도하지 않는다")
    void refill_integrityViolationAgain() {
        // given
        given(treasureBoxRepository.findByIdForUpdate(TreasureBox.ID)).willReturn(Optional.empty());
        given(treasureBoxRepository.saveAndFlush(any())).willThrow(new DataIntegrityViolationException("not null 위반"));

        // when, then
        assertThatThrownBy(() -> treasureService.refill(new TreasureBoxRefillRequest(50, 0.25)))
                .isInstanceOf(DataIntegrityViolationException.class);
        then(treasureBoxRepository).should(times(2)).saveAndFlush(any());
        then(transactionManager).should(times(2)).rollback(any());
        then(transactionManager).should(never()).commit(any());
    }
}
