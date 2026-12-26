<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="nut" uri="http://www.fsb.tn/taglibs/nutri" %>
<%@ include file="/WEB-INF/fragments/header.jspf" %>
<%@ include file="/WEB-INF/fragments/nav.jspf" %>

<div class="mb-5">
    <a href="<c:url value='/catalogue'/>"
       class="inline-flex items-center gap-1.5 text-sm text-[#52525B] hover:text-[#18181B] transition-colors">
        &larr; Back to catalog
    </a>
</div>

<c:choose>
    <c:when test="${not empty erreur or empty repas}">
        <div class="fsb-card border-[#FECDD3] p-8 text-center max-w-lg mx-auto">
            <h1 class="text-lg font-semibold text-[#18181B] mb-2">Meal not found</h1>
            <p class="text-sm text-[#52525B] mb-5"><c:out value="${erreur}"/></p>
            <a href="<c:url value='/catalogue'/>" class="fsb-btn-primary inline-block px-4 py-2 text-sm">
                Browse catalog
            </a>
        </div>
    </c:when>
    <c:otherwise>
        <nut:energie glucides="${repas.glucides}" proteines="${repas.proteines}" lipides="${repas.lipides}" var="totalCal" scope="page"/>
        <c:set var="totalMacro" value="${repas.glucides + repas.proteines + repas.lipides}"/>
        <c:set var="pctG" value="${totalMacro > 0 ? (repas.glucides / totalMacro) * 100 : 0}"/>
        <c:set var="pctP" value="${totalMacro > 0 ? (repas.proteines / totalMacro) * 100 : 0}"/>
        <c:set var="pctL" value="${totalMacro > 0 ? (repas.lipides / totalMacro) * 100 : 0}"/>

        <div class="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
            <!-- Meal Detail Card -->
            <div class="lg:col-span-7 fsb-card overflow-hidden">
                <div class="h-60 bg-[#F4F4F5] border-b border-[#E4E4E7] overflow-hidden">
                    <c:choose>
                        <c:when test="${not empty repas.imageUrl}">
                            <img src="<c:out value='${repas.imageUrl}'/>" alt="<c:out value='${repas.nom}'/>"
                                 class="w-full h-full object-cover"
                                 onerror="this.style.display='none';this.nextElementSibling.style.display='flex';">
                            <div class="w-full h-full hidden items-center justify-center bg-[#F4F4F5] text-[#A1A1AA]">
                                <svg class="w-10 h-10" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" aria-hidden="true">
                                    <circle cx="12" cy="12" r="8"/>
                                    <circle cx="12" cy="12" r="4"/>
                                </svg>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="w-full h-full flex items-center justify-center bg-[#F4F4F5] text-[#A1A1AA]">
                                <svg class="w-10 h-10" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" aria-hidden="true">
                                    <circle cx="12" cy="12" r="8"/>
                                    <circle cx="12" cy="12" r="4"/>
                                </svg>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

                <div class="p-6">
                    <span class="block text-[11px] font-medium uppercase tracking-wider text-[#A1A1AA] mb-1">
                        <c:out value="${repas.categorie}"/>
                    </span>

                    <div class="flex flex-wrap items-baseline justify-between gap-4 mb-4 pb-4 border-b border-[#E4E4E7]">
                        <div>
                            <h1 class="text-xl sm:text-2xl font-semibold tracking-tight text-[#18181B]">
                                <c:out value="${repas.nom}"/>
                            </h1>
                            <p class="text-xs text-[#52525B] mt-1">Nutritional values per 1 serving</p>
                        </div>
                        <div class="text-right tabular-nums">
                            <span class="block text-[11px] font-medium uppercase tracking-wider text-[#A1A1AA]">Energy</span>
                            <span class="text-2xl font-semibold text-[#18181B]">
                                <fmt:formatNumber value="${totalCal}" maxFractionDigits="1"/> kcal
                            </span>
                        </div>
                    </div>

                    <c:if test="${not empty repas.description}">
                        <p class="text-sm text-[#52525B] leading-relaxed mb-6">
                            <c:out value="${repas.description}"/>
                        </p>
                    </c:if>

                    <!-- Macro Breakdown -->
                    <div class="space-y-4">
                        <div>
                            <div class="flex justify-between text-xs font-medium mb-1.5">
                                <span class="text-[#18181B]">Protein</span>
                                <span class="text-[#52525B] tabular-nums">
                                    <fmt:formatNumber value="${repas.proteines}" maxFractionDigits="1"/> g
                                    (<fmt:formatNumber value="${pctP}" maxFractionDigits="0"/>%)
                                </span>
                            </div>
                            <div class="macro-bar">
                                <div class="macro-bar-fill macro-fill-protein" style="width: <fmt:formatNumber value='${pctP}' maxFractionDigits='0'/>%"></div>
                            </div>
                        </div>

                        <div>
                            <div class="flex justify-between text-xs font-medium mb-1.5">
                                <span class="text-[#18181B]">Carbohydrates</span>
                                <span class="text-[#52525B] tabular-nums">
                                    <fmt:formatNumber value="${repas.glucides}" maxFractionDigits="1"/> g
                                    (<fmt:formatNumber value="${pctG}" maxFractionDigits="0"/>%)
                                </span>
                            </div>
                            <div class="macro-bar">
                                <div class="macro-bar-fill macro-fill-carbs" style="width: <fmt:formatNumber value='${pctG}' maxFractionDigits='0'/>%"></div>
                            </div>
                        </div>

                        <div>
                            <div class="flex justify-between text-xs font-medium mb-1.5">
                                <span class="text-[#18181B]">Fat</span>
                                <span class="text-[#52525B] tabular-nums">
                                    <fmt:formatNumber value="${repas.lipides}" maxFractionDigits="1"/> g
                                    (<fmt:formatNumber value="${pctL}" maxFractionDigits="0"/>%)
                                </span>
                            </div>
                            <div class="macro-bar">
                                <div class="macro-bar-fill macro-fill-fat" style="width: <fmt:formatNumber value='${pctL}' maxFractionDigits='0'/>%"></div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Add to Menu Panel -->
            <div class="lg:col-span-5 fsb-card p-6">
                <h2 class="text-base font-semibold text-[#18181B] mb-1">Add to your menu</h2>
                <p class="text-xs text-[#52525B] mb-5">
                    Select the number of servings to add to your daily nutrition log.
                </p>

                <c:choose>
                    <c:when test="${not empty sessionScope.utilisateurObj}">
                        <form method="post" action="<c:url value='/menu'/>" class="space-y-4">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="action" value="ajouter">
                            <input type="hidden" name="id" value="${repas.id}">

                            <div>
                                <label for="portionsInput" class="block text-xs font-medium text-[#52525B] mb-1.5">
                                    Servings (1 to 20)
                                </label>
                                <input id="portionsInput" type="number" name="portions" min="1" max="20" value="1" required
                                       class="fsb-input tabular-nums w-full px-3.5 py-2 text-sm font-medium">
                            </div>

                            <button type="submit" class="fsb-btn-primary w-full py-2.5 text-sm">
                                Add to menu
                            </button>
                        </form>
                    </c:when>
                    <c:otherwise>
                        <div class="rounded-[6px] bg-[#FAFAF9] border border-[#E4E4E7] p-4 text-center">
                            <p class="text-xs text-[#52525B] mb-3">Sign in to build your personal menu.</p>
                            <a href="<c:url value='/login'/>" class="fsb-btn-primary inline-block px-4 py-2 text-sm">
                                Sign in
                            </a>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/fragments/footer.jspf" %>
