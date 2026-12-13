package com.gntcyouthbe.treasure.repository;

import com.gntcyouthbe.treasure.domain.TreasureBox;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TreasureBoxRepository extends JpaRepository<TreasureBox, Long> {

    // 상자를 다시 채우는 동안 뽑기의 UPDATE가 기다리게 해서, 그 사이에 센 횟수를 덮어쓰지 않는다
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM TreasureBox b WHERE b.id = :id")
    Optional<TreasureBox> findByIdForUpdate(@Param("id") Long id);

    // 남은 보물이 있을 때만 하나 꺼낸다. 확인과 빼기를 한 문장으로 해서, 동시에 뽑아도 남은 개수보다 많이 나가지 않는다.
    // 꺼냈으면 1, 남은 게 없었으면 0을 돌려준다
    @Modifying
    @Query("""
            UPDATE TreasureBox b
            SET b.remaining = b.remaining - 1, b.drawCount = b.drawCount + 1, b.winCount = b.winCount + 1
            WHERE b.id = :id AND b.remaining > 0
            """)
    int takeOne(@Param("id") Long id);

    // 꽝도 남은 보물이 있을 때만 뽑기로 센다. 셌으면 1, 남은 게 없었으면 0을 돌려준다
    @Modifying
    @Query("""
            UPDATE TreasureBox b
            SET b.drawCount = b.drawCount + 1
            WHERE b.id = :id AND b.remaining > 0
            """)
    int countLose(@Param("id") Long id);
}
