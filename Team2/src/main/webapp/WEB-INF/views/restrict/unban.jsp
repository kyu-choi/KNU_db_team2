<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>

<html>
<head>
<meta charset="UTF-8">
<title>이용 제한 해제 - Team2</title>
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
		<p><a class="button blue" href="${pageContext.request.contextPath}/unit/members?unitId=${requestScope.unitId}">회원 목록으로 돌아가기</a></p>


		<div class="text-set-1">
			<span class="title"> 유닛 (${unitId}) 관리자 메뉴 </span> <span
				class="description"> 관리자 메뉴입니다. </span>
		</div>

		<div class="text-set-1 green">
			<span class="title"> 제한 해제 </span> <span class="description">


				유닛 ID <%=request.getAttribute("unitId")%> 내 <%=request.getAttribute("membershipId")%>번(<%=request.getAttribute("dstName")%>님)의
				제한을 해제합니다.

			</span>
		</div>



		<form action="${pageContext.request.contextPath }/penalty/admin/unban"
			method="POST">
			<input type="hidden" id="unitId" name="unitId"
				value="<%=request.getAttribute("unitId")%>">


			<div class="text-set-1">
				<span class="title"> 해제 대상 </span> <span class="description">
					해제할 대상을 입력하십시오.<br> <input class="input" type="number"
					id="membershipId" name="membershipId" required
					value="<%=request.getAttribute("membershipId")%>" readonly>

				</span>
			</div>



			<div class="text-set-1 green">
				<span class="title"> 제한 해제 </span> <span class="description">

					입력하신 정보로 제한을 해제하시겠습니까? <br>
					<button class="button red right" type="submit">등록</button>

				</span>
			</div>


		</form>
	</div>
</body>

</html>

