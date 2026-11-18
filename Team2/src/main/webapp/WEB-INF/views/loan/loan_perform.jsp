<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
</head>
<body>

<script>

	alert('대여가 완료되었습니다. 처리 반환 값 :  <%= request.getAttribute("idx") %>');
	location.href="<%= request.getContextPath() %>/loan/state?unitId=<%= request.getAttribute("unitId") %>&loanId=<%= request.getAttribute("idx") %>";

</script>

</body>
</html>