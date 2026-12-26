<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="nut" uri="http://www.fsb.tn/taglibs/nutri" %>
<%@ include file="/WEB-INF/fragments/header.jspf" %>
<%@ include file="/WEB-INF/fragments/nav.jspf" %>

<div class="max-w-md mx-auto mt-6 mb-10">
    <div class="fsb-card p-7">
        <div class="mb-6">
            <p class="text-xs font-medium text-[#166534] mb-1">FSB Menu</p>
            <h1 class="text-xl font-semibold tracking-tight text-[#18181B]">Create account</h1>
            <p class="text-xs text-[#52525B] mt-1">Track your meals and nutrition goals</p>
        </div>

        <c:if test="${not empty requestScope.erreur}">
            <div class="mb-5 rounded-[6px] border border-[#FECDD3] bg-[#FFF1F2] px-3.5 py-2.5 text-xs font-medium text-[#BE123C]">
                <c:out value="${requestScope.erreur}"/>
            </div>
        </c:if>

        <form method="post" action="<c:url value='/register'/>" class="space-y-4">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

            <div class="grid grid-cols-1 sm:grid-cols-2 gap-3.5">
                <div>
                    <label for="usernameInput" class="block text-xs font-medium text-[#52525B] mb-1.5">
                        Username
                    </label>
                    <input id="usernameInput" type="text" name="username" required minlength="3" maxlength="30"
                           value="<c:out value='${requestScope.usernameValue}'/>"
                           placeholder="sara_ben"
                           class="fsb-input w-full px-3.5 py-2.5 text-sm">
                </div>

                <div>
                    <label for="displayNameInput" class="block text-xs font-medium text-[#52525B] mb-1.5">
                        Full name
                    </label>
                    <input id="displayNameInput" type="text" name="displayName" required minlength="2" maxlength="100"
                           value="<c:out value='${requestScope.displayNameValue}'/>"
                           placeholder="Sara Ben Ali"
                           class="fsb-input w-full px-3.5 py-2.5 text-sm">
                </div>
            </div>

            <div>
                <label for="emailInput" class="block text-xs font-medium text-[#52525B] mb-1.5">
                    Email address
                </label>
                <input id="emailInput" type="email" name="email" required maxlength="120"
                       value="<c:out value='${requestScope.emailValue}'/>"
                       placeholder="sara@example.tn"
                       class="fsb-input w-full px-3.5 py-2.5 text-sm">
            </div>

            <div class="grid grid-cols-1 sm:grid-cols-2 gap-3.5">
                <div>
                    <label for="passwordInput" class="block text-xs font-medium text-[#52525B] mb-1.5">
                        Password
                    </label>
                    <input id="passwordInput" type="password" name="password" required minlength="8"
                           placeholder="Min. 8 chars, letter + digit"
                           class="fsb-input w-full px-3.5 py-2.5 text-sm">
                </div>

                <div>
                    <label for="confirmInput" class="block text-xs font-medium text-[#52525B] mb-1.5">
                        Confirm password
                    </label>
                    <input id="confirmInput" type="password" name="confirmPassword" required minlength="8"
                           placeholder="••••••••"
                           class="fsb-input w-full px-3.5 py-2.5 text-sm">
                </div>
            </div>

            <button type="submit" class="fsb-btn-primary w-full py-2.5 text-sm">
                Sign up
            </button>
        </form>

        <p class="text-center text-xs text-[#52525B] mt-6 pt-5 border-t border-[#E4E4E7]">
            Already have an account?
            <a href="<c:url value='/login'/>" class="text-[#166534] font-medium hover:underline">Sign in</a>
        </p>
    </div>
</div>

<%@ include file="/WEB-INF/fragments/footer.jspf" %>
