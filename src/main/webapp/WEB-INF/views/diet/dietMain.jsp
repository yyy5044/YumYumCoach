<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>식단 관리 — YumYumCoach</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
</head>
<body>
<div class="app-shell">
    <%@ include file="/WEB-INF/inc/header.jspf" %>

    <main>
        <div class="container">

            <div class="flex-between mb-2">
                <div>
                    <h1 class="mb-0">식단 관리</h1>
                    <p class="muted mt-0">오늘 무엇을 드셨나요? 음식을 검색해 기록하고 영양을 분석하세요.</p>
                </div>
                <a class="btn btn--sm btn--ghost" href="${pageContext.request.contextPath}/diet/home">← 메인</a>
            </div>

            <div class="menu-grid">
                <a class="menu-item" href="${pageContext.request.contextPath}/diet/searchFood">
                    <span class="menu-item__icon">🔍</span>
                    <h3 class="menu-item__title">음식 검색 & 식단 추가</h3>
                    <p class="menu-item__desc">식품을 검색하고 인분을 골라 식단에 담아두세요.</p>
                </a>
                <a class="menu-item" href="${pageContext.request.contextPath}/diet/list">
                    <span class="menu-item__icon">📒</span>
                    <h3 class="menu-item__title">나의 식단 기록</h3>
                    <p class="menu-item__desc">지금까지 등록한 식단 기록을 한눈에 확인합니다.</p>
                </a>
                <a class="menu-item" href="${pageContext.request.contextPath}/diet/analyze">
                    <span class="menu-item__icon">📊</span>
                    <h3 class="menu-item__title">오늘의 영양 분석</h3>
                    <p class="menu-item__desc">탄·단·지 균형과 칼로리 달성률을 자동 분석합니다.</p>
                </a>
            </div>

        </div>
    </main>

    <%@ include file="/WEB-INF/inc/footer.jspf" %>
</div>
</body>
</html>
