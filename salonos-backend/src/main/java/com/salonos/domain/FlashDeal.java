package com.salonos.domain;

import com.salonos.domain.enums.FlashDealStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "flash_deals")
@Getter
@Setter
@NoArgsConstructor
public class FlashDeal {
    @Id
    private UUID id = UUID.randomUUID();

    @ManyToOne(fetch = FetchType.LAZY)
    private Salon salon;

    @ManyToOne(fetch = FetchType.LAZY)
    private Slot slot;

    @ManyToOne(fetch = FetchType.LAZY)
    private ServiceItem service;

    private Integer discountPercent;
    private BigDecimal originalPrice;
    private BigDecimal dealPrice;

    @Enumerated(EnumType.STRING)
    private FlashDealStatus status = FlashDealStatus.ACTIVE;

    private Instant expiresAt;
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
