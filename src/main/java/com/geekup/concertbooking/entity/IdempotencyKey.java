package com.geekup.concertbooking.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "idempotency_keys")
public class IdempotencyKey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Setter
    @Column(name = "idempotency_key", nullable = false, unique = true, length = 100)
    private String idempotencyKey;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private IdempotencyKeyStatus status = IdempotencyKeyStatus.PROCESSING;

    @Setter(AccessLevel.NONE)
    @Column(name = "booking_id")
    private Long bookingId;

    public IdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
        this.status = IdempotencyKeyStatus.PROCESSING;
    }

    public void complete(Long bookingId) {
        this.status = IdempotencyKeyStatus.COMPLETED;
        this.bookingId = bookingId;
    }
}
