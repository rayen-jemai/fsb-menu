<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="nut" uri="http://www.fsb.tn/taglibs/nutri" %>
<%@ include file="/WEB-INF/fragments/header.jspf" %>
<%@ include file="/WEB-INF/fragments/nav.jspf" %>

<div class="max-w-md mx-auto fsb-card p-8 text-center my-10">
    <p class="text-xs font-medium uppercase tracking-wider text-[#BE123C] tabular-nums mb-1">Error 403</p>
    <h1 class="text-xl font-semibold text-[#18181B] mb-2">Access denied</h1>
    <p class="text-sm text-[#52525B] mb-6">
        <c:choose>
            <c:when test="${not empty requestScope.erreur}"><c:out value="${requestScope.erreur}"/></c:when>
            <c:otherwise>You do not have permission to access this resource.</c:otherwise>
        </c:choose>
    </p>
    <a href="<c:url value='/catalogue'/>" class="fsb-btn-primary inline-block px-4 py-2 text-sm">
        Back to catalog
    </a>
</div>

<%@ include file="/WEB-INF/fragments/footer.jspf" %>
