<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${empty team ? 'Додати команду' : 'Редагувати команду'}" scope="request" />
<%@ include file="common/header.jspf" %>

<h2>${pageTitle}</h2>

<form method="POST" action="${ctx}/teams/save">
    <c:if test="${not empty team}">
        <input type="hidden" name="id" value="${team.id}">
    </c:if>

    <div>
        <label for="name">Назва команди:</label>
        <input type="text" id="name" name="name" value="${team.name}" required>
    </div>

    <div>
        <button type="submit" class="btn">Зберегти</button>
        <a href="${ctx}/teams/list">Скасувати</a>
    </div>
</form>

<%@ include file="common/footer.jspf" %>