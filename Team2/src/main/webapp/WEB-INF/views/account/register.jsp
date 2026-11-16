<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>회원가입 - Team2</title>
</head>
<body>
    <h1>회원가입</h1>

    <%-- 메시지는 Servlet 또는 UserService가 정한 입력 검증 문구만 전달한다. --%>
    <p>${errorMessage}</p>

    <form method="post" action="${pageContext.request.contextPath}/account/register">
        <label for="name">이름</label>
        <input id="name" name="name" type="text" required autofocus>
        <button type="submit">가입</button>
    </form>

    <p><a href="${pageContext.request.contextPath}/account/login">로그인으로 돌아가기</a></p>
</body>
</html>
