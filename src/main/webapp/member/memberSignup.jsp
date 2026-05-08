<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>회원가입 — YumYumCoach</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
</head>
<body>
<div class="app-shell">
    <%@ include file="/WEB-INF/inc/header.jspf" %>

    <main>
        <div class="auth-shell">
            <div class="auth-card">
                <h1 class="auth-card__title">회원가입</h1>
                <p class="auth-card__subtitle">균형 잡힌 식단을 위한 첫걸음</p>

                <c:if test="${not empty error}">
                    <div class="alert alert--error">${error}</div>
                </c:if>

                <form action="member" method="post">
                    <input type="hidden" name="action" value="signup">

                    <div class="form-row">
                        <label for="loginId">아이디 <span class="muted">*</span></label>
                        <input id="loginId" class="input" type="text" name="loginId"
                               required autofocus autocomplete="username">
                    </div>

                    <div class="form-row">
                        <label for="password">비밀번호 <span class="muted">*</span></label>
                        <input id="password" class="input" type="password" name="password"
                               required autocomplete="new-password">
                    </div>

                    <div class="form-row">
                        <label for="name">이름 <span class="muted">*</span></label>
                        <input id="name" class="input" type="text" name="name" required>
                    </div>

                    <div class="form-row">
                        <label for="height">키 (cm)</label>
                        <input id="height" class="input" type="number" step="0.1" name="height" placeholder="예: 172.4">
                    </div>

                    <div class="form-row">
                        <label for="weight">몸무게 (kg)</label>
                        <input id="weight" class="input" type="number" step="0.1" name="weight" placeholder="예: 68.2">
                    </div>

                    <div class="form-row">
                        <label for="disease">질병 / 알레르기</label>
                        <input id="disease" class="input" type="text" name="disease" placeholder="없으면 공란">
                        <span class="hint">예: 견과류 알레르기, 당뇨, 고혈압 등</span>
                    </div>

                    <div class="btn-group mt-2">
                        <button type="submit" class="btn btn--primary btn--block">가입하기</button>
                    </div>
                </form>

                <div class="auth-card__footer">
                    이미 계정이 있나요?
                    <a href="member?action=loginForm">로그인</a>
                </div>
            </div>
        </div>
    </main>

    <%@ include file="/WEB-INF/inc/footer.jspf" %>
</div>
</body>
</html>
