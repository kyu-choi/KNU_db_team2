<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>Unit 생성 - Team2</title>
</head>
<body>
    <h1>Unit 생성</h1>

    <%-- 오류 문구는 Servlet 또는 Service가 정한 입력 검증 메시지만 전달한다. --%>
    <p>${errorMessage}</p>

    <form method="post" action="${pageContext.request.contextPath}/unit/create">
        <p>
            <label for="name">Unit 이름</label>
            <input id="name" name="name" type="text" required autofocus>
        </p>
        <p>
            <label for="description">Unit 설명</label>
            <textarea id="description" name="description" rows="4"></textarea>
        </p>
        <fieldset>
            <legend>공개 설정</legend>
            <label>
                <input type="radio" name="visibility" value="PUBLIC" checked>
                공개
            </label>
            <label>
                <input type="radio" name="visibility" value="PRIVATE">
                비공개
            </label>
        </fieldset>
        <p>
            <label for="inviteCode">비공개 Unit 초대코드</label>
            <input id="inviteCode" name="inviteCode" type="text">
        </p>
        <button type="submit">생성</button>
    </form>

    <p><a href="${pageContext.request.contextPath}/unit/list">Unit 목록으로 돌아가기</a></p>
</body>
</html>
