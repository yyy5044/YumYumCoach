<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>로그인 — YumYumCoach</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
</head>
<body>
<div class="app-shell">
    <%@ include file="/WEB-INF/inc/header.jspf" %>

    <main>
        <div class="auth-shell">
            <div class="auth-card">
                <h1 class="auth-card__title">로그인</h1>
                <p class="auth-card__subtitle">YumYumCoach 계정으로 로그인하세요</p>

                <c:if test="${not empty error}">
                    <div class="alert alert--error">${error}</div>
                </c:if>

                <form action="member" method="post">
                    <input type="hidden" name="action" value="login">

                    <div class="form-row">
                        <label for="loginId">아이디</label>
                        <input id="loginId" class="input" type="text" name="loginId"
                               required autofocus autocomplete="username"
                               placeholder="예: admin">
                    </div>

                    <div class="form-row">
                        <label for="password">비밀번호</label>
                        <input id="password" class="input" type="password" name="password"
                               required autocomplete="current-password">
                    </div>

                    <div class="btn-group mt-2">
                        <button type="submit" class="btn btn--primary btn--block">로그인</button>
                    </div>
                </form>

                <div class="auth-card__footer">
                    아직 계정이 없나요?
                    <a href="member?action=signupForm">회원가입</a>
                </div>
            </div>
        </div>
    </main>

    <%@ include file="/WEB-INF/inc/footer.jspf" %>
</div>
</body>
</html>
