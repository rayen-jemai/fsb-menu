<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="nut" uri="http://www.fsb.tn/taglibs/nutri" %>
<%@ include file="/WEB-INF/fragments/header.jspf" %>
<%@ include file="/WEB-INF/fragments/nav.jspf" %>

<div class="flex flex-wrap items-center justify-between gap-4 mb-6">
    <div>
        <span class="block text-[11px] font-medium uppercase tracking-wider text-[#A1A1AA] mb-0.5">Administration</span>
        <h1 class="text-xl font-semibold tracking-tight text-[#18181B]">Dashboard</h1>
    </div>
    <div class="flex flex-wrap gap-2">
        <a href="<c:url value='/admin/repas'/>" class="fsb-btn-primary px-3 py-1.5 text-xs">
            Manage meals
        </a>
        <a href="<c:url value='/admin/users'/>" class="fsb-btn-secondary px-3 py-1.5 text-xs">
            Manage users
        </a>
    </div>
</div>

<!-- Crisp KPI Strip -->
<div class="fsb-card mb-6">
    <div class="grid grid-cols-2 lg:grid-cols-4 divide-y lg:divide-y-0 lg:divide-x divide-[#E4E4E7]">
        <div class="p-5">
            <span class="block text-[11px] font-medium uppercase tracking-wider text-[#A1A1AA]">Users</span>
            <div class="text-2xl font-semibold text-[#18181B] tabular-nums mt-1">${stats.totalUsers}</div>
            <span class="block text-xs text-[#52525B] mt-1">Registered accounts</span>
        </div>

        <div class="p-5">
            <span class="block text-[11px] font-medium uppercase tracking-wider text-[#A1A1AA]">Active accounts</span>
            <div class="text-2xl font-semibold text-[#18181B] tabular-nums mt-1">${stats.activeUsers}</div>
            <span class="block text-xs text-[#52525B] mt-1">Allowed to sign in</span>
        </div>

        <div class="p-5">
            <span class="block text-[11px] font-medium uppercase tracking-wider text-[#A1A1AA]">Catalog meals</span>
            <div class="text-2xl font-semibold text-[#18181B] tabular-nums mt-1">${stats.totalMeals}</div>
            <span class="block text-xs text-[#52525B] mt-1">Nutrition entries</span>
        </div>

        <div class="p-5">
            <span class="block text-[11px] font-medium uppercase tracking-wider text-[#A1A1AA]">Saved menus</span>
            <div class="text-2xl font-semibold text-[#18181B] tabular-nums mt-1">${stats.totalMenus}</div>
            <span class="block text-xs text-[#52525B] mt-1">Active menus in database</span>
        </div>
    </div>
</div>

<!-- Top Popular Meals -->
<div class="fsb-card overflow-hidden">
    <div class="px-5 py-3.5 border-b border-[#E4E4E7] flex items-baseline justify-between">
        <h2 class="text-sm font-semibold text-[#18181B]">Top 5 most popular meals</h2>
        <span class="text-xs text-[#A1A1AA]">By total servings ordered</span>
    </div>
    <div class="overflow-x-auto">
        <table class="min-w-full divide-y divide-[#E4E4E7] text-sm">
            <thead class="bg-[#FAFAF9]">
            <tr>
                <th class="px-5 py-2.5 text-left text-[11px] font-medium text-[#52525B] uppercase tracking-wider">Meal</th>
                <th class="px-5 py-2.5 text-left text-[11px] font-medium text-[#52525B] uppercase tracking-wider">Category</th>
                <th class="px-5 py-2.5 text-right text-[11px] font-medium text-[#52525B] uppercase tracking-wider">Servings</th>
            </tr>
            </thead>
            <tbody class="divide-y divide-[#E4E4E7]">
            <c:forEach var="m" items="${stats.topMeals}">
                <tr class="hover:bg-[#FAFAF9] transition-colors">
                    <td class="px-5 py-3 font-medium text-[#18181B]"><c:out value="${m.nom}"/></td>
                    <td class="px-5 py-3 text-xs text-[#52525B]"><c:out value="${m.categorie}"/></td>
                    <td class="px-5 py-3 text-right font-semibold text-[#18181B] tabular-nums">${m.totalPortions}</td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/fragments/footer.jspf" %>
