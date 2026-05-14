<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>식단 상세 — YumYumCoach</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
</head>
<body>
<div class="app-shell">
    <%@ include file="/WEB-INF/inc/header.jspf" %>

    <main>
        <div class="container">

            <div class="flex-between mb-2">
                <div>
                    <h1 class="mb-0">식단 기록 #${diet.dietId}</h1>
                    <p class="muted mt-0">${diet.regDate} 등록 · 작성자 ${diet.userId}</p>
                </div>
                <div class="btn-group">
                    <a class="btn btn--sm btn--ghost" href="${pageContext.request.contextPath}/diet/list">← 목록</a>
                </div>
            </div>

            <c:choose>
                <c:when test="${empty diet}">
                    <div class="alert alert--error">해당 식단 기록을 찾을 수 없습니다.</div>
                </c:when>
                <c:otherwise>

                    <%-- 합계 요약 카드 --%>
                    <div class="stats-grid mb-2">
                        <div class="stat stat--primary">
                            <div class="stat__label">총 칼로리</div>
                            <div class="stat__value">
                                <fmt:formatNumber value="${diet.totalKcal}" pattern="#,##0.0"/>
                                <small>kcal</small>
                            </div>
                        </div>
                        <div class="stat">
                            <div class="stat__label">탄수화물</div>
                            <div class="stat__value">
                                <fmt:formatNumber value="${diet.totalCarbo}" pattern="#,##0.0"/>
                                <small>g</small>
                            </div>
                        </div>
                        <div class="stat">
                            <div class="stat__label">단백질</div>
                            <div class="stat__value">
                                <fmt:formatNumber value="${diet.totalProtein}" pattern="#,##0.0"/>
                                <small>g</small>
                            </div>
                        </div>
                        <div class="stat">
                            <div class="stat__label">지방</div>
                            <div class="stat__value">
                                <fmt:formatNumber value="${diet.totalFat}" pattern="#,##0.0"/>
                                <small>g</small>
                            </div>
                        </div>
                    </div>

                    <%-- 음식 목록 --%>
                    <div class="card">
                        <h3 class="card__title">섭취한 음식 목록</h3>
                        <table class="table table--center">
                            <thead>
                                <tr>
                                    <th style="text-align:left;">식품명</th>
                                    <th>카테고리</th>
                                    <th>수량(인분)</th>
                                    <th>kcal</th>
                                    <th>단백질(g)</th>
                                    <th>지방(g)</th>
                                    <th>탄수화물(g)</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="item" items="${diet.items}">
                                    <tr>
                                        <td style="text-align:left;"><strong>${item.food.name}</strong></td>
                                        <td><span class="badge badge--info">${item.food.category}</span></td>
                                        <td>${item.amount}</td>
                                        <td><fmt:formatNumber value="${item.food.kcal * item.amount}" pattern="#,##0.0"/></td>
                                        <td><fmt:formatNumber value="${item.food.protein * item.amount}" pattern="#,##0.0"/></td>
                                        <td><fmt:formatNumber value="${item.food.fat * item.amount}" pattern="#,##0.0"/></td>
                                        <td><fmt:formatNumber value="${item.food.carbo * item.amount}" pattern="#,##0.0"/></td>
                                    </tr>
                                </c:forEach>
                                <tr class="total-row">
                                    <td colspan="3" style="text-align:left;">합계</td>
                                    <td><fmt:formatNumber value="${diet.totalKcal}" pattern="#,##0.0"/></td>
                                    <td><fmt:formatNumber value="${diet.totalProtein}" pattern="#,##0.0"/></td>
                                    <td><fmt:formatNumber value="${diet.totalFat}" pattern="#,##0.0"/></td>
                                    <td><fmt:formatNumber value="${diet.totalCarbo}" pattern="#,##0.0"/></td>
                                </tr>
                            </tbody>
                        </table>

                        <div class="btn-group mt-3">
                            <a class="btn btn--primary" href="${pageContext.request.contextPath}/diet/editForm?dietId=${diet.dietId}">✏️ 수정</a>
                            <form class="inline-form" action="${pageContext.request.contextPath}/diet/deleteDiet" method="post"
                                  onsubmit="return confirm('정말 이 식단 기록을 삭제하시겠습니까?');">
                                <input type="hidden" name="dietId" value="${diet.dietId}">
                                <button type="submit" class="btn btn--danger">🗑 삭제</button>
                            </form>
                            <a class="btn" href="${pageContext.request.contextPath}/diet/list">목록으로</a>
                        </div>
                    </div>

                </c:otherwise>
            </c:choose>

        </div>
    </main>

    <%@ include file="/WEB-INF/inc/footer.jspf" %>
</div>
</body>
</html>
