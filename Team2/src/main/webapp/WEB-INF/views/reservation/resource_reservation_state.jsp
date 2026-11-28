<%@page import="java.util.HashMap"%>
<%@page import="Team2.DTO.DLoanDTO"%>
<%@page import="Team2.DTO.DReservationDTO"%>
<%@page import="Team2.DTO.DResourceDTO"%>
<%@page import="java.util.List"%>
<%@page import="Team2.DTO.DPenaltyDTO"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>


<html>
<head>
<meta charset="UTF-8">
<title>자원 예약 현황 - Team2</title>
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
			<span class="title"> 유닛 (${unitId}) 예약 상태 조회 서비스 </span> <span
				class="description"> 이 유닛의 자원 예약 목록으로 이동하려면 <span
				class="button"> <a
					href='${pageContext.request.contextPath}/loan/list?unitId=${unitId}'>
						예약 목록</a>
			</span> 로 이동합니다.
			</span>
		</div>

		<div class="text-set-1 green">
			<span class="title"> 공개 예약 조회 </span> <span class="description">
				현재 선택한 이 자원 ${resourceId } 건에 대한 예약 조회 내역입니다. </span>
		</div>


		<%
		List<Long> loanLongs = (List<Long>) request.getAttribute("loanLongs");

		List<DReservationDTO> reservations = (List<DReservationDTO>) request.getAttribute("reservations");

		out.println("<table width='100%'>");
		out.println(
				"<tr><td>예약 번호</td><td>예약자 고유 번호</td><td>자원 번호</td><td>예약 진행 날짜</td><td>예약 시작 시간</td><td>예약 종료 시간</td><td>상태</td><td>액션</td></tr>");

		for (DReservationDTO reservation : reservations) {

			out.println("<tr><td>");
			out.println(reservation.getReservationId());
			out.println("</td><td>");
			out.println(reservation.getMembershipId());
			out.println("</td><td>");
			out.println(reservation.getResourceId());
			out.println("</td><td>");
			out.println(reservation.getRequestedAt());
			out.println("</td><td>");
			out.println(reservation.getStartAt());
			out.println("</td><td>");
			out.println(reservation.getEndAt());
			out.println("</td><td>");
			out.println(reservation.getReservationStatus());
			out.println("</td><td>");

			if (loanLongs.contains(reservation.getReservationId())) {
				out.println("<button class='button blue' onclick=\"location.href='" + request.getContextPath()
				+ "/loan/loan_state?unitId=" + request.getAttribute("unitId") + "&reservationId="
				+ reservation.getReservationId() + "';\">대여<br>정보</button>");
			} else {
				out.println("대여 대기");
			}

			out.println("</td></tr>");
		}
		out.println("</table>");
		%>

	</div>
</body>

</html>






