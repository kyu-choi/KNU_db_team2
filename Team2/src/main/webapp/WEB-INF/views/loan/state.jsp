<%@page import="Team2.DTO.DPhotoDTO"%>
<%@page import="Team2.DTO.DReservationDTO"%>
<%@page import="Team2.DTO.DLoanDTO"%>
<%@page import="java.util.List"%>
<%@page import="Team2.DTO.DPenaltyDTO"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>




<html>
<head>
<meta charset="UTF-8">
<title>내 대여 상세 - Team2</title>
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
			<span class="title"> 내 대여 현황 조회 </span> <span class="description">
				현재 선택한 이 대여 ${loanId } 건에 대한 예약 조회 내역입니다.<br> 반드시 사용이 끝난 경우 전산
				반납 처리를 해야 합니다.
			</span>
		</div>




		<%
		DReservationDTO reservation = (DReservationDTO) request.getAttribute("reservation");

		out.println("<table width='100%'>");
		out.println(
				"<tr><td>예약 번호</td><td>예약자 고유 번호</td><td>자원 번호</td><td>예약 진행 날짜</td><td>예약 시작 시간</td><td>예약 종료 시간</td><td>상태</td></tr>");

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
		out.println("</td></tr>");

		out.println("</table><hr>");

		out.println("<table width='100%'>");
		out.println(
				"<tr><td>대여 번호</td><td>예약 번호</td><td>예약 사용 시작일</td><td>예약 사용 종료일</td><td>대여 상태</td><td>대여 시작 시간</td><td>반납 시간</td><td>비고</td></tr>");

		DLoanDTO loanDTO = (DLoanDTO) request.getAttribute("loan");

		out.println("<tr><td>");
		out.println(loanDTO.getLoanId());

		out.println("</td><td>");
		out.println(loanDTO.getReservationId());
		out.println("</td><td>");
		out.println(loanDTO.getUsageStartedAt());
		out.println("</td><td>");
		out.println(loanDTO.getDueAt());
		out.println("</td><td>");
		out.println(loanDTO.getReturnStatus());
		out.println("</td><td>");
		out.println(loanDTO.getReturnedAt());
		out.println("</td><td>");
		out.println(loanDTO.getReturnDescription());
		out.println("</td>");

		out.println("</tr>");

		out.println("</table>");
		DLoanDTO loan = (DLoanDTO) request.getAttribute("loan");

		if (loan.getReturnStatus().equals("RETURNED") == false)
			out.println("<button class='button right green' onclick=\"location.href='" + request.getContextPath()
			+ "/loan/return?unitId=" + request.getAttribute("unitId") + "&loanId=" + loan.getLoanId()
			+ "';\">반납 하기</button>");
		else {
			if (request.getAttribute("photos") != null) {
				List<DPhotoDTO> photos = (List<DPhotoDTO>) request.getAttribute("photos");
				for (DPhotoDTO photo : photos) {

			out.println("<img src=\"" + getServletContext().getContextPath() + "/loan/photo?unitId="
					+ request.getParameter("unitId") + "&loanId=" + photo.getLoanId() + "&photoNo=" + photo.getPhotoNo()
					+ "\"/>");
				}
			}
		}
		%>

	</div>
</body>

</html>




