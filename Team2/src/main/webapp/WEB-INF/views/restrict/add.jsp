<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>

<html>
<head>
<meta charset="UTF-8">
<title>이용 제한 설정 - Team2</title>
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

		<div class="text-set-1 red">
			<span class="title"> 제한 부여 </span> <span class="description">

				내 <%=request.getAttribute("membershipId")%>번(<%=request.getAttribute("dstName")%>님)에게
				제한을 적용합니다.

			</span>
		</div>



		<form
			action="${pageContext.request.contextPath }/penalty/admin/restrict"
			method="POST">
			<input type="hidden" id="unitId" name="unitId"
				value="<%=request.getAttribute("unitId")%>">


			<div class="text-set-1">
				<span class="title"> 제한 부여 대상 </span> <span class="description">
					부여할 대상을 입력하십시오.<br> <input type="number" id="membershipId"
					class="input" name="membershipId" required
					value="<%=request.getAttribute("membershipId")%>" readonly>
				</span>
			</div>
			<div class="text-set-1">
				<span class="title"> 기한 </span> <span class="description">
					언제까지 이 제한을 적용할지 입력합니다.<br> <input type="datetime-local"
					class="input" id="date" name="date" required value="1">
				</span>
			</div>
			<div class="text-set-1">
				<span class="title"> 사유 </span> <span class="description">
					사유를 입력합니다.<br> <textarea type="number" class="input"
						id="reason" name="reason" rows="5" required
						placeholder="사유를 입력하십시요."></textarea>

				</span>
			</div>



			<div class="text-set-1 red">
				<span class="title"> 제한 적용 </span> <span class="description">

					입력하신 정보로 제한을 적용하시겠습니까? <br>
					<button class="button red right" type="submit">등록</button>

				</span>
			</div>


		</form>
	</div>
</body>

</html>

