<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List"%>
<%@ page import="Team2.DTO.DUnitDTO"%>
<%!private String escapeHtml(Object value) {
		if (value == null) {
			return "";
		}
		return value.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
				.replace("'", "&#39;");
	}%>
<!DOCTYPE html>


<html>
<head>
<meta charset="UTF-8">
<title>유닛 목록 - Team2</title>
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

		<div class="text-set-1">
			<span class="title"> 작업 선택 </span> <span class="description">

				<form method="post"
					action="<%=request.getContextPath()%>/account/logout">
					<button class="button red" type="submit">로그아웃</button>
				</form> <span class="button blue"><a
					href="<%=request.getContextPath()%>/unit/create">새 Unit 생성</a></span>

			</span>
		</div>
		<div class="text-set-1">
			<span class="title"> 유닛 목록 </span> <span class="description">
				현재 존재하는 유닛 목록을 조회할 수 있습니다. 유닛 명을 선택하여 해당 유닛 페이지로 이동할 수 있습니다.</span>
		</div>





		<%
		List<DUnitDTO> units = (List<DUnitDTO>) request.getAttribute("units");
		if (units == null || units.isEmpty()) {
		%>
		<div class="text-set-1 red">
			<span class="title"> 유닛 목록 </span> <span class="description">
				<p>등록된 Unit이 없습니다.</p>
			</span>
		</div>

		<%
		} else {
		%>
		<table width=100%>
			<tr class="header">
				<td>유닛</td>
				<td>설명</td>
				<td>상태</td>
				<td>공개 여부</td>
			</tr>
			<%
			for (DUnitDTO unit : units) {
			%>
			<tr>


				<td><span class="button green"><a
					href="<%=request.getContextPath()%>/unit/detail?unitId=<%=unit.getUnitID()%>">
						<%=escapeHtml(unit.getName())%>
				</a></span></td>
				<td>
					<p><%=escapeHtml(unit.getDescription())%></p>
				</td>
				<td><%=escapeHtml(unit.getUnitStatus())%></p></td>
				<td><%=unit.getInviteCode() == null ? "공개" : "비공개"%></p></td>
			</tr>
			<%
			}
			%>
		</table>
		<%
		}
		%>

	</div>
</body>

</html>
