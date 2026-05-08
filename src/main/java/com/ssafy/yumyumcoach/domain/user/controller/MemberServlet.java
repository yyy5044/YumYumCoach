package com.ssafy.yumyumcoach.domain.user.controller;

import com.ssafy.yumyumcoach.domain.user.dto.MemberDto;
import com.ssafy.yumyumcoach.domain.user.service.MemberService;
import com.ssafy.yumyumcoach.domain.user.service.MemberServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

import com.ssafy.yumyumcoach.domain.common.util.ControllerHelper;

/**
 * 회원 도메인 컨트롤러 (JSP forward 방식 — DietServlet과 동일한 패턴)
 *
 * 액션 일람:
 *   signupForm  GET   회원가입 폼 화면
 *   signup      POST  회원가입 처리 → 로그인 페이지로
 *   loginForm   GET   로그인 폼 화면
 *   login       POST  로그인 처리 → 식단 메인으로
 *   logout      GET   로그아웃 → index
 *   profile     GET   내 정보 페이지 (로그인 필요)
 *   update      POST  내 정보 수정 (로그인 필요)
 *   delete      POST  탈퇴 (로그인 필요) → index
 */
@WebServlet("/member")
public class MemberServlet extends HttpServlet implements ControllerHelper {
    private static final long serialVersionUID = 1L;

    public static final String SESSION_LOGIN_ID = "loginId";
    public static final String ADMIN_LOGIN_ID = "admin";

    private final MemberService memberService = MemberServiceImpl.getInstance();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        process(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        process(request, response);
    }

    private void process(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = getAction(request);

        switch (action) {
            case "signupForm": doSignupForm(request, response); break;
            case "signup":     doSignup(request, response); break;
            case "loginForm":  doLoginForm(request, response); break;
            case "login":      doLogin(request, response); break;
            case "logout":     doLogout(request, response); break;
            case "profile":    doProfile(request, response); break;
            case "update":     doUpdate(request, response); break;
            case "delete":     doRemove(request, response); break;
            case "memberList": doMemberList(request, response); break;
            default:           forward(request, response, "/index.jsp"); break;
        }
    }

    // F106: 회원가입 폼
    private void doSignupForm(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        forward(request, response, "/member/memberSignup.jsp");
    }

    // F106: 회원가입 처리
    private void doSignup(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            MemberDto member = new MemberDto();
            member.setLoginId(request.getParameter("loginId"));
            member.setName(request.getParameter("name"));
            member.setHeight(parseDoubleOrNull(request.getParameter("height")));
            member.setWeight(parseDoubleOrNull(request.getParameter("weight")));
            member.setDisease(request.getParameter("disease"));

            String rawPassword = request.getParameter("password");
            memberService.signup(member, rawPassword);

            // 가입 성공 → 로그인 페이지로
            response.sendRedirect("member?action=loginForm");
        } catch (IllegalArgumentException | IllegalStateException e) {
            request.setAttribute("error", e.getMessage());
            forward(request, response, "/member/memberSignup.jsp");
        }
    }

    // F110: 로그인 폼
    private void doLoginForm(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        forward(request, response, "/member/memberLogin.jsp");
    }

    // F110: 로그인 처리
    private void doLogin(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String loginId = request.getParameter("loginId");
        String rawPassword = request.getParameter("password");

        MemberDto member = memberService.login(loginId, rawPassword);
        if (member == null) {
            request.setAttribute("error", "아이디 또는 비밀번호가 올바르지 않습니다.");
            forward(request, response, "/member/memberLogin.jsp");
            return;
        }

        // 세션에 loginId(String) 저장 — 식단의 userId로 그대로 사용
        HttpSession session = request.getSession(true);
        session.setAttribute(SESSION_LOGIN_ID, member.getLoginId());
        session.setAttribute("memberName", member.getName());

        // 로그인 후 메인 페이지로 (사용자가 식단/내정보/관리자메뉴 중 선택)
        response.sendRedirect("index.jsp");
    }

    // F110: 로그아웃
    private void doLogout(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        response.sendRedirect("index.jsp");
    }

    // F107: 내 정보 조회 (수정 폼 겸용)
    private void doProfile(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String loginId = getLoginIdOrRedirect(request, response);
        if (loginId == null) return;

        MemberDto member = memberService.getMember(loginId);
        request.setAttribute("member", member);
        forward(request, response, "/member/memberProfile.jsp");
    }

    // F108: 내 정보 수정
    private void doUpdate(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String loginId = getLoginIdOrRedirect(request, response);
        if (loginId == null) return;

        try {
            MemberDto member = new MemberDto();
            member.setLoginId(loginId); // 세션 기준 본인만 수정 가능
            member.setName(request.getParameter("name"));
            member.setHeight(parseDoubleOrNull(request.getParameter("height")));
            member.setWeight(parseDoubleOrNull(request.getParameter("weight")));
            member.setDisease(request.getParameter("disease"));

            memberService.modifyMember(member);

            // 세션의 표시 이름도 갱신
            if (member.getName() != null) {
                request.getSession().setAttribute("memberName", member.getName());
            }

            response.sendRedirect("member?action=profile");
        } catch (IllegalArgumentException | IllegalStateException e) {
            MemberDto current = memberService.getMember(loginId);
            request.setAttribute("member", current);
            request.setAttribute("error", e.getMessage());
            forward(request, response, "/member/memberProfile.jsp");
        }
    }

    // F109: 회원 탈퇴 (비활성화) → 세션 무효화 후 index로
    // 주의: HttpServlet에 protected doDelete()가 이미 있어 이름이 겹치므로 doRemove로 명명
    private void doRemove(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String loginId = getLoginIdOrRedirect(request, response);
        if (loginId == null) return;

        memberService.removeMember(loginId);
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();

        response.sendRedirect("index.jsp");
    }

    // F107(관리자): 전체 회원 목록 조회 — admin 계정만 접근 가능
    private void doMemberList(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String loginId = getLoginIdOrRedirect(request, response);
        if (loginId == null) return;

        if (!ADMIN_LOGIN_ID.equals(loginId)) {
            request.setAttribute("error", "관리자만 접근할 수 있는 페이지입니다.");
            forward(request, response, "/index.jsp");
            return;
        }

        List<MemberDto> members = memberService.getAllMembers();
        request.setAttribute("members", members);
        forward(request, response, "/member/memberAdminList.jsp");
    }

    // ===== 보조 메서드 =====

    /** 세션의 loginId를 반환. 없으면 로그인 폼으로 보내고 null 반환 */
    private String getLoginIdOrRedirect(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        String loginId = (session != null) ? (String) session.getAttribute(SESSION_LOGIN_ID) : null;
        if (loginId == null) {
            response.sendRedirect("member?action=loginForm");
            return null;
        }
        return loginId;
    }

    private Double parseDoubleOrNull(String s) {
        if (s == null || s.trim().isEmpty()) return null;
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
