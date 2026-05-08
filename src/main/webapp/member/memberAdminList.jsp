<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>전체 회원 목록 (관리자) — YumYumCoach</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
</head>
<body>
<div class="app-shell">
    <%@ include file="/WEB-INF/inc/header.jspf" %>

    <main>
        <div class="container">

            <div class="flex-between mb-2">
                <div>
                    <h1 class="mb-0">전체 회원 목록</h1>
                    <p class="muted mt-0">관리자 전용 페이지입니다.</p>
                </div>
                <a class="btn btn--sm btn--ghost" href="index.jsp">← 메인</a>
            </div>

            <c:choose>
                <c:when test="${empty members}">
                    <div class="table-empty">등록된 회원이 없습니다.</div>
                </c:when>
                <c:otherwise>

                    <div class="stats-grid mb-2">
                        <div class="stat stat--primary">
                            <div class="stat__label">전체 회원</div>
                            <div class="stat__value">${members.size()} <small>명</small></div>
                        </div>
                        <c:set var="activeCount" value="0"/>
                        <c:forEach var="m" items="${members}">
                            <c:if test="${m.status == 'ACTIVE'}">
                                <c:set var="activeCount" value="${activeCount + 1}"/>
                            </c:if>
                        </c:forEach>
                        <div class="stat">
                            <div class="stat__label">활성 회원</div>
                            <div class="stat__value">${activeCount} <small>명</small></div>
                        </div>
                        <div class="stat">
                            <div class="stat__label">탈퇴 회원</div>
                            <div class="stat__value">${members.size() - activeCount} <small>명</small></div>
                        </div>
                    </div>

                    <div class="card">
                        <table class="table table--center">
                            <thead>
                                <tr>
                                    <th>아이디</th>
                                    <th>이름</th>
                                    <th>키 (cm)</th>
                                    <th>몸무게 (kg)</th>
                                    <th>질병 / 알레르기</th>
                                    <th>상태</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="m" items="${members}">
                                    <tr>
                                        <td><strong>${m.loginId}</strong></td>
                                        <td>${m.name}</td>
                                        <td>${m.height != null ? m.height : '-'}</td>
                                        <td>${m.weight != null ? m.weight : '-'}</td>
                                        <td>${not empty m.disease ? m.disease : '-'}</td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${m.status == 'ACTIVE'}">
                                                    <span class="badge badge--ok">ACTIVE</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge badge--muted">INACTIVE</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>

        </div>
    </main>

    <%@ include file="/WEB-INF/inc/footer.jspf" %>
</div>
</body>
</html>
