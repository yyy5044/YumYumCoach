<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>식단 수정 — YumYumCoach</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
</head>
<body>
<div class="app-shell">
    <%@ include file="/WEB-INF/inc/header.jspf" %>

    <main>
        <div class="container">

            <div class="flex-between mb-2">
                <div>
                    <h1 class="mb-0">식단 기록 수정 #${diet.dietId}</h1>
                    <p class="muted mt-0">${diet.regDate} 등록 · 각 음식의 수량(인분)을 조정하세요.</p>
                </div>
                <a class="btn btn--sm btn--ghost" href="${pageContext.request.contextPath}/diet/detail?dietId=${diet.dietId}">← 상세</a>
            </div>

            <c:choose>
                <c:when test="${empty diet}">
                    <div class="alert alert--error">해당 식단 기록을 찾을 수 없습니다.</div>
                </c:when>
                <c:otherwise>
                    <div class="card">
                        <form action="${pageContext.request.contextPath}/diet/updateDiet" method="post">
                            <input type="hidden" name="dietId" value="${diet.dietId}">

                            <table class="table table--center">
                                <thead>
                                    <tr>
                                        <th style="text-align:left;">식품명</th>
                                        <th>카테고리</th>
                                        <th>1인분 칼로리</th>
                                        <th>수량 (인분)</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="item" items="${diet.items}">
                                        <tr>
                                            <td style="text-align:left;"><strong>${item.food.name}</strong></td>
                                            <td><span class="badge badge--info">${item.food.category}</span></td>
                                            <td>${item.food.kcal} kcal</td>
                                            <td>
                                                <input class="input input--num" type="number" name="amount"
                                                       value="${item.amount}" min="1">
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>

                            <div class="btn-group mt-3">
                                <button type="submit" class="btn btn--primary">💾 저장</button>
                                <a class="btn" href="${pageContext.request.contextPath}/diet/detail?dietId=${diet.dietId}">취소</a>
                            </div>
                        </form>
                    </div>
                </c:otherwise>
            </c:choose>

        </div>
    </main>

    <%@ include file="/WEB-INF/inc/footer.jspf" %>
</div>
</body>
</html>
