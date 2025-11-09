<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Список користувачів" scope="request" />
<%@ include file="common/header.jspf" %>

<h2>
    Список користувачів
    <c:if test="${not empty filterTeam}">
        (Команда: ${filterTeam.name})
    </c:if>
</h2>

<c:if test="${sessionScope.currentUser.role == 'ADMIN'}">
    <p><a href="${ctx}/users/add" class="btn">Додати користувача</a></p>
</c:if>

<table>
    <thead>
    <tr>
        <th>Логін</th>
        <th>Повне ім'я</th>
        <th>Групи</th>
        <c:if test="${sessionScope.currentUser.role == 'ADMIN'}">
            <th>Дії</th>
        </c:if>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="user" items="${userList}">
        <tr>
            <td>${user.login}</td>
            <td>${user.fullName}</td>
            <td>
                <c:forEach var="team" items="${user.teams}" varStatus="loop">
                    <c:url var="teamLink" value="/users/list">
                        <c:param name="teamId" value="${team.id}"/>
                    </c:url>
                    <a href="${teamLink}">${team.name}</a>
                    <c:if test="${not loop.last}">, </c:if>
                </c:forEach>
                <c:if test="${empty user.teams}">Не призначено</c:if>
            </td>
            <c:if test="${sessionScope.currentUser.role == 'ADMIN'}">
                <td class="actions">
                    <c:url var="editLink" value="/users/edit">
                        <c:param name="id" value="${user.id}"/>
                    </c:url>
                    <a href="${editLink}" class="edit">Редагувати</a>

                    <c:url var="deleteLink" value="/users/delete">
                        <c:param name="id" value="${user.id}"/>
                    </c:url>
                    <a href="${deleteLink}" class="delete">Видалити</a>
                </td>
            </c:if>
        </tr>
    </c:forEach>
    </tbody>
</table>

<%@ include file="common/footer.jspf" %>