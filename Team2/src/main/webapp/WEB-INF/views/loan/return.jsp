<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>


<html>
<head>
<meta charset="UTF-8">
<title>반납 등록 - Team2</title>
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
			<span class="title"> 유닛 (${unitId}) 예약 서비스 </span> <span
				class="description"> 이 유닛의 자원 예약 목록으로 이동하려면 <span
				class="button"> <a
					href='${pageContext.request.contextPath}/loan/list?unitId=${unitId}'>
						예약 목록</a>
			</span> 로 이동합니다.
			</span>
		</div>

		<div class="text-set-1 green">
			<span class="title"> 대여 ${loanId } 건 반납 </span> <span
				class="description"> 대여하신 자원에 대해 반납을 수행합니다. </span>
		</div>

		<form action="${pageContext.request.contextPath }/loan/return"
			method="POST" enctype="multipart/form-data">

			<input type="hidden" id="unitId" name="unitId"
				value="<%=request.getAttribute("unitId")%>">


			<div class="text-set-1">
				<span class="title"> 대여 번호 </span> <span class="description">
					대여 번호를 입력하십시오.<br> <input type="number" class="input"
					id="loanId" name="loanId" required
					value="<%=request.getAttribute("loanId")%>" readonly>
				</span>
			</div>
			<div class="text-set-1">
				<span class="title"> 반납 사진 </span> <span class="description">
					반납 사진을 선택하십시오.<br> <input class="input" type="file"
					name="file" accept=".jpg,.jpeg,.png">

				</span>
			</div>
			<div class="text-set-1">
				<span class="title"> 비고 </span> <span class="description">
					관리자에게 언급할 메시지를 입력하십시오.<br> <textarea class="input"
						id="description" name="description" rows="5" required
						placeholder="메시지를 입력하십시요."></textarea>

				</span>
			</div>


			<div class="text-set-1 green">
				<span class="title"> 반납 </span> <span class="description">

					입력하신 정보로 반납을 수행하시겠습니까? <br>
					<button class="button green right" type="submit">등록</button>

				</span>
			</div>


		</form>

	</div>
</body>

</html>




