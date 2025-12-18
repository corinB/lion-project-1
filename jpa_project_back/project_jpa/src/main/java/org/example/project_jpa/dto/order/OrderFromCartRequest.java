package org.example.project_jpa.dto.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.project_jpa.dto.common.AddressDto;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderFromCartRequest {

    @NotNull(message = "회원 ID는 필수입니다")
    private Long memberId;

    @NotEmpty(message = "주문할 장바구니 항목을 선택해주세요")
    private List<Long> cartIds;

    @NotNull(message = "배송 주소는 필수입니다")
    @Valid
    private AddressDto deliveryAddress;
}
