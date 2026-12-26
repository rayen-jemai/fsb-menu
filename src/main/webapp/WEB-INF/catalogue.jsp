<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="nut" uri="http://www.fsb.tn/taglibs/nutri" %>
<%@ include file="/WEB-INF/fragments/header.jspf" %>
<%@ include file="/WEB-INF/fragments/nav.jspf" %>

<!-- Compact Page Header & Filters -->
<div class="flex flex-col sm:flex-row sm:items-baseline justify-between gap-2 mb-4">
    <h1 class="text-xl font-semibold tracking-tight text-[#18181B]">Meal Catalog</h1>
    <span class="text-xs text-[#52525B] tabular-nums">
        <c:out value="${fn:length(repas)}"/> result<c:if test="${fn:length(repas) != 1}">s</c:if>
    </span>
</div>

<section class="fsb-card p-3.5 mb-6">
    <form method="get" action="<c:url value='/catalogue'/>" class="grid grid-cols-1 md:grid-cols-12 gap-2.5 items-end">
        <div class="md:col-span-4">
            <label for="searchInput" class="block text-[11px] font-medium text-[#52525B] mb-1">Search</label>
            <input id="searchInput" type="text" name="q" value="<c:out value='${searchQuery}'/>"
                   placeholder="Chicken, salad, couscous..."
                   class="fsb-input w-full px-3 py-1.5 text-sm">
        </div>

        <div class="grid grid-cols-2 gap-2.5 md:col-span-3">
            <div>
                <label for="minCal" class="block text-[11px] font-medium text-[#52525B] mb-1">Min kcal</label>
                <input id="minCal" type="number" step="10" min="0" name="minCal" value="<c:out value='${minCal}'/>"
                       placeholder="0"
                       class="fsb-input tabular-nums w-full px-2.5 py-1.5 text-sm">
            </div>
            <div>
                <label for="maxCal" class="block text-[11px] font-medium text-[#52525B] mb-1">Max kcal</label>
                <input id="maxCal" type="number" step="10" min="0" name="maxCal" value="<c:out value='${maxCal}'/>"
                       placeholder="1000"
                       class="fsb-input tabular-nums w-full px-2.5 py-1.5 text-sm">
            </div>
        </div>

        <div class="md:col-span-3">
            <label for="sortSelect" class="block text-[11px] font-medium text-[#52525B] mb-1">Sort by</label>
            <select id="sortSelect" name="sort" class="fsb-input w-full px-2.5 py-1.5 text-sm">
                <option value="name_asc" ${selectedSort == 'name_asc' ? 'selected' : ''}>Name (A&ndash;Z)</option>
                <option value="name_desc" ${selectedSort == 'name_desc' ? 'selected' : ''}>Name (Z&ndash;A)</option>
                <option value="cal_asc" ${selectedSort == 'cal_asc' ? 'selected' : ''}>Calories (low to high)</option>
                <option value="cal_desc" ${selectedSort == 'cal_desc' ? 'selected' : ''}>Calories (high to low)</option>
                <option value="prot_desc" ${selectedSort == 'prot_desc' ? 'selected' : ''}>Protein (highest)</option>
            </select>
        </div>

        <input type="hidden" name="categorie" value="<c:out value='${selectedCategorie}'/>">

        <div class="md:col-span-2 flex gap-2">
            <button type="submit" class="fsb-btn-primary flex-1 px-3 py-1.5 text-sm text-center">
                Filter
            </button>
            <a href="<c:url value='/catalogue'/>" title="Reset filters"
               class="fsb-btn-secondary px-2.5 py-1.5 text-sm inline-flex items-center justify-center">
                Reset
            </a>
        </div>
    </form>

    <!-- Category Tabs -->
    <div class="flex flex-wrap items-center gap-1.5 mt-3 pt-3 border-t border-[#E4E4E7]">
        <a href="<c:url value='/catalogue'/>"
           class="px-2.5 py-1 rounded-[6px] text-xs font-medium transition-colors ${empty selectedCategorie ? 'bg-[#166534] text-white' : 'text-[#52525B] hover:bg-[#F4F4F5] hover:text-[#18181B]'}">
            All
        </a>
        <c:forEach var="cat" items="${categories}">
            <c:url var="catUrl" value="/catalogue">
                <c:param name="categorie" value="${cat.name}"/>
                <c:if test="${not empty searchQuery}"><c:param name="q" value="${searchQuery}"/></c:if>
                <c:if test="${not empty selectedSort}"><c:param name="sort" value="${selectedSort}"/></c:if>
            </c:url>
            <a href="${catUrl}"
               class="px-2.5 py-1 rounded-[6px] text-xs font-medium transition-colors ${selectedCategorie == cat.name ? 'bg-[#166534] text-white' : 'text-[#52525B] hover:bg-[#F4F4F5] hover:text-[#18181B]'}">
                <c:out value="${cat.name}"/>
            </a>
        </c:forEach>
    </div>
</section>

<!-- Meals Grid -->
<c:choose>
    <c:when test="${empty repas}">
        <div class="fsb-card p-12 text-center">
            <h2 class="text-base font-semibold text-[#18181B] mb-1">No meals found</h2>
            <p class="text-sm text-[#52525B] mb-4">Try broadening your search criteria or resetting the filters.</p>
            <a href="<c:url value='/catalogue'/>" class="fsb-btn-primary inline-block px-4 py-2 text-sm">
                View full catalog
            </a>
        </div>
    </c:when>
    <c:otherwise>
        <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5">
            <c:forEach var="r" items="${repas}">
                <article class="meal-card overflow-hidden flex flex-col">
                    <div class="h-44 bg-[#F4F4F5] border-b border-[#E4E4E7] relative overflow-hidden">
                        <c:choose>
                            <c:when test="${not empty r.imageUrl}">
                                <img src="<c:out value='${r.imageUrl}'/>" alt="<c:out value='${r.nom}'/>"
                                     class="w-full h-full object-cover"
                                     onerror="this.style.display='none';this.nextElementSibling.style.display='flex';">
                                <div class="w-full h-full hidden items-center justify-center bg-[#F4F4F5] text-[#A1A1AA]">
                                    <svg class="w-7 h-7" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" aria-hidden="true">
                                        <circle cx="12" cy="12" r="8"/>
                                        <circle cx="12" cy="12" r="4"/>
                                    </svg>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="w-full h-full flex items-center justify-center bg-[#F4F4F5] text-[#A1A1AA]">
                                    <svg class="w-7 h-7" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" aria-hidden="true">
                                        <circle cx="12" cy="12" r="8"/>
                                        <circle cx="12" cy="12" r="4"/>
                                    </svg>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <div class="p-4 flex-1 flex flex-col">
                        <span class="text-[11px] font-medium uppercase tracking-wider text-[#A1A1AA] mb-1">
                            <c:out value="${r.categorie}"/>
                        </span>

                        <div class="flex items-baseline justify-between gap-3">
                            <h2 class="text-[15px] font-semibold text-[#18181B] leading-snug">
                                <c:out value="${r.nom}"/>
                            </h2>
                            <span class="text-sm font-semibold text-[#18181B] tabular-nums whitespace-nowrap">
                                <nut:energie glucides="${r.glucides}" proteines="${r.proteines}" lipides="${r.lipides}"/> kcal
                            </span>
                        </div>

                        <c:if test="${not empty r.description}">
                            <p class="text-xs text-[#52525B] mt-1.5 line-clamp-2">
                                <c:out value="${r.description}"/>
                            </p>
                        </c:if>

                        <div class="mt-auto pt-3">
                            <div class="text-xs text-[#52525B] tabular-nums py-2.5 border-t border-[#E4E4E7]">
                                P <span class="font-medium text-[#18181B]"><fmt:formatNumber value="${r.proteines}" maxFractionDigits="1"/>g</span>
                                <span class="text-[#A1A1AA] mx-1">&middot;</span>
                                C <span class="font-medium text-[#18181B]"><fmt:formatNumber value="${r.glucides}" maxFractionDigits="1"/>g</span>
                                <span class="text-[#A1A1AA] mx-1">&middot;</span>
                                F <span class="font-medium text-[#18181B]"><fmt:formatNumber value="${r.lipides}" maxFractionDigits="1"/>g</span>
                            </div>

                            <div class="flex items-center gap-2 pt-1">
                                <c:url var="detailUrl" value="/detail">
                                    <c:param name="id" value="${r.id}"/>
                                </c:url>
                                <a href="${detailUrl}"
                                   class="fsb-btn-secondary flex-1 text-center px-3 py-1.5 text-xs">
                                    Details
                                </a>
                                <c:if test="${not empty sessionScope.utilisateurObj}">
                                    <form method="post" action="<c:url value='/menu'/>" class="flex-1">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="action" value="ajouter">
                                        <input type="hidden" name="id" value="${r.id}">
                                        <input type="hidden" name="portions" value="1">
                                        <button type="submit" class="fsb-btn-primary w-full px-3 py-1.5 text-xs">
                                            Add
                                        </button>
                                    </form>
                                </c:if>
                            </div>
                        </div>
                    </div>
                </article>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/fragments/footer.jspf" %>
