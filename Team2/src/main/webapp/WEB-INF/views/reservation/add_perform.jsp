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

	alert('장비를 예약했습니다. 내부 고유번호 :  <%= request.getAttribute("idx") %>');
	location.href="<%= request.getContextPath() %>/loan/mystatus?unitId=<%= request.getAttribute("unitId") %>";

</script>

</body>
</html>