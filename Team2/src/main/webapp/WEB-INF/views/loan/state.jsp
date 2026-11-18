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
<title>Insert title here</title>
</head>
<body>

사용자께서는
유닛 ID <%= request.getAttribute("unitId") %>
내 <%= request.getAttribute("loanId") %>번 건에 대해 진행하였습니다.

시간 내 반납하지 않는 경우 관리자에 의해 경고를 받을 수 있습니다.<br>
반드시 반납 후 "반납하기" 기능을 통해 반납을 수행해주시기 바랍니다.<br>
<hr>

<%
	DReservationDTO reservation = (DReservationDTO) request.getAttribute("reservation");

	
	out.println("<table>")	;
	out.println("<tr><td>예약 번호</td><td>예약자 고유 번호</td><td>자원 번호</td><td>예약 진행 날짜</td><td>예약 시작 시간</td><td>예약 종료 시간</td></tr>");
	
	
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
	

	out.println("<table>")	;
	out.println("<tr><td>대여 번호</td><td>예약 번호</td><td>예약 사용 시작일</td><td>예약 사용 종료일</td><td>대여 상태</td><td>대여 시작 시간</td><td>반납 시간</td><td>비고</td></tr>");

	DLoanDTO loanDTO =  (DLoanDTO)request.getAttribute("loan");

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
	DLoanDTO loan = (DLoanDTO)request.getAttribute("loan");
	
	
	if(loan.getReturnStatus().equals("RETURNED")==false)
		out.println("<button onclick=\"location.href='" + request.getContextPath() +"/loan/return?unitId=" + request.getAttribute("unitId") +"&loanId=" +  loan.getLoanId()   +"';\">반납 하기</button>");
	else{
		if(request.getAttribute("photos")!=null){
			List<DPhotoDTO> photos = (List<DPhotoDTO> )request.getAttribute("photos");
			for(DPhotoDTO photo : photos){
	
				out.println("<img src=\"" + getServletContext().getContextPath() +"/loan/photo?unitId=" + request.getParameter("unitId") +"&loanId=" +photo.getLoanId()+"&photoNo=" + photo.getPhotoNo() +"\"/>");
			}
		}
	}
	
%>
</body>
</html>