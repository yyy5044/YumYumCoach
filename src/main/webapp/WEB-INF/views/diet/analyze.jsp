<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>오늘의 영양 분석 — YumYumCoach</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
</head>
<body>
<div class="app-shell">
    <%@ include file="/WEB-INF/inc/header.jspf" %>

    <main>
        <div class="container">

            <div class="flex-between mb-2">
                <div>
                    <h1 class="mb-0">오늘의 영양 성분 분석</h1>
                    <p class="muted mt-0"><strong>${date}</strong> 기준 식단 분석 결과입니다.</p>
                </div>
                <div class="btn-group">
                    <a class="btn btn--sm btn--ghost" href="${pageContext.request.contextPath}/diet/main">← 식단 메인</a>
                    <a class="btn btn--sm" href="${pageContext.request.contextPath}/diet/list">전체 기록 보기</a>
                </div>
            </div>

            <c:choose>
                <c:when test="${empty todayDiets}">
                    <div class="table-empty">
                        오늘 등록된 식단 기록이 없습니다.<br>
                        <a class="btn btn--primary mt-2" href="${pageContext.request.contextPath}/diet/searchFood">지금 식단 기록하기</a>
                    </div>
                </c:when>
                <c:otherwise>

                    <%-- 합계 stat cards --%>
                    <div class="stats-grid mb-2">
                        <div class="stat stat--primary">
                            <div class="stat__label">오늘 총 칼로리</div>
                            <div class="stat__value">
                                <fmt:formatNumber value="${totalKcal}" pattern="#,##0.0"/>
                                <small>kcal</small>
                            </div>
                        </div>
                        <div class="stat">
                            <div class="stat__label">탄수화물</div>
                            <div class="stat__value">
                                <fmt:formatNumber value="${totalCarbo}" pattern="#,##0.0"/>
                                <small>g</small>
                            </div>
                        </div>
                        <div class="stat">
                            <div class="stat__label">단백질</div>
                            <div class="stat__value">
                                <fmt:formatNumber value="${totalProtein}" pattern="#,##0.0"/>
                                <small>g</small>
                            </div>
                        </div>
                        <div class="stat">
                            <div class="stat__label">지방</div>
                            <div class="stat__value">
                                <fmt:formatNumber value="${totalFat}" pattern="#,##0.0"/>
                                <small>g</small>
                            </div>
                        </div>
                    </div>

                    <%-- 오늘의 식단 기록 --%>
                    <div class="section">
                        <h2 class="section__title">오늘 기록된 식단 (${todayDiets.size()}건)</h2>
                        <div class="card">
                            <table class="table table--center">
                                <thead>
                                    <tr>
                                        <th>#</th>
                                        <th>등록 일시</th>
                                        <th>음식 수</th>
                                        <th>합계 칼로리</th>
                                        <th></th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="d" items="${todayDiets}">
                                        <tr>
                                            <td><strong>${d.dietId}</strong></td>
                                            <td>${d.regDate}</td>
                                            <td><span class="badge badge--info">${d.items.size()}</span></td>
                                            <td><fmt:formatNumber value="${d.totalKcal}" pattern="#,##0.0"/> kcal</td>
                                            <td><a class="btn btn--sm" href="${pageContext.request.contextPath}/diet/detail?dietId=${d.dietId}">상세보기</a></td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>

                    <%-- 공식 1. Atwater 공식 --%>
                    <div class="section">
                        <h2 class="section__title"><span class="step">1</span> 영양소별 칼로리 환산 (Atwater 공식)</h2>
                        <p class="formula">
                            공식: 탄수화물 × 4 kcal/g + 단백질 × 4 kcal/g + 지방 × 9 kcal/g
                        </p>
                        <div class="card">
                            <table class="table table--center">
                                <thead>
                                    <tr>
                                        <th style="text-align:left;">영양소</th>
                                        <th>섭취량 (g)</th>
                                        <th>환산식</th>
                                        <th>환산 칼로리 (kcal)</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr>
                                        <td style="text-align:left;"><strong>탄수화물</strong></td>
                                        <td><fmt:formatNumber value="${totalCarbo}" pattern="#,##0.0"/></td>
                                        <td class="muted"><fmt:formatNumber value="${totalCarbo}" pattern="#,##0.0"/> × 4</td>
                                        <td><strong><fmt:formatNumber value="${kcalFromCarbo}" pattern="#,##0.0"/></strong></td>
                                    </tr>
                                    <tr>
                                        <td style="text-align:left;"><strong>단백질</strong></td>
                                        <td><fmt:formatNumber value="${totalProtein}" pattern="#,##0.0"/></td>
                                        <td class="muted"><fmt:formatNumber value="${totalProtein}" pattern="#,##0.0"/> × 4</td>
                                        <td><strong><fmt:formatNumber value="${kcalFromProtein}" pattern="#,##0.0"/></strong></td>
                                    </tr>
                                    <tr>
                                        <td style="text-align:left;"><strong>지방</strong></td>
                                        <td><fmt:formatNumber value="${totalFat}" pattern="#,##0.0"/></td>
                                        <td class="muted"><fmt:formatNumber value="${totalFat}" pattern="#,##0.0"/> × 9</td>
                                        <td><strong><fmt:formatNumber value="${kcalFromFat}" pattern="#,##0.0"/></strong></td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>
                    </div>

                    <%-- 공식 2. 탄단지 에너지 비율 --%>
                    <div class="section">
                        <h2 class="section__title"><span class="step">2</span> 탄·단·지 에너지 비율</h2>
                        <p class="formula">
                            공식: (영양소 환산 kcal ÷ 환산 합계 kcal) × 100
                            &nbsp;|&nbsp;
                            권장: 탄 55~65% · 단 7~20% · 지 15~30%
                        </p>
                        <div class="card">
                            <table class="table table--center">
                                <thead>
                                    <tr>
                                        <th style="text-align:left;">영양소</th>
                                        <th>비율</th>
                                        <th>권장 범위</th>
                                        <th>평가</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:set var="carboLow"  value="${ratioCarbo < 55}"/>
                                    <c:set var="carboOver" value="${ratioCarbo > 65}"/>
                                    <c:set var="proLow"  value="${ratioProtein < 7}"/>
                                    <c:set var="proOver" value="${ratioProtein > 20}"/>
                                    <c:set var="fatLow"  value="${ratioFat < 15}"/>
                                    <c:set var="fatOver" value="${ratioFat > 30}"/>

                                    <tr>
                                        <td style="text-align:left;"><strong>탄수화물</strong></td>
                                        <td><fmt:formatNumber value="${ratioCarbo}" pattern="#,##0.0"/>%</td>
                                        <td class="muted">55 ~ 65%</td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${carboLow}"><span class="badge badge--low">부족</span></c:when>
                                                <c:when test="${carboOver}"><span class="badge badge--over">과다</span></c:when>
                                                <c:otherwise><span class="badge badge--ok">적정</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td style="text-align:left;"><strong>단백질</strong></td>
                                        <td><fmt:formatNumber value="${ratioProtein}" pattern="#,##0.0"/>%</td>
                                        <td class="muted">7 ~ 20%</td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${proLow}"><span class="badge badge--low">부족</span></c:when>
                                                <c:when test="${proOver}"><span class="badge badge--over">과다</span></c:when>
                                                <c:otherwise><span class="badge badge--ok">적정</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td style="text-align:left;"><strong>지방</strong></td>
                                        <td><fmt:formatNumber value="${ratioFat}" pattern="#,##0.0"/>%</td>
                                        <td class="muted">15 ~ 30%</td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${fatLow}"><span class="badge badge--low">부족</span></c:when>
                                                <c:when test="${fatOver}"><span class="badge badge--over">과다</span></c:when>
                                                <c:otherwise><span class="badge badge--ok">적정</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>
                    </div>

                    <%-- 공식 3. 권장 섭취량 대비 --%>
                    <div class="section">
                        <h2 class="section__title"><span class="step">3</span> 1일 권장 섭취량 대비</h2>
                        <p class="formula">
                            공식: (실제 섭취량 ÷ 권장 섭취량) × 100
                            &nbsp;|&nbsp;
                            기준: 칼로리 ${recKcal} kcal · 탄 ${recCarbo}g · 단 ${recProtein}g · 지 ${recFat}g
                        </p>
                        <div class="card">
                            <table class="table table--center">
                                <thead>
                                    <tr>
                                        <th style="text-align:left;">항목</th>
                                        <th>섭취량</th>
                                        <th>권장량</th>
                                        <th>달성률</th>
                                        <th style="width: 320px;">막대 그래프</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <%-- 칼로리 --%>
                                    <c:set var="pct" value="${pctKcal}"/>
                                    <c:set var="barWidth" value="${pct > 100 ? 100 : pct}"/>
                                    <c:set var="barClass" value="${pct < 80 ? 'low' : (pct > 120 ? 'over' : 'ok')}"/>
                                    <tr>
                                        <td style="text-align:left;"><strong>칼로리 (kcal)</strong></td>
                                        <td><fmt:formatNumber value="${totalKcal}" pattern="#,##0.0"/></td>
                                        <td class="muted"><fmt:formatNumber value="${recKcal}" pattern="#,##0.0"/></td>
                                        <td>
                                            <fmt:formatNumber value="${pct}" pattern="#,##0.0"/>%
                                            <c:choose>
                                                <c:when test="${pct < 80}"><span class="badge badge--low">부족</span></c:when>
                                                <c:when test="${pct > 120}"><span class="badge badge--over">과다</span></c:when>
                                                <c:otherwise><span class="badge badge--ok">적정</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td style="text-align:left;">
                                            <div class="bar-wrap"><div class="bar bar--${barClass}" style="width: ${barWidth}%;"></div></div>
                                        </td>
                                    </tr>

                                    <%-- 탄수화물 --%>
                                    <c:set var="pct" value="${pctCarbo}"/>
                                    <c:set var="barWidth" value="${pct > 100 ? 100 : pct}"/>
                                    <c:set var="barClass" value="${pct < 80 ? 'low' : (pct > 120 ? 'over' : 'ok')}"/>
                                    <tr>
                                        <td style="text-align:left;"><strong>탄수화물 (g)</strong></td>
                                        <td><fmt:formatNumber value="${totalCarbo}" pattern="#,##0.0"/></td>
                                        <td class="muted"><fmt:formatNumber value="${recCarbo}" pattern="#,##0.0"/></td>
                                        <td>
                                            <fmt:formatNumber value="${pct}" pattern="#,##0.0"/>%
                                            <c:choose>
                                                <c:when test="${pct < 80}"><span class="badge badge--low">부족</span></c:when>
                                                <c:when test="${pct > 120}"><span class="badge badge--over">과다</span></c:when>
                                                <c:otherwise><span class="badge badge--ok">적정</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td style="text-align:left;">
                                            <div class="bar-wrap"><div class="bar bar--${barClass}" style="width: ${barWidth}%;"></div></div>
                                        </td>
                                    </tr>

                                    <%-- 단백질 --%>
                                    <c:set var="pct" value="${pctProtein}"/>
                                    <c:set var="barWidth" value="${pct > 100 ? 100 : pct}"/>
                                    <c:set var="barClass" value="${pct < 80 ? 'low' : (pct > 120 ? 'over' : 'ok')}"/>
                                    <tr>
                                        <td style="text-align:left;"><strong>단백질 (g)</strong></td>
                                        <td><fmt:formatNumber value="${totalProtein}" pattern="#,##0.0"/></td>
                                        <td class="muted"><fmt:formatNumber value="${recProtein}" pattern="#,##0.0"/></td>
                                        <td>
                                            <fmt:formatNumber value="${pct}" pattern="#,##0.0"/>%
                                            <c:choose>
                                                <c:when test="${pct < 80}"><span class="badge badge--low">부족</span></c:when>
                                                <c:when test="${pct > 120}"><span class="badge badge--over">과다</span></c:when>
                                                <c:otherwise><span class="badge badge--ok">적정</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td style="text-align:left;">
                                            <div class="bar-wrap"><div class="bar bar--${barClass}" style="width: ${barWidth}%;"></div></div>
                                        </td>
                                    </tr>

                                    <%-- 지방 --%>
                                    <c:set var="pct" value="${pctFat}"/>
                                    <c:set var="barWidth" value="${pct > 100 ? 100 : pct}"/>
                                    <c:set var="barClass" value="${pct < 80 ? 'low' : (pct > 120 ? 'over' : 'ok')}"/>
                                    <tr>
                                        <td style="text-align:left;"><strong>지방 (g)</strong></td>
                                        <td><fmt:formatNumber value="${totalFat}" pattern="#,##0.0"/></td>
                                        <td class="muted"><fmt:formatNumber value="${recFat}" pattern="#,##0.0"/></td>
                                        <td>
                                            <fmt:formatNumber value="${pct}" pattern="#,##0.0"/>%
                                            <c:choose>
                                                <c:when test="${pct < 80}"><span class="badge badge--low">부족</span></c:when>
                                                <c:when test="${pct > 120}"><span class="badge badge--over">과다</span></c:when>
                                                <c:otherwise><span class="badge badge--ok">적정</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td style="text-align:left;">
                                            <div class="bar-wrap"><div class="bar bar--${barClass}" style="width: ${barWidth}%;"></div></div>
                                        </td>
                                    </tr>
                                </tbody>
                            </table>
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
