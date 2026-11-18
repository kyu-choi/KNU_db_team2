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
내 <%= request.getAttribute("membershipId") %>번(<%= request.getAttribute("dstName") %>님)에게 페널티를 부여합니다.
<hr>


<form action="${pageContext.request.contextPath }/penalty/admin/add" method="POST">

	<h3> 부여 정보 입력 </h3>
	<input type="hidden" id="unitId" name="unitId" value="<%= request.getAttribute("unitId") %>">
	<div>
		벌점 부여 대상
		
		<input type="number" id="membershipId" name="membershipId" required value="<%= request.getAttribute("membershipId") %>" readonly>

	</div>
	<div>
		관련 대여 ID (-1은 없음)
		<input type="number" id="loanId" name="loanId" required value="-1">
	</div>

	<div>
		벌점
		<input type="number" id="score" name="score" required value="1">
	</div>
	
	
	<div>
		사유 입력
		<textarea type="number" id="reason" name="reason" rows="5" required placeholder="사유를 입력하십시요."></textarea>
		
	</div>
	<button type="submit">등록</button>
</form>


</body>
</html>