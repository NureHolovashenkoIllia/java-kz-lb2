<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Підтвердити видалення" scope="request" />
<%@ include file="common/header.jspf" %>

<h2>Підтвердити видалення</h2>

<c:if test="${not empty team}">
    <p>Ви впевнені, що хочете видалити команду <strong>${team.name}</strong>?</p>
    <p><em>(Всі користувачі будуть відкріплені від цієї команди)</em></p>

    <form method="POST" action="${ctx}/teams/deleteConfirm" style="max-width: none;">
        <input type="hidden" name="id" value="${team.id}">
        <button type="submit" class="btn btn-danger">OK, Видалити</button>
        <a href="${ctx}/teams/list" class="btn">Скасувати</a>
    </form>
</c:if>

<c:if test="${empty team}">
    <p class="error">Команду не знайдено.</p>
</c:if>

<%@ include file="common/footer.jspf" %>