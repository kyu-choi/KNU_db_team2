<%@page import="Team2.DTO.DPhotoDTO"%>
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
<title>Insert title here</title>
</head>
<body>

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

	out.println("</table>");
	
	
%>
<hr>
이 예약의 대여 정보

<%

	if( request.getAttribute("loan")!=null){
		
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
		

		out.println("<hr>");
		if(request.getAttribute("photos")!=null){
			List<DPhotoDTO> photos = (List<DPhotoDTO> )request.getAttribute("photos");
			for(DPhotoDTO photo : photos){
	
				out.println("<img src=\"" + getServletContext().getContextPath() +"/loan/photo?unitId=" + request.getParameter("unitId") +"&loanId=" +photo.getLoanId()+"&photoNo=" + photo.getPhotoNo() +"\"/>");
			}
		}
		
	
}else{
	out.println("대여 정보가 존재하지 않습니다.");
	
}

	

%>




</body>
</html>