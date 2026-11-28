<%@page import="java.util.Date"%>
<%@page import="Team2.DTO.DResourceDTO"%>
<%@page import="java.util.List"%>
<%@page import="Team2.DTO.DPenaltyDTO"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>


<html>
<head>
<meta charset="UTF-8">
<title>자원 예약 - Team2</title>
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
			<span class="title"> 자원 ${resourceId } 번 예약 </span> <span
				class="description"> 선택하신 자원을 예약하기 위해 예약 정보를 입력해 주십시요. </span>
		</div>


		<form action="${pageContext.request.contextPath }/loan/reserve"
			method="POST">
			<input class="input" type="hidden" id="unitId" name="unitId"
				value="<%=request.getAttribute("unitId")%>">

			<div class="text-set-1">
				<span class="title"> 예약 대상 장비 </span> <span class="description">
					예약 대상 장비 고유 번호를 입력하십시오.<br> <input class="input" type="number"
					id="resourceId" name="resourceId" required
					value="<%=request.getAttribute("resourceId")%>" readonly>
				</span>
			</div>
			<div class="text-set-1">
				<span class="title"> 예약 시작 시간 </span> <span class="description">
					예약을 시작할 시간대를 입력하십시오.<br> <input class="input"
					type="datetime-local" id="startDate" name="startDate" required
					value="1">
				</span>
			</div>

			<div class="text-set-1">
				<span class="title"> 예약 종료 시간 </span> <span class="description">
					예약을 종료할 시간대를 입력하십시오.<br> <input class="input"
					type="datetime-local" id="endDate" name="endDate" required
					value="1">
				</span>
			</div>



			<div class="text-set-1 green">
				<span class="title"> 예약 </span> <span class="description"> 예약
					등록을 누르면 서비스의 예약 방침 및 대여 서비스 이용 약관에 동의하는 것으로 간주됩니다. <br>
					<button class="button green right" type="submit">등록</button>

				</span>
			</div>


		</form>
</body>

</html>



