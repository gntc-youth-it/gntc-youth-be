package com.gntcyouthbe.treasure.domain;

import com.gntcyouthbe.common.orm.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Persistable;

// QR 보물찾기의 보물(오뎅 교환권) 상자. 행사 하나에 상자 하나만 쓰므로 행은 늘 id 1 하나다.
// 뽑은 횟수와 당첨 횟수는 행사 중에 확률을 고칠지 판단하려고 센다. 상자를 다시 채워도 그대로 둔다.
@Entity
@Table(name = "treasure_box")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TreasureBox extends BaseEntity implements Persistable<Long> {

    public static final Long ID = 1L;

    // id를 직접 정해서 Spring Data는 id만 보고 새 상자인지 알 수 없고, 그대로 두면 save가 merge로 이미 있는 상자를
    // 덮어쓴다. 새로 만든 상자는 persist로 INSERT해서, 상자가 이미 있으면 덮어쓰지 않고 기본 키 오류가 나게 한다
    @Transient
    @Getter(AccessLevel.NONE)
    private boolean persisted;

    @Id
    private Long id;

    @Column(nullable = false)
    private int remaining;

    // 0 이상 1 이하다. 0이면 늘 꽝이고 1이면 남은 보물이 있는 동안 늘 당첨이다
    @Column(nullable = false)
    private double winProbability;

    @Column(nullable = false)
    private long drawCount;

    @Column(nullable = false)
    private long winCount;

    public TreasureBox(int remaining, double winProbability) {
        this.id = ID;
        this.remaining = remaining;
        this.winProbability = winProbability;
    }

    public void refill(int remaining, double winProbability) {
        this.remaining = remaining;
        this.winProbability = winProbability;
    }

    // roll은 0 이상 1 미만의 난수다. 남은 개수는 보지 않는다. 보물을 꺼낼 수 있는지는 저장소가 UPDATE로 확인한다
    public boolean isWinningRoll(double roll) {
        return roll < winProbability;
    }

    @Override
    public boolean isNew() {
        return !persisted;
    }

    @PostLoad
    @PostPersist
    void markPersisted() {
        this.persisted = true;
    }
}
