package com.ssafy.yumyumcoach.domain.user.controller;

import com.ssafy.yumyumcoach.domain.user.dto.MemberDto;
import com.ssafy.yumyumcoach.domain.user.service.MemberService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/member")
@RequiredArgsConstructor
public class MemberController {

    public static final String SESSION_LOGIN_ID = "loginId";
    public static final String ADMIN_LOGIN_ID = "admin";

    private final MemberService memberService;

    @GetMapping(params = "action=signupForm")
    public String signupForm() {
        return memberSignupView();
    }

    @PostMapping(params = "action=signup")
    public String signup(@RequestParam String loginId,
                         @RequestParam String password,
                         @RequestParam String name,
                         @RequestParam(required = false) String height,
                         @RequestParam(required = false) String weight,
                         @RequestParam(required = false) String disease,
                         Model model) {
        try {
            MemberDto member = new MemberDto();
            member.setLoginId(loginId);
            member.setName(name);
            member.setHeight(parseDoubleOrNull(height));
            member.setWeight(parseDoubleOrNull(weight));
            member.setDisease(disease);

            memberService.signup(member, password);
            return "redirect:/member?action=loginForm";
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            return memberSignupView();
        }
    }

    @GetMapping(params = "action=loginForm")
    public String loginForm() {
        return memberLoginView();
    }

    @PostMapping(params = "action=login")
    public String login(@RequestParam String loginId,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {
        MemberDto member = memberService.login(loginId, password);
        if (member == null) {
            model.addAttribute("error", "아이디 또는 비밀번호가 올바르지 않습니다.");
            return memberLoginView();
        }

        session.setAttribute(SESSION_LOGIN_ID, member.getLoginId());
        session.setAttribute("memberName", member.getName());

        return "redirect:/diet/home";
    }

    @GetMapping(params = "action=logout")
    public String logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/diet/home";
    }

    @GetMapping(params = "action=profile")
    public String profile(HttpSession session, Model model) {
        String loginId = getLoginId(session);
        if (loginId == null) {
            return "redirect:/member?action=loginForm";
        }

        MemberDto member = memberService.getMember(loginId);
        model.addAttribute("member", member);
        return memberProfileView();
    }

    @PostMapping(params = "action=update")
    public String update(@RequestParam String name,
                         @RequestParam(required = false) String height,
                         @RequestParam(required = false) String weight,
                         @RequestParam(required = false) String disease,
                         HttpSession session,
                         Model model) {
        String loginId = getLoginId(session);
        if (loginId == null) {
            return "redirect:/member?action=loginForm";
        }

        try {
            MemberDto member = new MemberDto();
            member.setLoginId(loginId);
            member.setName(name);
            member.setHeight(parseDoubleOrNull(height));
            member.setWeight(parseDoubleOrNull(weight));
            member.setDisease(disease);

            memberService.modifyMember(member);
            session.setAttribute("memberName", member.getName());

            return "redirect:/member?action=profile";
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("member", memberService.getMember(loginId));
            model.addAttribute("error", e.getMessage());
            return memberProfileView();
        }
    }

    @PostMapping(params = "action=delete")
    public String remove(HttpSession session) {
        String loginId = getLoginId(session);
        if (loginId == null) {
            return "redirect:/member?action=loginForm";
        }

        memberService.removeMember(loginId);
        session.invalidate();

        return "redirect:/diet/home";
    }

    @GetMapping(params = "action=memberList")
    public String memberList(HttpSession session, Model model) {
        String loginId = getLoginId(session);
        if (loginId == null) {
            return "redirect:/member?action=loginForm";
        }

        if (!ADMIN_LOGIN_ID.equals(loginId)) {
            model.addAttribute("error", "관리자만 접근할 수 있는 페이지입니다.");
            return "index";
        }

        List<MemberDto> members = memberService.getAllMembers();
        model.addAttribute("members", members);
        return memberAdminListView();
    }

    @GetMapping(params = "!action")
    public String defaultPage() {
        return "index";
    }

    private String getLoginId(HttpSession session) {
        return session == null ? null : (String) session.getAttribute(SESSION_LOGIN_ID);
    }

    private Double parseDoubleOrNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String memberSignupView() {
        return "member/memberSignup";
    }

    private String memberLoginView() {
        return "member/memberLogin";
    }

    private String memberProfileView() {
        return "member/memberProfile";
    }

    private String memberAdminListView() {
        return "member/memberAdminList";
    }
}
