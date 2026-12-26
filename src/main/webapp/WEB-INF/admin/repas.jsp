<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="nut" uri="http://www.fsb.tn/taglibs/nutri" %>
<%@ include file="/WEB-INF/fragments/header.jspf" %>
<%@ include file="/WEB-INF/fragments/nav.jspf" %>

<div class="flex flex-wrap items-center justify-between gap-4 mb-6">
    <div>
        <span class="block text-[11px] font-medium uppercase tracking-wider text-[#A1A1AA] mb-0.5">Administration</span>
        <h1 class="text-xl font-semibold tracking-tight text-[#18181B]">Meal Management</h1>
    </div>
    <a href="<c:url value='/admin/dashboard'/>" class="fsb-btn-secondary px-3 py-1.5 text-xs">
        &larr; Dashboard
    </a>
</div>

<div class="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
    <!-- Create / Edit Form -->
    <div class="lg:col-span-4">
        <div class="fsb-card p-5 sticky top-20">
            <h2 class="text-sm font-semibold text-[#18181B] mb-4">
                <c:choose>
                    <c:when test="${not empty editMeal}">Edit meal</c:when>
                    <c:otherwise>New meal</c:otherwise>
                </c:choose>
            </h2>

            <form method="post" action="<c:url value='/admin/repas'/>" class="space-y-3.5">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <input type="hidden" name="action" value="save">
                <c:if test="${not empty editMeal}">
                    <input type="hidden" name="id" value="${editMeal.id}">
                </c:if>

                <div>
                    <label for="nomInput" class="block text-xs font-medium text-[#52525B] mb-1">Meal name</label>
                    <input id="nomInput" type="text" name="nom" required maxlength="120"
                           value="<c:out value='${editMeal.nom}'/>"
                           class="fsb-input w-full px-3 py-1.5 text-sm">
                </div>

                <div>
                    <label for="catSelect" class="block text-xs font-medium text-[#52525B] mb-1">Category</label>
                    <select id="catSelect" name="categoryId" required class="fsb-input w-full px-3 py-1.5 text-sm">
                        <c:forEach var="cat" items="${categories}">
                            <option value="${cat.id}" ${editMeal.categoryId == cat.id ? 'selected' : ''}>
                                <c:out value="${cat.name}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="grid grid-cols-3 gap-2">
                    <div>
                        <label for="pInput" class="block text-[11px] font-medium text-[#52525B] mb-1">Protein (g)</label>
                        <input id="pInput" type="number" step="0.1" min="0" name="proteines" required
                               value="${not empty editMeal ? editMeal.proteines : '0'}"
                               class="fsb-input tabular-nums w-full px-2.5 py-1.5 text-sm">
                    </div>
                    <div>
                        <label for="gInput" class="block text-[11px] font-medium text-[#52525B] mb-1">Carbs (g)</label>
                        <input id="gInput" type="number" step="0.1" min="0" name="glucides" required
                               value="${not empty editMeal ? editMeal.glucides : '0'}"
                               class="fsb-input tabular-nums w-full px-2.5 py-1.5 text-sm">
                    </div>
                    <div>
                        <label for="lInput" class="block text-[11px] font-medium text-[#52525B] mb-1">Fat (g)</label>
                        <input id="lInput" type="number" step="0.1" min="0" name="lipides" required
                               value="${not empty editMeal ? editMeal.lipides : '0'}"
                               class="fsb-input tabular-nums w-full px-2.5 py-1.5 text-sm">
                    </div>
                </div>

                <div>
                    <label for="imgInput" class="block text-xs font-medium text-[#52525B] mb-1">Image URL (optional)</label>
                    <input id="imgInput" type="url" name="imageUrl" maxlength="500"
                           value="<c:out value='${editMeal.imageUrl}'/>"
                           placeholder="https://..."
                           class="fsb-input w-full px-3 py-1.5 text-sm">
                </div>

                <div>
                    <label for="descInput" class="block text-xs font-medium text-[#52525B] mb-1">Description</label>
                    <textarea id="descInput" name="description" rows="2" maxlength="500"
                              class="fsb-input w-full px-3 py-1.5 text-sm"><c:out value="${editMeal.description}"/></textarea>
                </div>

                <label class="flex items-center gap-2 text-xs text-[#52525B]">
                    <input type="checkbox" name="active" ${empty editMeal or editMeal.active ? 'checked' : ''}
                           class="rounded border-[#D4D4D8] text-[#166534] focus:ring-[#166534]">
                    Visible in public catalog
                </label>

                <div class="flex gap-2 pt-1">
                    <button type="submit" class="fsb-btn-primary flex-1 py-2 text-xs">
                        <c:choose>
                            <c:when test="${not empty editMeal}">Update</c:when>
                            <c:otherwise>Add meal</c:otherwise>
                        </c:choose>
                    </button>
                    <c:if test="${not empty editMeal}">
                        <a href="<c:url value='/admin/repas'/>" class="fsb-btn-secondary px-3 py-2 text-xs">
                            Cancel
                        </a>
                    </c:if>
                </div>
            </form>
        </div>
    </div>

    <!-- Meals Data Table -->
    <div class="lg:col-span-8">
        <div class="fsb-card overflow-hidden">
            <div class="overflow-x-auto">
                <table class="min-w-full divide-y divide-[#E4E4E7] text-sm">
                    <thead class="bg-[#FAFAF9]">
                    <tr>
                        <th class="px-4 py-2.5 text-left text-[11px] font-medium text-[#52525B] uppercase tracking-wider">Meal</th>
                        <th class="px-4 py-2.5 text-right text-[11px] font-medium text-[#52525B] uppercase tracking-wider">Macros (P/C/F)</th>
                        <th class="px-4 py-2.5 text-right text-[11px] font-medium text-[#52525B] uppercase tracking-wider">Energy</th>
                        <th class="px-4 py-2.5 text-left text-[11px] font-medium text-[#52525B] uppercase tracking-wider">Status</th>
                        <th class="px-4 py-2.5 text-right text-[11px] font-medium text-[#52525B] uppercase tracking-wider">Actions</th>
                    </tr>
                    </thead>
                    <tbody class="divide-y divide-[#E4E4E7]">
                    <c:forEach var="r" items="${repasList}">
                        <tr class="hover:bg-[#FAFAF9] transition-colors">
                            <td class="px-4 py-2.5">
                                <div class="font-medium text-[#18181B]"><c:out value="${r.nom}"/></div>
                                <div class="text-[11px] text-[#A1A1AA]"><c:out value="${r.categorie}"/></div>
                            </td>
                            <td class="px-4 py-2.5 text-right text-xs text-[#52525B] tabular-nums whitespace-nowrap">
                                <fmt:formatNumber value="${r.proteines}" maxFractionDigits="1"/> /
                                <fmt:formatNumber value="${r.glucides}" maxFractionDigits="1"/> /
                                <fmt:formatNumber value="${r.lipides}" maxFractionDigits="1"/> g
                            </td>
                            <td class="px-4 py-2.5 text-right text-xs font-semibold text-[#18181B] tabular-nums whitespace-nowrap">
                                <nut:energie glucides="${r.glucides}" proteines="${r.proteines}" lipides="${r.lipides}"/> kcal
                            </td>
                            <td class="px-4 py-2.5 text-xs">
                                <c:choose>
                                    <c:when test="${r.active}">
                                        <span class="inline-flex items-center gap-1.5 text-[#166534]">
                                            <span class="w-1.5 h-1.5 rounded-full bg-[#166534]"></span>
                                            Active
                                        </span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="inline-flex items-center gap-1.5 text-[#A1A1AA]">
                                            <span class="w-1.5 h-1.5 rounded-full bg-[#A1A1AA]"></span>
                                            Hidden
                                        </span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td class="px-4 py-2.5 text-right text-xs whitespace-nowrap">
                                <div class="inline-flex items-center gap-3">
                                    <a href="<c:url value='/admin/repas?edit=${r.id}'/>"
                                       class="font-medium text-[#18181B] hover:text-[#166534] transition-colors">
                                        Edit
                                    </a>
                                    <form method="post" action="<c:url value='/admin/repas'/>" class="inline">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="action" value="toggle">
                                        <input type="hidden" name="id" value="${r.id}">
                                        <button type="submit" class="font-medium text-[#52525B] hover:text-[#18181B] transition-colors">
                                            ${r.active ? 'Hide' : 'Activate'}
                                        </button>
                                    </form>
                                    <form method="post" action="<c:url value='/admin/repas'/>" class="inline"
                                          onsubmit="return confirm('Permanently delete this meal?');">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="action" value="delete">
                                        <input type="hidden" name="id" value="${r.id}">
                                        <button type="submit" class="font-medium text-[#BE123C] hover:underline">
                                            Delete
                                        </button>
                                    </form>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/fragments/footer.jspf" %>
