<%@page import="Team2.DTO.DRestrictionDTO"%>
<%@page import="java.util.List"%>
<%@page import="Team2.DTO.DPenaltyDTO"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>유닛 벌점 관리 - Team2</title>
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
			<span class="title"> 유닛 (${unitId}) 관리자 메뉴 </span> <span
				class="description"> 관리자 메뉴입니다. </span>
		</div>

		<div class="text-set-1 green">
			<span class="title"> 페널티 목록 조회 </span> <span class="description">
				페널티 목록 조회 결과입니다. </span>
		</div>


		<%
		List<DPenaltyDTO> penalties = (List<DPenaltyDTO>) request.getAttribute("penalties");
		out.println("<table width='100%'>");
		out.println(
				"<tr><td>기록 번호</td><td>대상 멤버십 아이디</td><td>벌점</td><td>처리 일시</td><td>사유</td><td>관련 대여 항목</td><td>액션</td></tr>");

		for (DPenaltyDTO penalty : penalties) {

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
			out.println(penalty.getLoanId() == null ? "없음" : penalty.getLoanId());
			out.println("</td><td>");
			out.println("<button class='button red' onclick=\"window.open('" + request.getContextPath()
			+ "/penalty/admin/add?unitId=" + request.getAttribute("unitId") + "&membershipId="
			+ penalty.getPenalizedMembershipId() + "');\">추가 벌점</button>");
			out.println("</td></tr>");
		}
		out.println("</table>");
		
		
		
		%>
		
		<div class="text-set-1 green">
			<span class="title"> 이용 제한 실태 </span> <span class="description">
			 해당 유닛 내 이용 제한된 사용자 정보입니다. </span>
		</div>
		
		<%
		List<DRestrictionDTO> restrictions = (List<DRestrictionDTO>) request.getAttribute("restrictions");
		out.println("<table width='100%'>");
		out.println(
				"<tr><td>기록 번호</td><td>제한 대상자</td><td>제한 시작</td><td>제한 종료</td><td>사유</td><td>제한자</td></tr>");

		for (DRestrictionDTO res : restrictions) {

			out.println("<tr><td>");
			out.println(res.getRestrictionId());
			out.println("</td><td>");
			out.println(res.getRestrictedMembershipId());
			out.println("</td><td>");
			out.println(res.getBanAt());
			out.println("</td><td>");
			out.println(res.getUnbanAt());
			out.println("</td><td>");
			out.println(res.getReason());
			out.println("</td><td>");
			out.println(res.getGrantorMembershipId());
			out.println("</td></tr>");
		}
		out.println("</table>");
		
		
		
		%>
		
	</div>
</body>

</html>

