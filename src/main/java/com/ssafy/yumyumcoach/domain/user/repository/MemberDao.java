package com.ssafy.yumyumcoach.domain.user.repository;

import com.ssafy.yumyumcoach.domain.user.dto.MemberDto;

import java.util.List;

/**
 * 회원 정보 관리를 위한 데이터 액세스 인터페이스
 */
public interface MemberDao {

    /**
     * 새로운 회원 정보를 추가합니다. (F106 회원가입)
     */
    void insert(MemberDto member);

    /**
     * loginId로 회원 정보를 조회합니다. (로그인/상세 조회 공용)
     * @return 해당 loginId의 회원 (없으면 null)
     */
    MemberDto selectByLoginId(String loginId);

    /**
     * 전체 회원 목록을 조회합니다. (관리자 전용)
     */
    List<MemberDto> selectAll();

    /**
     * 회원 정보를 수정합니다. (F108 정보 수정)
     */
    void update(MemberDto member);

    /**
     * 회원을 비활성화 처리합니다. (F109 탈퇴 — 데이터는 남기고 status만 INACTIVE)
     */
    void deactivate(String loginId);
}
