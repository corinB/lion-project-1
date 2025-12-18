package org.example.project_jpa.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.project_jpa.enums.DeliveryStatus;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Getter
@Setter
@Table(name = "deliveries")
public class Delivery {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "delivery_id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    @Embedded
    private Address address;

    @Enumerated(EnumType.STRING)
    private DeliveryStatus status;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @PrePersist
    private void prePersist() {
        this.status = DeliveryStatus.READY;
    }

    public void startDelivery() {
        this.status = DeliveryStatus.IN_PROGRESS;
    }

    public void completeDelivery() {
        this.status = DeliveryStatus.COMPLETED;
    }

    public void cancelDelivery() {
        this.status = DeliveryStatus.CANCELLED;
    }
}
