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

	alert('반납 처리가 완료 되었습니다. 협조해주셔서 감사합니다. 처리 반환 값 :  <%= request.getAttribute("idx") %>');
	location.href="<%= request.getContextPath() %>/loan/state?unitId=<%= request.getAttribute("unitId") %>&loanId=<%= request.getAttribute("loanId") %>";

</script>

</body>
</html>