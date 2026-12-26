<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="nut" uri="http://www.fsb.tn/taglibs/nutri" %>
<%@ include file="/WEB-INF/fragments/header.jspf" %>
<%@ include file="/WEB-INF/fragments/nav.jspf" %>

<h2>Erreur</h2>

<c:if test="${not empty requestScope.erreur}">
    <p class="erreur"><c:out value="${requestScope.erreur}"/></p>
</c:if>

<c:if test="${not empty param.message}">
    <p class="erreur"><c:out value="${param.message}"/></p>
</c:if>

<c:if test="${empty requestScope.erreur and empty param.message}">
    <p class="erreur">Une erreur inattendue est survenue lors du traitement de votre demande.</p>
</c:if>

<p><a href="<c:url value='/repas'/>">Retour au catalogue</a></p>

<%@ include file="/WEB-INF/fragments/footer.jspf" %>
