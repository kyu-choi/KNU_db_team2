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


	
	List<DPenaltyDTO> penalties = (List<DPenaltyDTO>)request.getAttribute("penalties");
	out.println("<table>")	;
	out.println("<tr><td>기록 번호</td><td>대상 멤버십 아이디</td><td>벌점</td><td>처리 일시</td><td>사유</td><td>관련 대여 항목</td><td>액션</td></tr>");
	
	for(DPenaltyDTO penalty : penalties) {
	
		out.println("<tr><td>");
		out.println(penalty.getPenaltyId());
		out.println("</td><td>");
		out.println(penalty.getPenalizedMembershipId());
		out.println("</td><td>");
		out.println(penalty.getPointDelta());
		out.println("</td><td>");
		out.println(penalty.getProcessedAt());
		out.println("</td><td>");
		out.println(penalty.getReason());
		out.println("</td><td>");
		out.println(penalty.getLoanId() ==null?"없음":penalty.getLoanId());
		out.println("</td><td>");
		out.println("<button onclick=\"window.open('" + request.getContextPath() +"/penalty/admin/add?unitId=" + request.getAttribute("unitId") +"&membershipId=" + penalty.getPenalizedMembershipId() +"');\">추가 벌점</button>");
		out.println("</td></tr>");
	}
	out.println("</table>");
	
%>
</body>
</html>