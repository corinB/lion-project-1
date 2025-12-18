package org.example.project_jpa.repository.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.project_jpa.enums.OrderStatus;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderSearchVo {
    private Long memberId;
    private String memberName;
    private OrderStatus status;
    private LocalDateTime createdAfter;
    private LocalDateTime createdBefore;
}