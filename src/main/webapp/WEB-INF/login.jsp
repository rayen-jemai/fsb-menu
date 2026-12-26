<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="nut" uri="http://www.fsb.tn/taglibs/nutri" %>
<%@ include file="/WEB-INF/fragments/header.jspf" %>
<%@ include file="/WEB-INF/fragments/nav.jspf" %>

<div class="max-w-sm mx-auto mt-6 mb-10">
    <div class="fsb-card p-7">
        <div class="mb-6">
            <p class="text-xs font-medium text-[#166534] mb-1">FSB Menu</p>
            <h1 class="text-xl font-semibold tracking-tight text-[#18181B]">Sign in</h1>
            <p class="text-xs text-[#52525B] mt-1">Access your personal workspace</p>
        </div>

        <c:if test="${not empty requestScope.erreur}">
            <div class="mb-5 rounded-[6px] border border-[#FECDD3] bg-[#FFF1F2] px-3.5 py-2.5 text-xs font-medium text-[#BE123C]">
                <c:out value="${requestScope.erreur}"/>
            </div>
        </c:if>

        <form method="post" action="<c:url value='/login'/>" class="space-y-4">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <c:if test="${not empty requestScope.redirect}">
                <input type="hidden" name="redirect" value="<c:out value='${requestScope.redirect}'/>">
            </c:if>

            <div>
                <label for="loginInput" class="block text-xs font-medium text-[#52525B] mb-1.5">
                    Username or email
                </label>
                <input id="loginInput" type="text" name="login" required autofocus
                       value="<c:out value='${requestScope.loginValue}'/>"
                       placeholder="student or student@fsb.tn"
                       class="fsb-input w-full px-3.5 py-2.5 text-sm">
            </div>

            <div>
                <label for="passwordInput" class="block text-xs font-medium text-[#52525B] mb-1.5">
                    Password
                </label>
                <input id="passwordInput" type="password" name="password" required
                       placeholder="••••••••"
                       class="fsb-input w-full px-3.5 py-2.5 text-sm">
            </div>

            <button type="submit" class="fsb-btn-primary w-full py-2.5 text-sm">
                Sign in
            </button>
        </form>

        <p class="text-center text-xs text-[#52525B] mt-6 pt-5 border-t border-[#E4E4E7]">
            Don't have an account?
            <a href="<c:url value='/register'/>" class="text-[#166534] font-medium hover:underline">Create account</a>
        </p>
    </div>
</div>

<%@ include file="/WEB-INF/fragments/footer.jspf" %>
