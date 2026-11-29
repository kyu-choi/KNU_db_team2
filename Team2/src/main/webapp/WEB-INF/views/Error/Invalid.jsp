<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>요청 오류 - Team2</title>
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
                   잘못된 접근입니다. 관리자에게 문의하십시오.<br>
                   	<%
						String emsg = (String) request.getAttribute("errorMessage");
						if (emsg != null && !emsg.isEmpty()) {
						%>
								<p>${errorMessage}</p>
				
				
						<%
						}
						%>
                </span>
            </div>
            
        </div>
    </body>
</html>
