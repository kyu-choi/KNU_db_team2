<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>로그인 - Team2</title>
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
		<%
		String smsg = (String) request.getAttribute("successMessage");
		if (smsg != null && !smsg.isEmpty()) {
		%>
		<div class="text-set-1 green">
			<span class="title"> 성공 </span> <span class="description">

				<p>${successMessage}</p>

			</span>
		</div>

		<%
		}
		%>

		<div class="text-set-1 green">
			<span class="title"> 로그인 </span> <span class="description"> 대여
				데이터베이스에 로그인하고 다양한 서비스를 이용해보세요. </span>
		</div>

		<div class="text-set-1">
			<span class="title"> 사용자 고유 번호 입력 </span> <span class="description">

				회원가입시 발급받은 사용자 고유 번호를 입력하십시오. 이 시스템은 데이터베이스 과제 제출물로, 비밀번호 기능은
				생략되었습니다. </span>
		</div>


		<div class="text-set-1">
			<span class="description">

				<form method="post"
					action="${pageContext.request.contextPath}/account/login">
					<label for="userId">사용자 ID</label> <input class="input" id="userId"
						name="userId" type="number" min="1" required autofocus>
					<button class="button right" type="submit">로그인</button>
				</form>


			</span>
		</div>


		<div class="text-set-1 blue">
			<span class="title"> 아직도 계정이 없으십니까? </span> <span class="description">

				대여 서비스를 무료로 가입하려면 <a
				href="${pageContext.request.contextPath}/account/register"><span
					class="button blue">여기</span></a>에서 가입하세요.
			</span>
		</div>





	</div>
</body>
</html>





