<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${empty user ? 'Додати користувача' : 'Редагувати користувача'}" scope="request" />
<%@ include file="common/header.jspf" %>

<h2>${pageTitle}</h2>

<c:if test="${not empty error}">
    <p class="error">${error}</p>
</c:if>

<form method="POST" action="${ctx}/users/save">

    <c:if test="${not empty user}">
        <input type="hidden" name="id" value="${user.id}">
    </c:if>

    <div>
        <label for="login">Логін:</label>
        <input type="text" id="login" name="login" value="${user.login}"
        ${not empty user ? 'readonly' : ''} required>
    </div>

    <c:if test="${empty user}">
        <div>
            <label for="password">Пароль:</label>
            <input type="password" id="password" name="password" required>
        </div>
    </c:if>

    <div>
        <label for="fullName">Повне ім'я:</label>
        <input type="text" id="fullName" name="fullName" value="${user.fullName}" required>
    </div>

    <div>
        <label for="role">Роль:</label>
        <select id="role" name="role">
            <option value="USER" ${user.role == 'USER' ? 'selected' : ''}>User</option>
            <option value="ADMIN" ${user.role == 'ADMIN' ? 'selected' : ''}>Administrator</option>
        </select>
    </div>

    <div>
        <label for="teamIds">Команди (утримуйте Ctrl/Cmd для вибору декількох):</label>
        <select id="teamIds" name="teamIds" multiple size="8">
            <c:forEach var="team" items="${allTeams}">
                <c:set var="isSelected" value="false" />
                <c:forEach var="userTeam" items="${user.teams}">
                    <c:if test="${userTeam.id == team.id}">
                        <c:set var="isSelected" value="true" />
                    </c:if>
                </c:forEach>

                <option value="${team.id}" ${isSelected ? 'selected' : ''}>
                        ${team.name}
                </option>
            </c:forEach>
        </select>
    </div>

    <div>
        <button type="submit" class="btn">Зберегти</button>
        <a href="${ctx}/users/list">Скасувати</a>
    </div>
</form>

<%@ include file="common/footer.jspf" %>