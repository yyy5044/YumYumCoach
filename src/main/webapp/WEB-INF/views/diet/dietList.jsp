<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>나의 식단 기록 — YumYumCoach</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
</head>
<body>
<div class="app-shell">
    <%@ include file="/WEB-INF/inc/header.jspf" %>

    <main>
        <div class="container">

            <div class="flex-between mb-2">
                <div>
                    <h1 class="mb-0">나의 식단 기록</h1>
                    <p class="muted mt-0">기록한 식단을 확인하고 상세 정보를 볼 수 있습니다.</p>
                </div>
                <div class="btn-group">
                    <a class="btn btn--sm btn--ghost" href="${pageContext.request.contextPath}/diet/main">← 식단 메인</a>
                    <a class="btn btn--sm btn--primary" href="${pageContext.request.contextPath}/diet/searchFood">+ 새 식단 추가</a>
                </div>
            </div>

            <c:choose>
                <c:when test="${empty dietList}">
                    <div class="table-empty">
                        아직 등록된 식단 기록이 없습니다.<br>
                        <a class="btn btn--primary mt-2" href="${pageContext.request.contextPath}/diet/searchFood">첫 식단 만들기</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="card">
                        <table class="table table--center">
                            <thead>
                                <tr>
                                    <th>#</th>
                                    <th>등록 일시</th>
                                    <th style="text-align:left;">식단 내용</th>
                                    <th>음식 수</th>
                                    <th></th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="diet" items="${dietList}">
                                    <tr>
                                        <td><strong>${diet.dietId}</strong></td>
                                        <td>${diet.regDate}</td>
                                        <td style="text-align:left;">
                                            <strong>${diet.items[0].food.name}</strong>
                                            <c:if test="${diet.items.size() > 1}">
                                                <span class="muted">외 ${diet.items.size() - 1}건</span>
                                            </c:if>
                                        </td>
                                        <td><span class="badge badge--info">${diet.items.size()}</span></td>
                                        <td>
                                            <a class="btn btn--sm" href="${pageContext.request.contextPath}/diet/detail?dietId=${diet.dietId}">상세보기</a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                    <p class="muted mt-2">총 ${dietList.size()}건의 식단 기록이 있습니다.</p>
                </c:otherwise>
            </c:choose>

        </div>
    </main>

    <%@ include file="/WEB-INF/inc/footer.jspf" %>
</div>
</body>
</html>
