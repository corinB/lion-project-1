package org.example.project_jpa.dto.common;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.project_jpa.domain.Address;

/**
 * 주소 정보 DTO
 * Member 등록/조회 시 사용
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressDto {

    @NotBlank(message = "도시는 필수입니다")
    private String city;

    @NotBlank(message = "거리는 필수입니다")
    private String street;

    @NotBlank(message = "우편번호는 필수입니다")
    private String zipCode;

    /**
     * DTO → Entity 변환
     */
    public Address toEntity() {
        return Address.builder()
                .city(city)
                .street(street)
                .zipCode(zipCode)
                .build();
    }

    /**
     * Entity → DTO 변환
     */
    public static AddressDto fromEntity(Address address) {
        if (address == null) {
            return null;
        }
        return AddressDto.builder()
                .city(address.getCity())
                .street(address.getStreet())
                .zipCode(address.getZipCode())
                .build();
    }
}
