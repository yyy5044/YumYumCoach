package com.ssafy.yumyumcoach.domain.user.service;

import com.ssafy.yumyumcoach.domain.common.util.PasswordHasher;
import com.ssafy.yumyumcoach.domain.user.dto.MemberDto;
import com.ssafy.yumyumcoach.domain.user.repository.MemberDao;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {

    private final MemberDao memberDao;

    @Override
    public void signup(MemberDto member, String rawPassword) {
        if (member == null || isBlank(member.getLoginId())
                || isBlank(rawPassword) || isBlank(member.getName())) {
            throw new IllegalArgumentException("아이디, 비밀번호, 이름은 필수입니다.");
        }

        if (memberDao.selectByLoginId(member.getLoginId()) != null) {
            throw new IllegalStateException("이미 사용 중인 아이디입니다.");
        }

        String salt = PasswordHasher.createSalt();
        member.setPasswordSalt(salt);
        member.setPasswordHash(PasswordHasher.hash(rawPassword, salt));
        member.setStatus("ACTIVE");

        memberDao.insert(member);
    }

    @Override
    public MemberDto login(String loginId, String rawPassword) {
        if (isBlank(loginId) || isBlank(rawPassword)) {
            return null;
        }

        MemberDto member = memberDao.selectByLoginId(loginId);
        if (member == null || "INACTIVE".equals(member.getStatus())) {
            return null;
        }

        boolean ok = PasswordHasher.verify(rawPassword, member.getPasswordSalt(), member.getPasswordHash());
        return ok ? member : null;
    }

    @Override
    public MemberDto getMember(String loginId) {
        MemberDto member = memberDao.selectByLoginId(loginId);
        if (member == null || "INACTIVE".equals(member.getStatus())) {
            return null;
        }
        return member;
    }

    @Override
    public void modifyMember(MemberDto member) {
        if (member == null || isBlank(member.getLoginId())) {
            throw new IllegalArgumentException("loginId는 필수입니다.");
        }

        MemberDto existing = memberDao.selectByLoginId(member.getLoginId());
        if (existing == null) {
            throw new IllegalStateException("회원을 찾을 수 없습니다.");
        }
        if ("INACTIVE".equals(existing.getStatus())) {
            throw new IllegalStateException("탈퇴한 회원은 수정할 수 없습니다.");
        }

        if (member.getName() != null) {
            existing.setName(member.getName());
        }
        if (member.getHeight() != null) {
            existing.setHeight(member.getHeight());
        }
        if (member.getWeight() != null) {
            existing.setWeight(member.getWeight());
        }
        if (member.getDisease() != null) {
            existing.setDisease(member.getDisease());
        }

        memberDao.update(existing);
    }

    @Override
    public void removeMember(String loginId) {
        memberDao.deactivate(loginId);
    }

    @Override
    public List<MemberDto> getAllMembers() {
        return memberDao.selectAll();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
