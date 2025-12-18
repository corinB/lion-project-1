package org.example.project_jpa.repository.member;

import org.example.project_jpa.domain.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long>, IMemberDSL {
    boolean existsByEmail(String email);
}
