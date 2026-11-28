<%@page import="java.util.List"%>
<%@page import="Team2.DTO.DPenaltyDTO"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>내 벌점 조회 - Team2</title>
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

		<div class="text-set-1 red">
			<span class="title"> 내 벌점 상태 조회 </span> <span class="description">
				내가 이 유닛 관리자에 의해 받은 벌점 목록입니다.<br> <b>유의</b> 지속적으로 벌점을 받는 경우 관리자에
				의해 최종 퇴출 조치될 수 있습니다.
			</span>
		</div>

		<%
		List<DPenaltyDTO> penalties = (List<DPenaltyDTO>) request.getAttribute("penalties");
		out.println("<table width='100%'>");
		out.println("<tr><td>기록 번호</td><td>벌점</td><td>처리 일시</td><td>사유</td><td>관련 대여 항목</td></tr>");

		for (DPenaltyDTO penalty : penalties) {

			out.println("<tr><td>");
			out.println(penalty.getPenaltyId());
			out.println("</td><td>");
			out.println(penalty.getPointDelta());
			out.println("</td><td>");
			out.println(penalty.getProcessedAt());
			out.println("</td><td>");
			out.println(penalty.getReason());
			out.println("</td><td>");
			out.println(penalty.getLoanId() == null ? "없음" : penalty.getLoanId());
			out.println("</td></tr>");
		}
		out.println("</table>");
		%>
	</div>
</body>

</html>

