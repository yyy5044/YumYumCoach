<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>음식 검색 — YumYumCoach</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
</head>
<body>
<div class="app-shell">
    <%@ include file="/WEB-INF/inc/header.jspf" %>

    <main>
        <div class="container">

            <div class="flex-between mb-2">
                <div>
                    <h1 class="mb-0">음식 검색 & 식단 추가</h1>
                    <p class="muted mt-0">식품을 검색하고 인분을 골라 오늘의 식단에 담으세요.</p>
                </div>
                <a class="btn btn--sm btn--ghost" href="diet?action=main">← 식단 메인</a>
            </div>

            <div class="card">
                <form class="search-bar" action="diet" method="get">
                    <input type="hidden" name="action" value="searchFood">
                    <input class="input" type="text" name="name"
                           placeholder="🔍 음식 이름으로 검색하세요 (예: 김치찌개)"
                           value="${param.name}" autofocus>
                    <button type="submit" class="btn btn--primary">검색</button>
                </form>
            </div>

            <%-- 카트 --%>
            <c:if test="${not empty sessionScope.cart}">
                <div class="card cart-card mt-3">
                    <div class="card__header">
                        <div>
                            <h3 class="card__title">🧺 현재 담긴 식단 (${sessionScope.cart.size()}개 항목)</h3>
                            <p class="card__subtitle">아래 음식으로 식단 기록을 만들 수 있습니다.</p>
                        </div>
                        <form class="inline-form" action="diet" method="get">
                            <input type="hidden" name="action" value="saveDiet">
                            <button type="submit" class="btn btn--primary">이 식단으로 저장</button>
                        </form>
                    </div>
                    <table class="table table--center">
                        <thead>
                            <tr>
                                <th>식품명</th>
                                <th>수량</th>
                                <th>총 칼로리</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="item" items="${sessionScope.cart}">
                                <tr>
                                    <td><strong>${item.food.name}</strong></td>
                                    <td>${item.amount} 인분</td>
                                    <td><fmt:formatNumber value="${item.totalKcal}" pattern="#,##0.0"/> kcal</td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:if>

            <%-- 검색 결과 --%>
            <div class="section">
                <h2 class="section__title">검색 결과</h2>

                <c:choose>
                    <c:when test="${not empty foods}">
                        <div class="card">
                            <table class="table table--center">
                                <thead>
                                    <tr>
                                        <th style="text-align:left;">식품명</th>
                                        <th>카테고리</th>
                                        <th>kcal</th>
                                        <th>단백질(g)</th>
                                        <th>지방(g)</th>
                                        <th>탄수화물(g)</th>
                                        <th>담기</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="food" items="${foods}">
                                        <tr>
                                            <td style="text-align:left;"><strong>${food.name}</strong></td>
                                            <td><span class="badge badge--info">${food.category}</span></td>
                                            <td>${food.kcal}</td>
                                            <td>${food.protein}</td>
                                            <td>${food.fat}</td>
                                            <td>${food.carbo}</td>
                                            <td>
                                                <form action="diet" method="post" style="display:flex; gap:6px; align-items:center; justify-content:center;">
                                                    <input type="hidden" name="action" value="addDiet">
                                                    <input type="hidden" name="code" value="${food.code}">
                                                    <input type="hidden" name="name" value="${param.name}">
                                                    <input class="input input--num" type="number" name="amount" value="1" min="1">
                                                    <button type="submit" class="btn btn--sm btn--primary">+ 추가</button>
                                                </form>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:when>
                    <c:when test="${not empty param.name}">
                        <div class="table-empty">
                            <strong>'${param.name}'</strong>에 대한 검색 결과가 없습니다.
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="table-empty">
                            검색어를 입력하고 음식을 찾아보세요.
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>

        </div>
    </main>

    <%@ include file="/WEB-INF/inc/footer.jspf" %>
</div>
</body>
</html>
