<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>내 정보 — YumYumCoach</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
</head>
<body>
<div class="app-shell">
    <%@ include file="/WEB-INF/inc/header.jspf" %>

    <main>
        <div class="container-narrow">

            <div class="flex-between mb-2">
                <h1 class="mb-0">내 정보</h1>
                <a class="btn btn--sm btn--ghost" href="${pageContext.request.contextPath}/diet/home">← 메인</a>
            </div>

            <c:if test="${not empty error}">
                <div class="alert alert--error">${error}</div>
            </c:if>

            <c:choose>
                <c:when test="${empty member}">
                    <div class="alert alert--error">회원 정보를 불러올 수 없습니다.</div>
                </c:when>
                <c:otherwise>
                    <div class="card">
                        <div class="card__header">
                            <div>
                                <h2 class="card__title">${member.name}</h2>
                                <p class="card__subtitle">@${member.loginId}</p>
                            </div>
                            <span class="badge ${member.status == 'ACTIVE' ? 'badge--ok' : 'badge--muted'}">
                                ${member.status}
                            </span>
                        </div>

                        <form action="member" method="post">
                            <input type="hidden" name="action" value="update">

                            <div class="form-row">
                                <label>아이디</label>
                                <input class="input" type="text" value="${member.loginId}" readonly>
                                <span class="hint">아이디는 변경할 수 없습니다.</span>
                            </div>

                            <div class="form-row">
                                <label for="name">이름</label>
                                <input id="name" class="input" type="text" name="name" value="${member.name}" required>
                            </div>

                            <div class="form-row">
                                <label for="height">키 (cm)</label>
                                <input id="height" class="input" type="number" step="0.1"
                                       name="height" value="${member.height}">
                            </div>

                            <div class="form-row">
                                <label for="weight">몸무게 (kg)</label>
                                <input id="weight" class="input" type="number" step="0.1"
                                       name="weight" value="${member.weight}">
                            </div>

                            <div class="form-row">
                                <label for="disease">질병 / 알레르기</label>
                                <input id="disease" class="input" type="text"
                                       name="disease" value="${member.disease}">
                            </div>

                            <div class="btn-group mt-3">
                                <button type="submit" class="btn btn--primary">변경 사항 저장</button>
                                <a class="btn" href="${pageContext.request.contextPath}/diet/main">식단 메인으로</a>
                            </div>
                        </form>
                    </div>

                    <div class="card mt-3">
                        <h3 class="card__title">계정 관리</h3>
                        <p class="card__subtitle">탈퇴 시 모든 식단 데이터에 더 이상 접근할 수 없습니다.</p>
                        <div class="btn-group">
                            <a class="btn" href="member?action=logout">로그아웃</a>
                            <form class="inline-form" action="member" method="post"
                                  onsubmit="return confirm('정말 탈퇴하시겠습니까? 이 작업은 되돌릴 수 없습니다.');">
                                <input type="hidden" name="action" value="delete">
                                <button type="submit" class="btn btn--danger">회원 탈퇴</button>
                            </form>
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
