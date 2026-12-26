<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="nut" uri="http://www.fsb.tn/taglibs/nutri" %>
<%@ include file="/WEB-INF/fragments/header.jspf" %>
<%@ include file="/WEB-INF/fragments/nav.jspf" %>

<div class="flex flex-wrap items-center justify-between gap-4 mb-6">
    <div>
        <h1 class="text-xl font-semibold tracking-tight text-[#18181B]">My Daily Menu</h1>
        <p class="text-xs text-[#52525B] mt-0.5">Manage your servings and track your daily intake.</p>
    </div>
    <div class="flex flex-wrap items-center gap-2">
        <a href="<c:url value='/catalogue'/>" class="fsb-btn-secondary px-3 py-1.5 text-xs">
            + Add a meal
        </a>
        <c:if test="${not empty sessionScope.menu and not sessionScope.menu.vide}">
            <a href="<c:url value='/menu?export=csv'/>" class="fsb-btn-secondary px-3 py-1.5 text-xs">
                Export CSV
            </a>
        </c:if>
    </div>
</div>

<c:choose>
    <c:when test="${empty sessionScope.menu or sessionScope.menu.vide}">
        <div class="fsb-card p-12 text-center">
            <h2 class="text-base font-semibold text-[#18181B] mb-1">Your menu is empty</h2>
            <p class="text-sm text-[#52525B] mb-5">Browse the catalog to build your daily meal plan.</p>
            <a href="<c:url value='/catalogue'/>" class="fsb-btn-primary inline-block px-4 py-2 text-sm">
                Explore meals
            </a>
        </div>
    </c:when>
    <c:otherwise>
        <div class="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
            <!-- Selected Meals List -->
            <div class="lg:col-span-8">
                <div class="fsb-card overflow-hidden">
                    <div class="divide-y divide-[#E4E4E7]">
                        <c:forEach var="ligne" items="${sessionScope.menu.lignes}">
                            <div class="p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-4 hover:bg-[#FAFAF9] transition-colors">
                                <div class="min-w-0">
                                    <div class="flex items-baseline gap-2.5">
                                        <a href="<c:url value='/detail?id=${ligne.repas.id}'/>"
                                           class="text-sm font-semibold text-[#18181B] hover:text-[#166534] transition-colors truncate">
                                            <c:out value="${ligne.repas.nom}"/>
                                        </a>
                                        <span class="text-[11px] font-medium uppercase tracking-wider text-[#A1A1AA] shrink-0">
                                            <c:out value="${ligne.repas.categorie}"/>
                                        </span>
                                    </div>
                                    <p class="text-xs text-[#52525B] tabular-nums mt-1">
                                        P <span class="font-medium text-[#18181B]"><fmt:formatNumber value="${ligne.totalProteines}" maxFractionDigits="1"/>g</span>
                                        <span class="text-[#A1A1AA] mx-1">&middot;</span>
                                        C <span class="font-medium text-[#18181B]"><fmt:formatNumber value="${ligne.totalGlucides}" maxFractionDigits="1"/>g</span>
                                        <span class="text-[#A1A1AA] mx-1">&middot;</span>
                                        F <span class="font-medium text-[#18181B]"><fmt:formatNumber value="${ligne.totalLipides}" maxFractionDigits="1"/>g</span>
                                        <span class="text-[#A1A1AA] mx-1.5">&mdash;</span>
                                        <span class="font-semibold text-[#18181B]">
                                            <nut:energie glucides="${ligne.totalGlucides}" proteines="${ligne.totalProteines}" lipides="${ligne.totalLipides}"/> kcal
                                        </span>
                                    </p>
                                </div>

                                <div class="flex items-center gap-3 shrink-0">
                                    <!-- Compact - / + Stepper -->
                                    <div class="inline-flex items-center border border-[#E4E4E7] rounded-[6px] bg-white">
                                        <form method="post" action="<c:url value='/menu'/>">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="action" value="modifier">
                                            <input type="hidden" name="id" value="${ligne.repas.id}">
                                            <input type="hidden" name="portions" value="${ligne.portions - 1}">
                                            <button type="submit" title="Decrease"
                                                    class="w-7 h-7 flex items-center justify-center text-sm text-[#52525B] hover:text-[#18181B] hover:bg-[#FAFAF9] transition-colors rounded-l-[6px]">
                                                &minus;
                                            </button>
                                        </form>

                                        <span class="w-8 text-center text-xs font-semibold text-[#18181B] tabular-nums border-x border-[#E4E4E7] py-1">
                                            ${ligne.portions}
                                        </span>

                                        <form method="post" action="<c:url value='/menu'/>">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="action" value="modifier">
                                            <input type="hidden" name="id" value="${ligne.repas.id}">
                                            <input type="hidden" name="portions" value="${ligne.portions + 1}">
                                            <button type="submit" title="Increase"
                                                    class="w-7 h-7 flex items-center justify-center text-sm text-[#52525B] hover:text-[#18181B] hover:bg-[#FAFAF9] transition-colors rounded-r-[6px]">
                                                +
                                            </button>
                                        </form>
                                    </div>

                                    <!-- Remove -->
                                    <form method="post" action="<c:url value='/menu'/>">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="action" value="retirer">
                                        <input type="hidden" name="id" value="${ligne.repas.id}">
                                        <button type="submit" title="Remove from menu"
                                                class="text-xs font-medium text-[#52525B] hover:text-[#BE123C] px-1.5 py-1 transition-colors">
                                            Remove
                                        </button>
                                    </form>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </div>

                <div class="flex justify-end mt-3">
                    <form method="post" action="<c:url value='/menu'/>">
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                        <input type="hidden" name="action" value="vider">
                        <button type="submit"
                                class="text-xs font-medium text-[#52525B] hover:text-[#BE123C] transition-colors">
                            Clear menu
                        </button>
                    </form>
                </div>
            </div>

            <!-- Sticky Summary Rail -->
            <div class="lg:col-span-4">
                <div class="fsb-card p-5 sticky top-20">
                    <h2 class="text-sm font-semibold text-[#18181B] mb-4">Nutrition summary</h2>

                    <div class="pb-4 mb-4 border-b border-[#E4E4E7]">
                        <span class="block text-[11px] font-medium uppercase tracking-wider text-[#A1A1AA]">Total energy</span>
                        <div class="text-2xl font-semibold text-[#18181B] tabular-nums mt-0.5">
                            <nut:energie glucides="${sessionScope.menu.totalGlucides}"
                                         proteines="${sessionScope.menu.totalProteines}"
                                         lipides="${sessionScope.menu.totalLipides}"/> kcal
                        </div>
                        <c:if test="${not empty goal}">
                            <span class="block text-xs text-[#52525B] tabular-nums mt-1">
                                Goal: <fmt:formatNumber value="${goal.targetCalories}" maxFractionDigits="0"/> kcal
                            </span>
                        </c:if>
                    </div>

                    <div class="space-y-2.5 text-xs mb-5">
                        <div class="flex justify-between items-center py-1">
                            <span class="text-[#52525B]">Protein</span>
                            <span class="font-semibold text-[#18181B] tabular-nums"><fmt:formatNumber value="${sessionScope.menu.totalProteines}" maxFractionDigits="1"/> g</span>
                        </div>
                        <div class="flex justify-between items-center py-1">
                            <span class="text-[#52525B]">Carbohydrates</span>
                            <span class="font-semibold text-[#18181B] tabular-nums"><fmt:formatNumber value="${sessionScope.menu.totalGlucides}" maxFractionDigits="1"/> g</span>
                        </div>
                        <div class="flex justify-between items-center py-1">
                            <span class="text-[#52525B]">Fat</span>
                            <span class="font-semibold text-[#18181B] tabular-nums"><fmt:formatNumber value="${sessionScope.menu.totalLipides}" maxFractionDigits="1"/> g</span>
                        </div>
                        <div class="flex justify-between items-center pt-2.5 border-t border-[#E4E4E7]">
                            <span class="text-[#52525B]">Total servings</span>
                            <span class="font-semibold text-[#18181B] tabular-nums">${sessionScope.menu.totalPortions}</span>
                        </div>
                    </div>

                    <a href="<c:url value='/bilan'/>" class="fsb-btn-primary block w-full text-center py-2 text-sm">
                        View detailed summary
                    </a>
                </div>
            </div>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/fragments/footer.jspf" %>
