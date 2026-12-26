<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="nut" uri="http://www.fsb.tn/taglibs/nutri" %>
<%@ include file="/WEB-INF/fragments/header.jspf" %>
<%@ include file="/WEB-INF/fragments/nav.jspf" %>

<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.3/dist/chart.umd.min.js"></script>

<div class="flex flex-wrap items-center justify-between gap-4 mb-6">
    <div>
        <h1 class="text-xl font-semibold tracking-tight text-[#18181B]">Nutrition Summary</h1>
        <p class="text-xs text-[#52525B] mt-0.5">Compare your daily intake against your personal targets.</p>
    </div>
    <div class="flex items-center gap-2 no-print">
        <button type="button" onclick="window.print()" class="fsb-btn-secondary px-3 py-1.5 text-xs">
            Print
        </button>
        <a href="<c:url value='/menu?export=csv'/>" class="fsb-btn-primary px-3 py-1.5 text-xs">
            Export CSV
        </a>
    </div>
</div>

<c:if test="${not empty requestScope.erreur}">
    <div class="mb-6 rounded-[6px] border border-[#FECDD3] bg-[#FFF1F2] px-4 py-2.5 text-sm text-[#BE123C]">
        <c:out value="${requestScope.erreur}"/>
    </div>
</c:if>

<c:choose>
    <c:when test="${empty sessionScope.menu or sessionScope.menu.vide}">
        <div class="fsb-card p-12 text-center">
            <h2 class="text-base font-semibold text-[#18181B] mb-1">No meals in your menu</h2>
            <p class="text-sm text-[#52525B] mb-5">Add at least one meal to your menu to generate your nutrition summary.</p>
            <a href="<c:url value='/catalogue'/>" class="fsb-btn-primary inline-block px-4 py-2 text-sm">
                Go to catalog
            </a>
        </div>
    </c:when>
    <c:otherwise>
        <nut:niveau valeur="${totalCalories}" objectif="${objectif}" var="niveauLabel" scope="page"/>

        <c:set var="pctCal" value="${objectif > 0 ? (totalCalories / objectif) * 100 : 0}"/>
        <c:set var="pctCalBar" value="${pctCal > 100 ? 100 : pctCal}"/>
        <c:set var="pctProt" value="${goal.targetProteines > 0 ? (totalProteines / goal.targetProteines) * 100 : 0}"/>
        <c:set var="pctProtBar" value="${pctProt > 100 ? 100 : pctProt}"/>
        <c:set var="pctGluc" value="${goal.targetGlucides > 0 ? (totalGlucides / goal.targetGlucides) * 100 : 0}"/>
        <c:set var="pctGlucBar" value="${pctGluc > 100 ? 100 : pctGluc}"/>
        <c:set var="pctLip" value="${goal.targetLipides > 0 ? (totalLipides / goal.targetLipides) * 100 : 0}"/>
        <c:set var="pctLipBar" value="${pctLip > 100 ? 100 : pctLip}"/>

        <!-- Crisp KPI Strip with thin vertical dividers -->
        <div class="fsb-card mb-6 print-card">
            <div class="grid grid-cols-2 lg:grid-cols-4 divide-y lg:divide-y-0 lg:divide-x divide-[#E4E4E7]">
                <div class="p-5">
                    <span class="block text-[11px] font-medium uppercase tracking-wider text-[#A1A1AA]">Calories consumed</span>
                    <div class="text-2xl font-semibold text-[#18181B] tabular-nums mt-1">
                        <fmt:formatNumber value="${totalCalories}" maxFractionDigits="1"/> kcal
                    </div>
                    <span class="block text-xs text-[#52525B] tabular-nums mt-1">
                        Goal: <fmt:formatNumber value="${objectif}" maxFractionDigits="0"/> kcal
                    </span>
                </div>

                <div class="p-5">
                    <span class="block text-[11px] font-medium uppercase tracking-wider text-[#A1A1AA]">Energy status</span>
                    <div class="text-xl font-semibold mt-1.5 flex items-center gap-2">
                        <c:choose>
                            <c:when test="${niveauLabel == 'Équilibré'}">
                                <span class="w-2 h-2 rounded-full bg-[#166534]"></span>
                                <span class="text-[#166534]">Balanced</span>
                            </c:when>
                            <c:when test="${niveauLabel == 'Insuffisant'}">
                                <span class="w-2 h-2 rounded-full bg-[#D97706]"></span>
                                <span class="text-[#D97706]">Under target</span>
                            </c:when>
                            <c:otherwise>
                                <span class="w-2 h-2 rounded-full bg-[#BE123C]"></span>
                                <span class="text-[#BE123C]">Over target</span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <span class="block text-xs text-[#52525B] tabular-nums mt-1">Ideal range: 90% to 110%</span>
                </div>

                <div class="p-5">
                    <span class="block text-[11px] font-medium uppercase tracking-wider text-[#A1A1AA]">Protein</span>
                    <div class="text-2xl font-semibold text-[#18181B] tabular-nums mt-1">
                        <fmt:formatNumber value="${totalProteines}" maxFractionDigits="1"/> g
                    </div>
                    <span class="block text-xs text-[#52525B] tabular-nums mt-1">
                        Target: <fmt:formatNumber value="${goal.targetProteines}" maxFractionDigits="0"/> g
                    </span>
                </div>

                <div class="p-5">
                    <span class="block text-[11px] font-medium uppercase tracking-wider text-[#A1A1AA]">Carbs / Fat</span>
                    <div class="text-xl font-semibold text-[#18181B] tabular-nums mt-1.5">
                        <fmt:formatNumber value="${totalGlucides}" maxFractionDigits="0"/>g / <fmt:formatNumber value="${totalLipides}" maxFractionDigits="0"/>g
                    </div>
                    <span class="block text-xs text-[#52525B] tabular-nums mt-1">
                        Targets: <fmt:formatNumber value="${goal.targetGlucides}" maxFractionDigits="0"/>g / <fmt:formatNumber value="${goal.targetLipides}" maxFractionDigits="0"/>g
                    </span>
                </div>
            </div>
        </div>

        <!-- Horizontal Goal Progress Bars -->
        <div class="fsb-card p-6 mb-6 print-card">
            <h2 class="text-sm font-semibold text-[#18181B] mb-4">Progress toward goals</h2>
            <div class="grid grid-cols-1 md:grid-cols-2 gap-x-8 gap-y-4">
                <div>
                    <div class="flex justify-between text-xs mb-1.5">
                        <span class="font-medium text-[#18181B]">Energy</span>
                        <span class="text-[#52525B] tabular-nums">
                            <fmt:formatNumber value="${totalCalories}" maxFractionDigits="0"/> / <fmt:formatNumber value="${objectif}" maxFractionDigits="0"/> kcal
                            (<fmt:formatNumber value="${pctCal}" maxFractionDigits="0"/>%)
                        </span>
                    </div>
                    <div class="macro-bar">
                        <div class="macro-bar-fill bg-[#166534]" style="width: <fmt:formatNumber value='${pctCalBar}' maxFractionDigits='0'/>%"></div>
                    </div>
                </div>

                <div>
                    <div class="flex justify-between text-xs mb-1.5">
                        <span class="font-medium text-[#18181B]">Protein</span>
                        <span class="text-[#52525B] tabular-nums">
                            <fmt:formatNumber value="${totalProteines}" maxFractionDigits="1"/> / <fmt:formatNumber value="${goal.targetProteines}" maxFractionDigits="0"/> g
                            (<fmt:formatNumber value="${pctProt}" maxFractionDigits="0"/>%)
                        </span>
                    </div>
                    <div class="macro-bar">
                        <div class="macro-bar-fill macro-fill-protein" style="width: <fmt:formatNumber value='${pctProtBar}' maxFractionDigits='0'/>%"></div>
                    </div>
                </div>

                <div>
                    <div class="flex justify-between text-xs mb-1.5">
                        <span class="font-medium text-[#18181B]">Carbohydrates</span>
                        <span class="text-[#52525B] tabular-nums">
                            <fmt:formatNumber value="${totalGlucides}" maxFractionDigits="1"/> / <fmt:formatNumber value="${goal.targetGlucides}" maxFractionDigits="0"/> g
                            (<fmt:formatNumber value="${pctGluc}" maxFractionDigits="0"/>%)
                        </span>
                    </div>
                    <div class="macro-bar">
                        <div class="macro-bar-fill macro-fill-carbs" style="width: <fmt:formatNumber value='${pctGlucBar}' maxFractionDigits='0'/>%"></div>
                    </div>
                </div>

                <div>
                    <div class="flex justify-between text-xs mb-1.5">
                        <span class="font-medium text-[#18181B]">Fat</span>
                        <span class="text-[#52525B] tabular-nums">
                            <fmt:formatNumber value="${totalLipides}" maxFractionDigits="1"/> / <fmt:formatNumber value="${goal.targetLipides}" maxFractionDigits="0"/> g
                            (<fmt:formatNumber value="${pctLip}" maxFractionDigits="0"/>%)
                        </span>
                    </div>
                    <div class="macro-bar">
                        <div class="macro-bar-fill macro-fill-fat" style="width: <fmt:formatNumber value='${pctLipBar}' maxFractionDigits='0'/>%"></div>
                    </div>
                </div>
            </div>
        </div>

        <!-- Charts -->
        <div class="grid grid-cols-1 lg:grid-cols-12 gap-6 mb-6">
            <div class="lg:col-span-5 fsb-card p-6 print-card">
                <h2 class="text-sm font-semibold text-[#18181B] mb-4">Macronutrient breakdown (g)</h2>
                <div class="h-60 flex items-center justify-center">
                    <canvas id="macroDoughnutChart"></canvas>
                </div>
            </div>

            <div class="lg:col-span-7 fsb-card p-6 print-card">
                <h2 class="text-sm font-semibold text-[#18181B] mb-4">Actual intake vs Personal targets</h2>
                <div class="h-60">
                    <canvas id="goalBarChart"></canvas>
                </div>
            </div>
        </div>

        <!-- Simulate Custom Objective -->
        <div class="fsb-card p-6 no-print">
            <h2 class="text-sm font-semibold text-[#18181B] mb-1">Simulate another calorie target</h2>
            <p class="text-xs text-[#52525B] mb-4">
                Test a temporary calorie target or update your permanent goals in your
                <a href="<c:url value='/profile'/>" class="text-[#166534] font-medium hover:underline">Profile</a>.
            </p>
            <form method="post" action="<c:url value='/bilan'/>" class="flex flex-wrap items-center gap-2.5">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <input type="number" step="50" min="100" name="objectif"
                       value="<fmt:formatNumber value='${objectif}' maxFractionDigits='0' groupingUsed='false'/>"
                       class="fsb-input tabular-nums w-44 px-3.5 py-1.5 text-sm font-medium">
                <button type="submit" class="fsb-btn-primary px-4 py-1.5 text-sm">
                    Recalculate
                </button>
            </form>
        </div>

        <script>
            (function () {
                const g = Number("${totalGlucides}");
                const p = Number("${totalProteines}");
                const l = Number("${totalLipides}");
                const targetG = Number("${goal.targetGlucides}");
                const targetP = Number("${goal.targetProteines}");
                const targetL = Number("${goal.targetLipides}");

                const fontFamily = "'Plus Jakarta Sans', system-ui, sans-serif";

                const ctx1 = document.getElementById('macroDoughnutChart');
                if (ctx1) {
                    new Chart(ctx1, {
                        type: 'doughnut',
                        data: {
                            labels: ['Protein (g)', 'Carbs (g)', 'Fat (g)'],
                            datasets: [{
                                data: [p, g, l],
                                backgroundColor: ['#2563EB', '#D97706', '#BE123C'],
                                borderWidth: 0
                            }]
                        },
                        options: {
                            responsive: true,
                            maintainAspectRatio: false,
                            cutout: '68%',
                            plugins: {
                                legend: {
                                    position: 'bottom',
                                    labels: {
                                        boxWidth: 10,
                                        padding: 16,
                                        color: '#52525B',
                                        font: { family: fontFamily, size: 12 }
                                    }
                                }
                            }
                        }
                    });
                }

                const ctx2 = document.getElementById('goalBarChart');
                if (ctx2) {
                    new Chart(ctx2, {
                        type: 'bar',
                        data: {
                            labels: ['Protein (g)', 'Carbs (g)', 'Fat (g)'],
                            datasets: [
                                {
                                    label: 'Consumed',
                                    data: [p, g, l],
                                    backgroundColor: '#166534',
                                    borderRadius: 4
                                },
                                {
                                    label: 'Target',
                                    data: [targetP, targetG, targetL],
                                    backgroundColor: '#E4E4E7',
                                    borderRadius: 4
                                }
                            ]
                        },
                        options: {
                            responsive: true,
                            maintainAspectRatio: false,
                            plugins: {
                                legend: {
                                    position: 'bottom',
                                    labels: {
                                        boxWidth: 10,
                                        padding: 16,
                                        color: '#52525B',
                                        font: { family: fontFamily, size: 12 }
                                    }
                                }
                            },
                            scales: {
                                x: {
                                    grid: { display: false },
                                    ticks: { color: '#52525B', font: { family: fontFamily, size: 12 } }
                                },
                                y: {
                                    beginAtZero: true,
                                    grid: { color: '#F4F4F5' },
                                    ticks: { color: '#52525B', font: { family: fontFamily, size: 11 } }
                                }
                            }
                        }
                    });
                }
            })();
        </script>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/fragments/footer.jspf" %>
