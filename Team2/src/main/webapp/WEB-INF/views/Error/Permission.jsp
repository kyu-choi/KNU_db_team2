<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>접근 권한 안내 - Team2</title>
        <link rel="stylesheet"  href="${pageContext.request.contextPath}/css/global.css">
        <link rel="stylesheet"  href="${pageContext.request.contextPath}/css/table.css">
        <link rel="stylesheet"  href="${pageContext.request.contextPath}/css/button.css">
        <link rel="stylesheet"  href="${pageContext.request.contextPath}/css/textset.css">
        <link rel="stylesheet"  href="${pageContext.request.contextPath}/css/input.css">
    </head>
    <body>
        <div class="parent">

            <div class="text-set-1 red">
                <span class="title">
                    오류
                </span>
                <span class="description">
                    권한이 없습니다.
                    홈으로 이동하려면 <span class="button red" onclick="location.href='${pageContext.request.contextPath}/'">여기</span>로 이동합니다.
                </span>
            </div>
            
        </div>
    </body>
</html>
