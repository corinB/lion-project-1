package org.example.project_jpa.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.project_jpa.dto.member.MemberCreateRequest;
import org.example.project_jpa.dto.member.MemberDetailResponse;
import org.example.project_jpa.dto.member.MemberResponse;
import org.example.project_jpa.repository.member.MemberSearchVo;
import org.example.project_jpa.service.MemberService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "Member", description = "회원 관리 API")
@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @Operation(summary = "회원 등록", description = "새로운 회원을 등록합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "회원 등록 성공"),
            @ApiResponse(responseCode = "400", description = "입력값 검증 실패")
    })
    @PostMapping
    public ResponseEntity<Map<String, Object>> createMember(
            @Valid @RequestBody MemberCreateRequest request) {

        Long memberId = memberService.createMember(request);

        Map<String, Object> response = new HashMap<>();
        response.put("memberId", memberId);
        response.put("message", "회원이 성공적으로 등록되었습니다.");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "회원 목록 조회", description = "회원 목록을 페이징하여 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조회 성공")
    })
    @GetMapping
    public ResponseEntity<Page<MemberResponse>> getMembers(
            @Parameter(description = "페이징 정보 (기본값: page=0, size=20)")
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {

        Page<MemberResponse> members = memberService.getMembers(pageable);

        return ResponseEntity.ok(members);
    }

    @Operation(summary = "회원 검색", description = "조건에 맞는 회원을 검색합니다. (QueryDSL 동적 쿼리)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "검색 성공")
    })
    @GetMapping("/search")
    public ResponseEntity<Page<MemberResponse>> searchMembers(
            @Parameter(description = "검색 조건 (name, email, city 등)")
            @ModelAttribute MemberSearchVo searchVo,
            @Parameter(description = "페이징 정보")
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {

        Page<MemberResponse> members = memberService.searchMembers(searchVo, pageable);

        return ResponseEntity.ok(members);
    }

    @Operation(summary = "회원 상세 조회", description = "특정 회원의 상세 정보와 주문 통계를 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조회 성공"),
            @ApiResponse(responseCode = "404", description = "회원을 찾을 수 없음")
    })
    @GetMapping("/{id}")
    public ResponseEntity<MemberDetailResponse> getMemberDetail(
            @Parameter(description = "회원 ID", required = true)
            @PathVariable("id") Long id) {

        MemberDetailResponse member = memberService.getMemberDetail(id);

        return ResponseEntity.ok(member);
    }
}
