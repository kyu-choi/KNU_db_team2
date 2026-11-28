<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%!
    private String escapeHtml(Object value) {
        if (value == null) return "";
        return value.toString().replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }
%>
<%
    Long unitId = (Long) request.getAttribute("unitId");
    String errorMessage = (String) request.getAttribute("errorMessage");
%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>공지사항 등록 - Team2</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/global.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/button.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/table.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/textset.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/input.css">
</head>
<body>
<main class="parent">
    <p><a class="button blue" href="${pageContext.request.contextPath}/unit/detail?unitId=${requestScope.unitId}">유닛으로 돌아가기</a></p>

    <h1>공지사항 등록</h1>
    <% if (errorMessage != null) { %>
        <p class="message-error"><%= escapeHtml(errorMessage) %></p>
    <% } %>
    <form method="post" action="<%= request.getContextPath() %>/notice/create">
        <input type="hidden" name="unitId" value="<%= unitId %>">
        <p>
            <label for="title">제목</label>
            <input type="text" id="title" name="title" value="<%= escapeHtml(request.getAttribute("title")) %>" required>
        </p>
        <p>
            <label for="content">내용</label>
            <textarea id="content" name="content" rows="10" cols="60" required><%= escapeHtml(request.getAttribute("content")) %></textarea>
        </p>
        <button class="button blue" type="submit">등록</button>
    </form>
    <p><a href="<%= request.getContextPath() %>/notice/list?unitId=<%= unitId %>">공지사항 목록으로 돌아가기</a></p>
</main>
</body>
</html>
