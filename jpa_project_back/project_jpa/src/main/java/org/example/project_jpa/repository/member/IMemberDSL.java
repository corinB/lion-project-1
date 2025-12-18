package org.example.project_jpa.repository.member;

import org.example.project_jpa.dto.MemberDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IMemberDSL {
    Page<MemberDto> search(MemberSearchVo vo, Pageable pageable);
}
