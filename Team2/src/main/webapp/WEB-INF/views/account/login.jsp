<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>로그인 - Team2</title>
</head>
<body>
    <h1>로그인</h1>

    <%-- 메시지는 Servlet이 정한 문구만 전달한다. --%>
    <p>${successMessage}</p>
    <p>${errorMessage}</p>

    <form method="post" action="${pageContext.request.contextPath}/account/login">
        <label for="userId">사용자 ID</label>
        <input id="userId" name="userId" type="number" min="1" required autofocus>
        <button type="submit">로그인</button>
    </form>

    <p><a href="${pageContext.request.contextPath}/account/register">회원가입</a></p>
</body>
</html>
