package com.gntcyouthbe.treasure.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.gntcyouthbe.treasure.domain.TreasureBox;
import com.gntcyouthbe.treasure.domain.TreasureDrawResult;
import com.gntcyouthbe.treasure.model.request.TreasureBoxRefillRequest;
import com.gntcyouthbe.treasure.repository.TreasureBoxRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

// 행사 중에는 여러 명이 동시에 QR을 찍으므로, 동시에 뽑아도 남은 개수보다 많이 나가지 않는지 실제 DB로 확인한다.
@SpringBootTest
@ActiveProfiles("test")
class TreasureDrawConcurrencyTest {

    private static final int REQUESTS = 20;

    @Autowired
    private TreasureService treasureService;

    @Autowired
    private TreasureBoxRepository treasureBoxRepository;

    @BeforeEach
    @AfterEach
    void clear() {
        treasureBoxRepository.deleteAllInBatch();
    }

    @Test
    @DisplayName("남은 보물보다 많은 사람이 동시에 뽑아도 남은 개수만큼만 당첨된다")
    void drawConcurrently_alwaysWin() throws Exception {
        treasureService.refill(new TreasureBoxRefillRequest(3, 1.0));

        Map<TreasureDrawResult, Long> results = drawConcurrently();

        assertThat(results.getOrDefault(TreasureDrawResult.WIN, 0L)).isEqualTo(3);
        assertThat(results.getOrDefault(TreasureDrawResult.SOLD_OUT, 0L)).isEqualTo(REQUESTS - 3);
        TreasureBox box = treasureBoxRepository.findById(TreasureBox.ID).orElseThrow();
        assertThat(box.getRemaining()).isZero();
        assertThat(box.getWinCount()).isEqualTo(3);
        assertThat(box.getDrawCount()).isEqualTo(3);
    }

    @Test
    @DisplayName("당첨과 꽝이 섞여도 남은 개수와 횟수가 뽑기 결과와 맞는다")
    void drawConcurrently_mixed() throws Exception {
        treasureService.refill(new TreasureBoxRefillRequest(5, 0.5));

        Map<TreasureDrawResult, Long> results = drawConcurrently();

        long wins = results.getOrDefault(TreasureDrawResult.WIN, 0L);
        long loses = results.getOrDefault(TreasureDrawResult.LOSE, 0L);
        assertThat(wins).isLessThanOrEqualTo(5);
        TreasureBox box = treasureBoxRepository.findById(TreasureBox.ID).orElseThrow();
        assertThat(box.getRemaining()).isEqualTo(5 - wins);
        assertThat(box.getWinCount()).isEqualTo(wins);
        assertThat(box.getDrawCount()).isEqualTo(wins + loses);
    }

    private Map<TreasureDrawResult, Long> drawConcurrently() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(REQUESTS);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<TreasureDrawResult>> futures = new ArrayList<>();
        List<TreasureDrawResult> results = new ArrayList<>();
        try {
            for (int i = 0; i < REQUESTS; i++) {
                futures.add(executor.submit(() -> {
                    start.await();
                    return treasureService.draw().result();
                }));
            }
            start.countDown();
            for (Future<TreasureDrawResult> future : futures) {
                results.add(future.get(10, TimeUnit.SECONDS));
            }
        } finally {
            executor.shutdownNow();
        }
        return results.stream().collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
    }
}
