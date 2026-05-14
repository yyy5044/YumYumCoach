package com.ssafy.yumyumcoach.domain.user.service;

import com.ssafy.yumyumcoach.domain.user.dto.MemberDto;

import java.util.List;

public interface MemberService {

    void signup(MemberDto member, String rawPassword);

    MemberDto login(String loginId, String rawPassword);

    MemberDto getMember(String loginId);

    void modifyMember(MemberDto member);

    void removeMember(String loginId);

    List<MemberDto> getAllMembers();
}
