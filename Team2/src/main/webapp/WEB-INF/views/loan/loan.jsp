<%@page import="java.util.Date"%>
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
내 <%= request.getAttribute("reservationId") %>번 건에 대해 실제 대여를 진행합니다.
<hr>


<form action="${pageContext.request.contextPath }/loan/loan" method="POST">

	<h3> 대여 정보 입력 </h3>
	<input type="hidden" id="unitId" name="unitId" value="<%= request.getAttribute("unitId") %>">
	<div>
		예약 번호
		<input type="number" id="reservationId" name="reservationId" required value="<%= request.getAttribute("reservationId") %>" readonly>

	</div>
	
	<div>
		예정 반납 시간
		<input type="datetime-local" id="returnDate" name="returnDate" required value="1">
	</div>
	<button type="submit">등록</button>
</form>


</body>
</html>