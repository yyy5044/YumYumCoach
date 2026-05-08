package com.ssafy.yumyumcoach.domain.user.service;

import com.ssafy.yumyumcoach.domain.user.dto.MemberDto;

import java.util.List;

public interface MemberService {
    // F106: 회원가입 (loginId 중복 체크 + 비밀번호 해싱 후 저장)
    void signup(MemberDto member, String rawPassword);

    // F110: 로그인 (성공 시 DTO 반환, 실패 시 null)
    MemberDto login(String loginId, String rawPassword);

    // F107: 회원 정보 조회 (INACTIVE 회원은 null 처리)
    MemberDto getMember(String loginId);

    // F108: 회원 정보 수정 (이름/키/몸무게/질병만 수정 가능)
    void modifyMember(MemberDto member);

    // F109: 회원 탈퇴 (status를 INACTIVE로)
    void removeMember(String loginId);

    // F107(관리자): 전체 회원 목록 조회
    List<MemberDto> getAllMembers();
}
