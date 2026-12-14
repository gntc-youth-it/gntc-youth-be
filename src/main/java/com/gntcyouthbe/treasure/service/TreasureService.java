package com.gntcyouthbe.treasure.service;

import static com.gntcyouthbe.treasure.domain.TreasureDrawResult.LOSE;
import static com.gntcyouthbe.treasure.domain.TreasureDrawResult.SOLD_OUT;
import static com.gntcyouthbe.treasure.domain.TreasureDrawResult.WIN;

import com.gntcyouthbe.treasure.domain.TreasureBox;
import com.gntcyouthbe.treasure.model.request.TreasureBoxRefillRequest;
import com.gntcyouthbe.treasure.model.response.TreasureBoxResponse;
import com.gntcyouthbe.treasure.model.response.TreasureDrawResponse;
import com.gntcyouthbe.treasure.model.response.TreasureStatusResponse;
import com.gntcyouthbe.treasure.repository.TreasureBoxRepository;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

// 한 사람이 한 QR에서 한 번만, 당첨은 한 번만 뽑게 하는 건 FE가 localStorage로 한다. 서버는 누가 뽑는지 모른다.
@Service
@RequiredArgsConstructor
public class TreasureService {

    private final TreasureBoxRepository treasureBoxRepository;
    private final TransactionTemplate transactionTemplate;

    @Transactional(readOnly = true)
    public TreasureStatusResponse getStatus() {
        int remaining = treasureBoxRepository.findById(TreasureBox.ID)
                .map(TreasureBox::getRemaining)
                .orElse(0);
        return new TreasureStatusResponse(remaining);
    }

    // 당첨은 서버가 정한다. 브라우저가 정하면 개발자 도구로 결과를 바꿀 수 있다.
    // 확률을 먼저 굴리고, 남은 개수는 UPDATE 한 문장으로 확인하면서 뺀다. 그래서 상자 행을 미리 잠그지 않아도
    // 동시에 뽑은 사람들에게 남은 개수보다 많이 나가지 않는다.
    @Transactional
    public TreasureDrawResponse draw() {
        Optional<TreasureBox> box = treasureBoxRepository.findById(TreasureBox.ID);
        if (box.isEmpty()) {
            return new TreasureDrawResponse(SOLD_OUT);
        }

        boolean win = box.get().isWinningRoll(ThreadLocalRandom.current().nextDouble());
        int counted = win
                ? treasureBoxRepository.takeOne(TreasureBox.ID)
                : treasureBoxRepository.countLose(TreasureBox.ID);
        if (counted == 0) {
            return new TreasureDrawResponse(SOLD_OUT);
        }
        return new TreasureDrawResponse(win ? WIN : LOSE);
    }

    @Transactional(readOnly = true)
    public TreasureBoxResponse getBox() {
        return treasureBoxRepository.findById(TreasureBox.ID)
                .map(TreasureBoxResponse::from)
                .orElse(TreasureBoxResponse.EMPTY);
    }

    // 남은 개수와 확률을 보낸 값으로 바꾼다. 처음이면 상자를 만든다.
    // 저장 버튼을 두 번 누르는 것처럼 처음 채우는 요청이 겹치면, 늦은 쪽도 상자가 없다고 보고 INSERT하다 기본 키에 걸린다.
    // PostgreSQL에서는 실패한 INSERT 뒤로 그 트랜잭션을 쓸 수 없으므로 되돌리고 새 트랜잭션에서 한 번 더 한다. 그때는
    // 먼저 만든 상자를 잠그고 바꾸므로 그 사이에 센 뽑기가 지워지지 않고, 나중에 도착한 쪽의 값이 남는다.
    // 다른 무결성 오류라면 다시 해도 똑같이 실패해서 그대로 던져진다.
    public TreasureBoxResponse refill(TreasureBoxRefillRequest request) {
        try {
            return transactionTemplate.execute(status -> saveBox(request));
        } catch (DataIntegrityViolationException e) {
            return transactionTemplate.execute(status -> saveBox(request));
        }
    }

    private TreasureBoxResponse saveBox(TreasureBoxRefillRequest request) {
        TreasureBox box = treasureBoxRepository.findByIdForUpdate(TreasureBox.ID)
                .map(found -> {
                    found.refill(request.remaining(), request.winProbability());
                    return found;
                })
                .orElseGet(() -> treasureBoxRepository.saveAndFlush(
                        new TreasureBox(request.remaining(), request.winProbability())));
        return TreasureBoxResponse.from(box);
    }
}
