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
<title>내 예약·대여 이력 - Team2</title>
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
			<span class="title"> 내 예약 상태 조회 </span> <span class="description">
				내가 이 유닛에 등록한 예약 정보를 조회합니다. </span>
		</div>


		<%
		List<DReservationDTO> reservations = (List<DReservationDTO>) request.getAttribute("reservations");
		List<DLoanDTO> loans = (List<DLoanDTO>) request.getAttribute("loans");
		HashMap<Long, DLoanDTO> reservationToLoan = (HashMap<Long, DLoanDTO>) request.getAttribute("reservationToLoan");

		out.println("<table>");
		out.println(
				"<tr><td>예약 번호</td><td>자원 번호</td><td>예약 진행 날짜</td><td>예약 시작 시간</td><td>예약 종료 시간</td><td>상태</td><td>액션</td></tr>");

		for (DReservationDTO reservation : reservations) {

			out.println("<tr><td>");
			out.println(reservation.getReservationId());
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
			if (reservation.getReservationStatus().equalsIgnoreCase("CONFIRMED")
			&& reservationToLoan.containsKey(reservation.getReservationId()) == false) {
				//예약하고 취소가 가능한 상태인 경우 (대여가 시작되지 않은 경우)
				out.println("<button  class='button green' onclick=\"location.href='" + request.getContextPath()
				+ "/loan/loan?unitId=" + request.getAttribute("unitId") + "&reservationId="
				+ reservation.getReservationId() + "';\">대여 시작</button>");
				out.println("<button  class='button red' onclick=\"location.href='" + request.getContextPath()
				+ "/loan/cancel?unitId=" + request.getAttribute("unitId") + "&reservationId="
				+ reservation.getReservationId() + "';\">예약 취소</button>");

			} else if (reservation.getReservationStatus().equalsIgnoreCase("CONFIRMED")
			&& reservationToLoan.containsKey(reservation.getReservationId())) {
				DLoanDTO loan = reservationToLoan.get(reservation.getReservationId());
				//대여를 진행 한 경우
				out.println("<button class='button blue' onclick=\"location.href='" + request.getContextPath()
				+ "/loan/state?unitId=" + request.getAttribute("unitId") + "&loanId=" + loan.getLoanId()
				+ "';\">대여 정보</button>");

			}

			out.println("</td></tr>");
		}
		out.println("</table>");
		%>

	</div>
</body>

</html>



