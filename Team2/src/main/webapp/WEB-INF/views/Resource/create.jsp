<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%!
    private String escapeHtml(Object value) {
        if (value == null) {
            return "";
        }
        return value.toString()
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
%>
<%
    Long unitId = (Long) request.getAttribute("unitId");
    String name = (String) request.getAttribute("name");
    String location = (String) request.getAttribute("location");
    String description = (String) request.getAttribute("description");
    String resourceType = (String) request.getAttribute("resourceType");
    String errorMessage = (String) request.getAttribute("errorMessage");
%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>자원 등록 - Team2</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/global.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/button.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/table.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/textset.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/input.css">
</head>
<body>
<main class="parent">
    <p><a class="button blue" href="${pageContext.request.contextPath}/unit/detail?unitId=${requestScope.unitId}">유닛으로 돌아가기</a></p>

    <h1>자원 등록</h1>

    <% if (errorMessage != null) { %>
        <p class="message-error"><%= escapeHtml(errorMessage) %></p>
    <% } %>

    <form method="post" action="<%= request.getContextPath() %>/resource/create">
        <input type="hidden" name="unitId" value="<%= unitId %>">
        <p>
            <label for="name">이름</label>
            <input type="text" id="name" name="name" value="<%= escapeHtml(name) %>" required>
        </p>
        <p>
            <label for="location">위치</label>
            <input type="text" id="location" name="location" value="<%= escapeHtml(location) %>" required>
        </p>
        <p>
            <label for="description">설명</label>
            <textarea id="description" name="description"><%= escapeHtml(description) %></textarea>
        </p>
        <p>
            <label for="resourceType">종류</label>
            <select id="resourceType" name="resourceType" required>
                <option value="SPACE" <%= "SPACE".equals(resourceType) ? "selected" : "" %>>공간</option>
                <option value="EQUIPMENT" <%= "EQUIPMENT".equals(resourceType) ? "selected" : "" %>>장비</option>
            </select>
        </p>
        <button class="button green" type="submit">등록</button>
    </form>

    <p><a href="<%= request.getContextPath() %>/resource/list?unitId=<%= unitId %>">자원 목록으로 돌아가기</a></p>
</main>
</body>
</html>
