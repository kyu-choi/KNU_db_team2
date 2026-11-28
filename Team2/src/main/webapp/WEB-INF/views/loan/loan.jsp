<%@page import="java.util.Date"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>대여 시작 - Team2</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/global.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/table.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/button.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/textset.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/input.css">
</head>
<body>
	<div class="parent">
		<p><a class="button blue" href="${pageContext.request.contextPath}/unit/detail?unitId=${requestScope.unitId}">유닛으로 돌아가기</a></p>

		<div class="text-set-1">
			<span class="title"> 유닛 (${unitId}) 예약 서비스 </span> <span
				class="description"> 이 유닛의 자원 예약 목록으로 이동하려면 <span
				class="button"> <a
					href='${pageContext.request.contextPath}/loan/list?unitId=${unitId}'>
						예약 목록</a>
			</span> 로 이동합니다.
			</span>
		</div>

		<div class="text-set-1 green">
			<span class="title"> 예약 ${reservationId } 번 대여 </span> <span
				class="description"> 예약하신 자원에 대해 실제 대여를 수행합니다. </span>
		</div>

		<form action="${pageContext.request.contextPath }/loan/loan"
			method="POST">
			<input type="hidden" id="unitId" name="unitId"
				value="<%=request.getAttribute("unitId")%>">



			<div class="text-set-1">
				<span class="title"> 예약 번호 </span> <span class="description">
					예약하신 예약 번호를 입력하십시오.<br> <input type="number" class="input"
					id="reservationId" name="reservationId" required
					value="<%=request.getAttribute("reservationId")%>" readonly>
				</span>
			</div>
			<div class="text-set-1">
				<span class="title"> 예정 반납 시간 </span> <span class="description">
					예정 반납 시간은 예약 시간과 예약 종료 시간 사이에 있어야 합니다.<br> <input
					type="datetime-local" class="input" id="returnDate"
					name="returnDate" required value="1">

				</span>
			</div>

			<div class="text-set-1 green">
				<span class="title"> 대여 </span> <span class="description">

					입력하신 정보로 대여를 수행하시겠습니까? <br>
					<button class="button green right" type="submit">등록</button>

				</span>
			</div>


		</form>

	</div>
</body>

</html>
