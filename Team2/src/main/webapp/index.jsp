<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="ko">
<head><meta charset="UTF-8"><title>Team2</title></head>
<body>
    <h1>Team2 Phase 4</h1>
    <% if (session.getAttribute("userId") instanceof Long) { %>
        <p><a href="<%= request.getContextPath() %>/unit/list">Unit 목록으로 이동</a></p>
    <% } else { %>
        <p><a href="<%= request.getContextPath() %>/account/login">로그인</a></p>
        <p><a href="<%= request.getContextPath() %>/account/register">회원가입</a></p>
    <% } %>
</body>
</html>
