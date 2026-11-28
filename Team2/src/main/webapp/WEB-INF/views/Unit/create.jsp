<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>


<html>
<head>
<meta charset="UTF-8">
<title>유닛 생성 - Team2</title>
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
			<span class="title"> 유닛 서비스 </span> <span class="description">
				유닛의 목록으로 이동하려면 <span class="button"> <a
					href="<%=request.getContextPath()%>/unit/list"> 목록</a>
			</span> 로 이동합니다.
			</span>
		</div>

		<%
		String emsg = (String) request.getAttribute("errorMessage");
		if (emsg != null && !emsg.isEmpty()) {
		%>

		<div class="text-set-1 red">
			<span class="title"> 오류 </span> <span class="description">

				<p>${errorMessage}</p>

			</span>
		</div>

		<%
		}
		%>


		<div class="text-set-1 green">
			<span class="title"> 유닛 생성 </span> <span class="description">
				유닛을 생성하는 경우 유닛 관리 방침을 준수해야 합니다. </span>
		</div>

		<form method="post"
			action="${pageContext.request.contextPath}/unit/create">

			<div class="text-set-1">
				<span class="title"> 유닛 이름 </span> <span class="description">
					생성할 유닛 이름을 입력하십시오.<br> <input class="input" id="name"
					name="name" type="text" required autofocus>
				</span>
			</div>
			<div class="text-set-1">
				<span class="title"> 유닛 설명 </span> <span class="description">
					생성할 유닛 설명을 입력하십시오.<br>
				<textarea class="input" id="description" class="input" name="description" rows="4"></textarea>
				</span>
			</div>
			<div class="text-set-1">
				<span class="title"> 공개 여부 설정 </span> <span class="description">

					이 유닛을 공개로 할 것인지, 비 공개로 할 것인지 선택하십시오.<br>
					<fieldset>
						<legend>공개 설정</legend>
						<label> <input type="radio" name="visibility"
							value="PUBLIC" checked> 공개
						</label> <label> <input type="radio" name="visibility"
							value="PRIVATE"> 비공개
						</label>
					</fieldset>
				</span>
			</div>
			<div class="text-set-1">
				<span class="title"> 비공개 초대코드 </span> <span class="description">
					비공개 초대코드를 입력하십시오.<br> <input class="input" id="inviteCode" name="inviteCode"
					type="text">
				</span>
			</div>

			<div class="text-set-1 green">
				<span class="title"> 유닛 생성</span> <span class="description">
					유닛을 생성하는 경우 유닛 관리자 방침에 동의하는 것으로 간주됩니다.<br>
					<button class="button green" type="submit">생성</button>
				</span>
			</div>
		</form>


	</div>

</body>

</html>
