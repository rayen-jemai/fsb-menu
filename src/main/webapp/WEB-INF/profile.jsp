<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="nut" uri="http://www.fsb.tn/taglibs/nutri" %>
<%@ include file="/WEB-INF/fragments/header.jspf" %>
<%@ include file="/WEB-INF/fragments/nav.jspf" %>

<div class="mb-6">
    <h1 class="text-xl font-semibold tracking-tight text-[#18181B]">Profile &amp; Goals</h1>
    <p class="text-xs text-[#52525B] mt-0.5">Manage your personal details, password, and daily targets.</p>
</div>

<div class="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
    <!-- Personal Info & Password -->
    <div class="lg:col-span-6 space-y-6">
        <div class="fsb-card p-6">
            <h2 class="text-sm font-semibold text-[#18181B] mb-4">Account details</h2>
            <form method="post" action="<c:url value='/profile'/>" class="space-y-4">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <input type="hidden" name="action" value="updateProfile">

                <div>
                    <label class="block text-xs font-medium text-[#52525B] mb-1">Username</label>
                    <input type="text" disabled value="<c:out value='${sessionScope.utilisateurObj.username}'/>"
                           class="w-full px-3.5 py-2 rounded-[6px] border border-[#E4E4E7] bg-[#FAFAF9] text-[#A1A1AA] text-sm">
                </div>

                <div>
                    <label for="displayNameInput" class="block text-xs font-medium text-[#52525B] mb-1">Display name</label>
                    <input id="displayNameInput" type="text" name="displayName" required
                           value="<c:out value='${sessionScope.utilisateurObj.displayName}'/>"
                           class="fsb-input w-full px-3.5 py-2 text-sm">
                </div>

                <div>
                    <label for="emailInput" class="block text-xs font-medium text-[#52525B] mb-1">Email address</label>
                    <input id="emailInput" type="email" name="email" required
                           value="<c:out value='${sessionScope.utilisateurObj.email}'/>"
                           class="fsb-input w-full px-3.5 py-2 text-sm">
                </div>

                <button type="submit" class="fsb-btn-primary px-4 py-2 text-sm">
                    Save profile
                </button>
            </form>
        </div>

        <div class="fsb-card p-6">
            <h2 class="text-sm font-semibold text-[#18181B] mb-4">Security &amp; Password</h2>
            <form method="post" action="<c:url value='/profile'/>" class="space-y-4">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <input type="hidden" name="action" value="changePassword">

                <div>
                    <label for="currentPwd" class="block text-xs font-medium text-[#52525B] mb-1">Current password</label>
                    <input id="currentPwd" type="password" name="currentPassword" required
                           class="fsb-input w-full px-3.5 py-2 text-sm">
                </div>

                <div>
                    <label for="newPwd" class="block text-xs font-medium text-[#52525B] mb-1">New password</label>
                    <input id="newPwd" type="password" name="newPassword" required minlength="8"
                           placeholder="Min. 8 chars, letter + digit"
                           class="fsb-input w-full px-3.5 py-2 text-sm">
                </div>

                <div>
                    <label for="confirmPwd" class="block text-xs font-medium text-[#52525B] mb-1">Confirm password</label>
                    <input id="confirmPwd" type="password" name="confirmPassword" required minlength="8"
                           class="fsb-input w-full px-3.5 py-2 text-sm">
                </div>

                <button type="submit" class="fsb-btn-secondary px-4 py-2 text-sm">
                    Update password
                </button>
            </form>
        </div>
    </div>

    <!-- Nutrition Goals -->
    <div class="lg:col-span-6">
        <div class="fsb-card p-6">
            <h2 class="text-sm font-semibold text-[#18181B] mb-1">Daily nutrition goals</h2>
            <p class="text-xs text-[#52525B] mb-5">
                These values are used as your automatic baseline in the nutrition summary.
            </p>

            <form method="post" action="<c:url value='/profile'/>" class="space-y-4">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <input type="hidden" name="action" value="updateGoals">

                <div>
                    <label for="targetCalories" class="block text-xs font-medium text-[#52525B] mb-1">
                        Calorie target (kcal / day)
                    </label>
                    <input id="targetCalories" type="number" step="50" min="500" max="10000" name="targetCalories" required
                           value="<fmt:formatNumber value='${goal.targetCalories}' maxFractionDigits='0' groupingUsed='false'/>"
                           class="fsb-input tabular-nums w-full px-3.5 py-2 text-sm font-medium">
                </div>

                <div class="grid grid-cols-1 sm:grid-cols-3 gap-3">
                    <div>
                        <label for="targetProteines" class="block text-xs font-medium text-[#52525B] mb-1">Protein (g)</label>
                        <input id="targetProteines" type="number" step="5" min="0" name="targetProteines" required
                               value="<fmt:formatNumber value='${goal.targetProteines}' maxFractionDigits='0' groupingUsed='false'/>"
                               class="fsb-input tabular-nums w-full px-3.5 py-2 text-sm font-medium">
                    </div>

                    <div>
                        <label for="targetGlucides" class="block text-xs font-medium text-[#52525B] mb-1">Carbohydrates (g)</label>
                        <input id="targetGlucides" type="number" step="5" min="0" name="targetGlucides" required
                               value="<fmt:formatNumber value='${goal.targetGlucides}' maxFractionDigits='0' groupingUsed='false'/>"
                               class="fsb-input tabular-nums w-full px-3.5 py-2 text-sm font-medium">
                    </div>

                    <div>
                        <label for="targetLipides" class="block text-xs font-medium text-[#52525B] mb-1">Fat (g)</label>
                        <input id="targetLipides" type="number" step="5" min="0" name="targetLipides" required
                               value="<fmt:formatNumber value='${goal.targetLipides}' maxFractionDigits='0' groupingUsed='false'/>"
                               class="fsb-input tabular-nums w-full px-3.5 py-2 text-sm font-medium">
                    </div>
                </div>

                <button type="submit" class="fsb-btn-primary w-full py-2.5 text-sm">
                    Save my goals
                </button>
            </form>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/fragments/footer.jspf" %>
