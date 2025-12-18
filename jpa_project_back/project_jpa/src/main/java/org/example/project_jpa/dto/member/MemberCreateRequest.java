package org.example.project_jpa.dto.member;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.project_jpa.domain.Member;
import org.example.project_jpa.dto.common.AddressDto;
import org.example.project_jpa.enums.MemberRole;

/**
 * 회원 등록 요청 DTO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberCreateRequest {

    @NotBlank(message = "회원 이름은 필수입니다")
    private String name;

    @NotBlank(message = "이메일은 필수입니다")
    @Email(message = "올바른 이메일 형식이 아닙니다")
    private String email;

    @NotBlank(message = "비밀번호는 필수입니다")
    private String password;

    @NotBlank(message = "전화번호는 필수입니다")
    private String phone;

    private MemberRole role;

    @NotNull(message = "주소는 필수입니다")
    @Valid  // 중첩된 객체 검증
    private AddressDto address;

    /**
     * DTO → Entity 변환
     */
    public Member toEntity() {
        return Member.builder()
                .name(name)
                .email(email)
                .password(password)
                .phone(phone)
                .role(role != null ? role : MemberRole.USER)
                .address(address.toEntity())
                .build();
    }
}
