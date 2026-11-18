<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
</head>
<body>

유닛 ID <%= request.getAttribute("unitId") %>
내 <%= request.getAttribute("membershipId") %>번(<%= request.getAttribute("dstName") %>님)의 제한을 해제합니다.
<hr>


<form action="${pageContext.request.contextPath }/penalty/admin/unban" method="POST">

	<h3> 부여 정보 입력 </h3>
	<input type="hidden" id="unitId" name="unitId" value="<%= request.getAttribute("unitId") %>">
	<div>
		해제 대상
		
		<input type="number" id="membershipId" name="membershipId" required value="<%= request.getAttribute("membershipId") %>" readonly>

	</div>
	
	<button type="submit">등록</button>
</form>


</body>
</html>