package com.salonos.entity;

import com.salonos.entity.enums.AppointmentStatus;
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
@Table(name = "appointments")
@Getter
@Setter
@NoArgsConstructor
public class Appointment {
    @Id
    private UUID id = UUID.randomUUID();

    @ManyToOne(fetch = FetchType.LAZY)
    private AppUser customer;

    @ManyToOne(fetch = FetchType.LAZY)
    private Salon salon;

    @ManyToOne(fetch = FetchType.LAZY)
    private ServiceItem service;

    @ManyToOne(fetch = FetchType.LAZY)
    private StaffMember stylist;

    @ManyToOne(fetch = FetchType.LAZY)
    private Slot slot;

    @Enumerated(EnumType.STRING)
    private AppointmentStatus status = AppointmentStatus.CONFIRMED;

    private BigDecimal totalAmount;
    private BigDecimal discountApplied = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    private FlashDeal flashDeal;

    private Integer pointsEarned = 0;
    private String cancellationReason;
    private Boolean walkIn = false;
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
