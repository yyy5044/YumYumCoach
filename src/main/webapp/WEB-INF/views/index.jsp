<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>YumYumCoach — 매일의 식단을 똑똑하게</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
</head>
<body>
<div class="app-shell">
    <%@ include file="/WEB-INF/inc/header.jspf" %>

    <main>
        <div class="container">

            <section class="hero">
                <span class="hero__eyebrow">🥗 맞춤 식단 코칭 서비스</span>
                <h1 class="hero__title">
                    오늘의 한 끼, <em>YumYumCoach</em>와 함께
                </h1>
                <p class="hero__lead">
                    음식을 검색해 식단을 기록하고, 한국인 영양소 섭취 기준에 맞춰
                    탄·단·지 균형과 칼로리 달성률을 한눈에 확인하세요.
                </p>
                <div class="hero__actions">
                    <c:choose>
                        <c:when test="${not empty sessionScope.loginId}">
                            <a class="btn btn--primary btn--lg" href="${pageContext.request.contextPath}/diet/main">식단 관리 시작</a>
                            <a class="btn btn--lg" href="${pageContext.request.contextPath}/diet/analyze">오늘의 영양 분석</a>
                        </c:when>
                        <c:otherwise>
                            <a class="btn btn--primary btn--lg" href="member?action=loginForm">로그인</a>
                        </c:otherwise>
                    </c:choose>
                </div>
            </section>

            <c:if test="${not empty sessionScope.loginId}">
                <div class="alert alert--success">
                    <strong>${sessionScope.memberName}</strong>(${sessionScope.loginId})님,
                    오늘도 균형 잡힌 식단으로 건강을 챙겨보세요!
                </div>
            </c:if>

            <section class="section">
                <h2 class="section__title">주요 기능</h2>
                <div class="menu-grid">
                    <a class="menu-item" href="${pageContext.request.contextPath}/diet/searchFood">
                        <span class="menu-item__icon">🔍</span>
                        <h3 class="menu-item__title">음식 검색 & 식단 추가</h3>
                        <p class="menu-item__desc">식품 데이터에서 검색하여 오늘의 한 끼를 기록합니다.</p>
                    </a>
                    <a class="menu-item" href="${pageContext.request.contextPath}/diet/list">
                        <span class="menu-item__icon">📒</span>
                        <h3 class="menu-item__title">나의 식단 기록</h3>
                        <p class="menu-item__desc">지난 식단을 한곳에서 확인하고 수정·삭제할 수 있습니다.</p>
                    </a>
                    <a class="menu-item" href="${pageContext.request.contextPath}/diet/analyze">
                        <span class="menu-item__icon">📊</span>
                        <h3 class="menu-item__title">오늘의 영양 분석</h3>
                        <p class="menu-item__desc">Atwater 공식 기반 탄·단·지 균형과 권장 섭취량을 분석합니다.</p>
                    </a>
                    <a class="menu-item" href="member?action=profile">
                        <span class="menu-item__icon">👤</span>
                        <h3 class="menu-item__title">내 정보 관리</h3>
                        <p class="menu-item__desc">키·몸무게·알레르기 등 개인 정보를 관리합니다.</p>
                    </a>
                    <c:if test="${sessionScope.loginId == 'admin'}">
                        <a class="menu-item" href="member?action=memberList">
                            <span class="menu-item__icon">🛠</span>
                            <h3 class="menu-item__title">[관리자] 전체 회원 목록</h3>
                            <p class="menu-item__desc">가입된 모든 회원을 확인할 수 있습니다.</p>
                        </a>
                    </c:if>
                </div>
            </section>

        </div>
    </main>

    <%@ include file="/WEB-INF/inc/footer.jspf" %>
</div>
</body>
</html>
