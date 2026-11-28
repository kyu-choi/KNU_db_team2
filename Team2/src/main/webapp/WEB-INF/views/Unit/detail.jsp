<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="Team2.DTO.DUnitDTO"%>
<%!private String escapeHtml(Object value) {
		if (value == null) {
			return "";
		}
		return value.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
				.replace("'", "&#39;");
	}%>
<%
DUnitDTO unit = (DUnitDTO) request.getAttribute("unit");
boolean isMember = Boolean.TRUE.equals(request.getAttribute("isMember"));
boolean isAdmin = Boolean.TRUE.equals(request.getAttribute("isAdmin"));
String errorMessage = (String) request.getAttribute("errorMessage");
%>
<!DOCTYPE html>
<html lang="ko">

<head>
<meta charset="UTF-8">
<title>유닛 상세 - Team2</title>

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
			<span class="title"> 유닛 (${unit.getUnitID()}) 서비스 </span> <span
				class="description"> 유닛의 목록으로 이동하려면 <span class="button">
					<a href="<%=request.getContextPath()%>/unit/list"> 목록</a>
			</span> 로 이동합니다.
			</span>
		</div>

		<div class="text-set-1 green">
			<span class="title"> <%=escapeHtml(unit.getName())%> - 유닛
			</span> <span class="description"> <b>유닛 설명</b><br> <%=escapeHtml(unit.getDescription())%>

			</span>
		</div>


		<table width=100%>
			<tr class="header">
				<td>UnitID</td>
				<td>상태</td>
				<td>공개 여부</td>
				<td>생성 시각</td>
				<td>생성자 사용자 ID</td>
			</tr>
			<tr>
				<td><%=unit.getUnitID()%></td>
				<td><%=escapeHtml(unit.getUnitStatus())%></td>
				<td><%=unit.getInviteCode() == null ? "공개" : "비공개"%></td>
				<td><%=escapeHtml(unit.getCreatedAt())%></td>
				<td><%=unit.getCreatorUserId()%></td>
			</tr>
		</table>

		<%
		if (errorMessage != null) {
		%>
		<div class="text-set-1 red">
			<span class="title"> 오류 </span> <span class="description">

				<p><%=escapeHtml(errorMessage)%></p>

			</span>
		</div>

		<%
		}
		%>

		<%
		if (isMember) {
		%>

		<div class="text-set-1 blue">
			<span class="title"> 알림 </span> <span class="description">
				<p>
					이 Unit에 참여 중입니다.<%=isAdmin ? " 관리자 권한이 있습니다." : ""%></p>

			</span>
		</div>

		<div class="text-set-1">
			<span class="title"> 서비스 메뉴 </span> <span class="description">
				<p>어떤 작업을 수행하시겠어요?</p> <span class="button blue"><a
					href="<%=request.getContextPath()%>/unit/members?unitId=<%=unit.getUnitID()%>">회원
						목록 보기</a></span> <span class="button blue"><a
					href="<%=request.getContextPath()%>/resource/list?unitId=<%=unit.getUnitID()%>">자원
						목록 보기</a></span> <span class="button blue"><a
					href="<%=request.getContextPath()%>/notice/list?unitId=<%=unit.getUnitID()%>">공지사항
						보기</a></span> <span class="button blue"><a
					href="<%=request.getContextPath()%>/loan/mystatus?unitId=<%=unit.getUnitID()%>">내
						예약·대여 현황 및 이력</a></span> <span class="button blue"><a
					href="<%=request.getContextPath()%>/penalty/status?unitId=<%=unit.getUnitID()%>">내
						벌점 조회</a></span>


			</span>
		</div>

		<%
		if (isAdmin) {
		%>


		<div class="text-set-1">
			<span class="title"> 관리자 도구 </span> <span class="description">
				<p>벌점 부여와 이용 제한 설정·해제는 회원 목록에서 대상을 선택하세요.</p> <span
				class="button red"><a
					href="<%=request.getContextPath()%>/penalty/admin/list?unitId=<%=unit.getUnitID()%>">유닛
						벌점 관리</a></span>
				<a class="button red" href="<%=request.getContextPath()%>/unit/members?unitId=<%=unit.getUnitID()%>">이용 제한 관리 (회원 선택)</a>
				<form method="post"
					action="<%=request.getContextPath()%>/unit/delete">
					<input type="hidden" name="unitId" value="<%=unit.getUnitID()%>">
					<button type="submit" class="button red">유닛 삭제</button>
				</form>
			</span>
		</div>


		<%
		}
		%>
		<%
		} else if (!"ACTIVE".equals(unit.getUnitStatus())) {
		%>

		<div class="text-set-1 red">
			<span class="title">유닛에 가입 </span> <span class="description">
				<p>현재 상태에서는 이 Unit에 참여할 수 없습니다.</p>
			</span>
		</div>

		<%
		} else {
		%>

		<div class="text-set-1 green">
			<span class="title">유닛에 가입 </span> <span class="description">


				<p>이 Unit에 참여하지 않았습니다. 기본 정보만 조회할 수 있습니다.</p>
				<form method="post"
					action="<%=request.getContextPath()%>/unit/join">
					<input type="hidden" name="unitId" value="<%=unit.getUnitID()%>">
					<%
					if (unit.getInviteCode() != null) {
					%>
					<p>
						<label for="inviteCode">초대코드</label> <input class="input"
							type="text" id="inviteCode" name="inviteCode" required>
					</p>
					<%
					}
					%>
					<button class="button green right" type="submit">Unit 참여</button>
				</form>

			</span>
		</div>

		<%
		}
		%>


	</div>
</body>

</html>
