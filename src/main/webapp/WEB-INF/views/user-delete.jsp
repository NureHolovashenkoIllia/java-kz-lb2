<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Підтвердити видалення" scope="request" />
<%@ include file="common/header.jspf" %>

<h2>Підтвердити видалення</h2>

<c:if test="${not empty user}">
    <p>Ви впевнені, що хочете видалити користувача <strong>${user.fullName}</strong> (логін: ${user.login})?</p>

    <form method="POST" action="${ctx}/users/deleteConfirm" style="max-width: none;">
        <input type="hidden" name="id" value="${user.id}">
        <button type="submit" class="btn btn-danger">OK, Видалити</button>
        <a href="${ctx}/users/list" class="btn">Скасувати</a>
    </form>
</c:if>

<c:if test="${empty user}">
    <p class="error">Користувача не знайдено.</p>
</c:if>

<%@ include file="common/footer.jspf" %>