<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Список команд" scope="request" />
<%@ include file="common/header.jspf" %>

<h2>Список команд</h2>
<p><a href="${ctx}/teams/add" class="btn">Додати команду</a></p>

<table>
    <thead>
    <tr>
        <th>ID</th>
        <th>Назва</th>
        <th>Дії</th>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="team" items="${teamList}">
        <tr>
            <td>${team.id}</td>
            <td>${team.name}</td>
            <td class="actions">
                <c:url var="editLink" value="/teams/edit">
                    <c:param name="id" value="${team.id}"/>
                </c:url>
                <a href="${editLink}" class="edit">Редагувати</a>

                <c:url var="deleteLink" value="/teams/delete">
                    <c:param name="id" value="${team.id}"/>
                </c:url>
                <a href="${deleteLink}" class="delete">Видалити</a>
            </td>
        </tr>
    </c:forEach>
    </tbody>
</table>

<%@ include file="common/footer.jspf" %>