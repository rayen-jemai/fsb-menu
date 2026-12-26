<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="nut" uri="http://www.fsb.tn/taglibs/nutri" %>
<%@ include file="/WEB-INF/fragments/header.jspf" %>
<%@ include file="/WEB-INF/fragments/nav.jspf" %>

<div class="flex flex-wrap items-center justify-between gap-4 mb-6">
    <div>
        <span class="block text-[11px] font-medium uppercase tracking-wider text-[#A1A1AA] mb-0.5">Administration</span>
        <h1 class="text-xl font-semibold tracking-tight text-[#18181B]">User Management</h1>
    </div>
    <a href="<c:url value='/admin/dashboard'/>" class="fsb-btn-secondary px-3 py-1.5 text-xs">
        &larr; Dashboard
    </a>
</div>

<div class="fsb-card overflow-hidden">
    <div class="overflow-x-auto">
        <table class="min-w-full divide-y divide-[#E4E4E7] text-sm">
            <thead class="bg-[#FAFAF9]">
            <tr>
                <th class="px-5 py-2.5 text-left text-[11px] font-medium text-[#52525B] uppercase tracking-wider">User</th>
                <th class="px-5 py-2.5 text-left text-[11px] font-medium text-[#52525B] uppercase tracking-wider">Email</th>
                <th class="px-5 py-2.5 text-left text-[11px] font-medium text-[#52525B] uppercase tracking-wider">Role</th>
                <th class="px-5 py-2.5 text-left text-[11px] font-medium text-[#52525B] uppercase tracking-wider">Status</th>
                <th class="px-5 py-2.5 text-right text-[11px] font-medium text-[#52525B] uppercase tracking-wider">Actions</th>
            </tr>
            </thead>
            <tbody class="divide-y divide-[#E4E4E7]">
            <c:forEach var="u" items="${users}">
                <tr class="hover:bg-[#FAFAF9] transition-colors">
                    <td class="px-5 py-3">
                        <div class="font-medium text-[#18181B]"><c:out value="${u.displayName}"/></div>
                        <div class="text-xs text-[#A1A1AA]">@<c:out value="${u.username}"/></div>
                    </td>
                    <td class="px-5 py-3 text-xs text-[#52525B]"><c:out value="${u.email}"/></td>
                    <td class="px-5 py-3 text-xs">
                        <c:choose>
                            <c:when test="${u.admin}">
                                <span class="font-medium text-[#166534]">Admin</span>
                            </c:when>
                            <c:otherwise>
                                <span class="text-[#52525B]">User</span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                    <td class="px-5 py-3 text-xs">
                        <c:choose>
                            <c:when test="${u.active}">
                                <span class="inline-flex items-center gap-1.5 text-[#166534]">
                                    <span class="w-1.5 h-1.5 rounded-full bg-[#166534]"></span>
                                    Active
                                </span>
                            </c:when>
                            <c:otherwise>
                                <span class="inline-flex items-center gap-1.5 text-[#BE123C]">
                                    <span class="w-1.5 h-1.5 rounded-full bg-[#BE123C]"></span>
                                    Suspended
                                </span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                    <td class="px-5 py-3 text-right text-xs whitespace-nowrap">
                        <c:choose>
                            <c:when test="${u.id == sessionScope.utilisateurObj.id}">
                                <span class="text-[#A1A1AA] italic">Current account</span>
                            </c:when>
                            <c:otherwise>
                                <div class="inline-flex items-center gap-3">
                                    <form method="post" action="<c:url value='/admin/users'/>" class="inline">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="action" value="changeRole">
                                        <input type="hidden" name="userId" value="${u.id}">
                                        <input type="hidden" name="role" value="${u.admin ? 'USER' : 'ADMIN'}">
                                        <button type="submit" class="font-medium text-[#52525B] hover:text-[#18181B] transition-colors">
                                            ${u.admin ? 'Demote' : 'Make admin'}
                                        </button>
                                    </form>
                                    <form method="post" action="<c:url value='/admin/users'/>" class="inline">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="action" value="toggleActive">
                                        <input type="hidden" name="userId" value="${u.id}">
                                        <button type="submit" class="font-medium ${u.active ? 'text-[#BE123C]' : 'text-[#166534]'} hover:underline">
                                            ${u.active ? 'Suspend' : 'Activate'}
                                        </button>
                                    </form>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/fragments/footer.jspf" %>
