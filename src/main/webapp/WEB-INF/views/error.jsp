<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page isErrorPage="true" %>
<c:set var="pageTitle" value="Помилка" scope="request" />
<%@ include file="common/header.jspf" %>

<h2>Сталася помилка</h2>

<p class="error">
    <strong>На жаль, ваш запит не може бути оброблений.</strong>
</p>

<c:if test="${not empty errorMessage}">
    <p>Деталі: ${errorMessage}</p>
</c:if>

<p><a href="${ctx}/users/list">Повернутися на головну</a></p>

<%@ include file="common/footer.jspf" %>