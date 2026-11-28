<%@page import="Team2.DTO.DResourceDTO"%>
<%@page import="java.util.List"%>
<%@page import="Team2.DTO.DPenaltyDTO"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>예약 자원 목록 - Team2</title>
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
			<span class="title"> 예약 목록 </span> <span class="description">
				현재 선택한 유닛에 존재하는 자원 목록을 조회하고 예약을 진행할 수 있습니다. </span>
		</div>


		<%
		List<DResourceDTO> resources = (List<DResourceDTO>) request.getAttribute("resources");
		out.println("<table width='100%'>");
		out.println(
				"<tr class='header'><td>자원 번호</td><td>자원 종류</td><td>자원 이름</td><td>자원 위치</td><td>자원 설명</td><td>액션</td></tr>");

		for (DResourceDTO resource : resources) {

			out.println("<tr><td>");
			out.println(resource.getResourceId());
			out.println("</td><td>");
			out.println(resource.getResourceType());
			out.println("</td><td>");
			out.println(resource.getName());
			out.println("</td><td>");
			out.println(resource.getLocation());
			out.println("</td><td>");
			out.println(resource.getDescription());
			out.println("</td><td>");
			out.println("<button class='button green' onclick=\"location.href='" + request.getContextPath()
			+ "/loan/reserve?unitId=" + request.getAttribute("unitId") + "&resourceId=" + resource.getResourceId()
			+ "';\">예약</button>");
			out.println("<button class='button green'  onclick=\"location.href='" + request.getContextPath()
			+ "/loan/resource_state?unitId=" + request.getAttribute("unitId") + "&resourceId="
			+ resource.getResourceId() + "';\">예약 현황</button>");
			out.println("</td></tr>");
		}
		out.println("</table>");
		%>

	</div>
</body>

</html>
