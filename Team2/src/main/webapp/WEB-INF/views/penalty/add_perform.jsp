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

	alert('벌점을 부여하였습니다. 기록된 내부 번호 :  <%= request.getAttribute("idx") %>');
	location.href="<%= request.getContextPath() %>/penalty/admin/list?unitId=<%= request.getAttribute("unitId") %>";

</script>

</body>
</html>