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
대여 번호<%= request.getAttribute("loanId") %>번 건에 반납을 진행합니다!
<hr>


<form action="${pageContext.request.contextPath }/loan/return" method="POST" enctype="multipart/form-data">
	<h3> 대여 정보 입력 </h3>
	<input type="hidden" id="unitId" name="unitId" value="<%= request.getAttribute("unitId") %>">
	<div>
		대여 번호 
		<input type="number" id="loanId" name="loanId" required value="<%= request.getAttribute("loanId") %>" readonly>
	</div>
	<div>
		반납 사진
	    <input type="file" name="file" accept=".jpg,.jpeg,.png">


	</div>
	
	<div>
		반납 메시지
		<textarea  id="description" name="description" rows="5" required placeholder="메시지를 입력하십시요."></textarea>
		
	</div>
	<button type="submit">등록</button>
</form>


</body>
</html>