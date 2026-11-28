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
	
	
		<%if ((Long) request.getAttribute("idx") == 0) {%>
		

		alert('제한을 해제처리 하지 않았습니다. 이미 제한이 되어 있지 않거나 실패했습니다.');
		<%} else {%>
			alert('제한이 해제되었습니다!');
		<%}%>
		location.href="<%=request.getContextPath()%>/penalty/admin/list?unitId=<%=request.getAttribute("unitId")%>";
	</script>

</body>
</html>
