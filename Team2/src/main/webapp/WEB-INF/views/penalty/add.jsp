<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>

<html>
<head>
<meta charset="UTF-8">
<title>벌점 부여 - Team2</title>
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
			<span class="title"> 페널티 부여 </span> <span class="description">

				유닛 ID <%=request.getAttribute("unitId")%> 내 <%=request.getAttribute("membershipId")%>번(<%=request.getAttribute("dstName")%>님)에게
				페널티를 부여하기 위한 상세 정보를 입력하십시요.

			</span>
		</div>



		<form action="${pageContext.request.contextPath }/penalty/admin/add"
			method="POST">
			<input type="hidden" id="unitId" name="unitId"
				value="<%=request.getAttribute("unitId")%>">


			<div class="text-set-1">
				<span class="title"> 벌점 부여 대상 </span> <span class="description">
					벌점을 부여받는 사용자 고유 번호를 입력하십시오.<br> <input type="number"
					class="input" id="membershipId" name="membershipId" required
					value="<%=request.getAttribute("membershipId")%>" readonly>
				</span>
			</div>
			<div class="text-set-1">
				<span class="title"> 관련 대여 ID </span> <span class="description">
					관련 대여 고유 번호가 있는 경우 입력하십시오. 없는 경우 기본 값으로 유지합니다.<br> <input
					type="number" class="input" id="loanId" name="loanId" required
					value="-1">
				</span>
			</div>

			<div class="text-set-1">
				<span class="title"> 벌점 </span> <span class="description">
					부여할 벌점을 입력하십시오.<br> <input type="number" class="input"
					id="score" name="score" required value="1">
				</span>
			</div>


			<div class="text-set-1">
				<span class="title"> 사유 입력 </span> <span class="description">
					사유를 입력하십시오.<br> <textarea type="number" class="input"
						id="reason" name="reason" rows="5" required placeholder="사유"></textarea>
				</span>
			</div>


			<div class="text-set-1 green">
				<span class="title"> 페널티 부여 </span> <span class="description">

					등록 버튼을 누르면 사용자 페널티 기록을 영구적으로 등록합니다. 이 작업은 영구적으로 기록되고 되돌릴 수 없습니다. <br>
					<button class="button green right" type="submit">등록</button>

				</span>
			</div>


		</form>
	</div>
</body>

</html>






</body>
</html>
