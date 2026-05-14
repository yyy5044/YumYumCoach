package com.ssafy.yumyumcoach.domain.user.repository;

import com.ssafy.yumyumcoach.domain.user.dto.MemberDto;

import java.util.List;

public interface MemberDao {

    void insert(MemberDto member);

    MemberDto selectByLoginId(String loginId);

    List<MemberDto> selectAll();

    void update(MemberDto member);

    void deactivate(String loginId);
}
