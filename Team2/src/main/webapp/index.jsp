<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="ko">
<head><meta charset="UTF-8"><title>공용 자원 관리 - Team2</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/global.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/button.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/table.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/textset.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/input.css">
</head>
<body>
<main class="parent">
    <h1>공용 자원 관리</h1>
    <% if (session.getAttribute("userId") instanceof Long) { %>
        <p><a href="<%= request.getContextPath() %>/unit/list">유닛 목록으로 이동</a></p>
    <% } else { %>
        <p><a href="<%= request.getContextPath() %>/account/login">로그인</a></p>
        <p><a href="<%= request.getContextPath() %>/account/register">회원가입</a></p>
    <% } %>
</main>
</body>
</html>
