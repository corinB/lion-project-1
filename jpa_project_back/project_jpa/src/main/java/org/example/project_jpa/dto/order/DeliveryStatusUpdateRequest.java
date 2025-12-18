package org.example.project_jpa.dto.order;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.example.project_jpa.enums.DeliveryStatus;

@Data
public class DeliveryStatusUpdateRequest {
    @NotNull(message = "배송 상태는 필수입니다.")
    private DeliveryStatus status;
}
