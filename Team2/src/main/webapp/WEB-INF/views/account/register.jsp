<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<title>회원가입 - Team2</title>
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
			<span class="title"> 회원 가입 </span> <span class="description">

				대여 데이터베이스에 가입합니다. </span>
		</div>


		<div class="text-set-1">
			<div class="title">
				<label for="name">이름 입력</label>
			</div>

			<span class="description"> 계정 가입에 사용할 이름을 입력하십시오.

				<form method="post"
					action="${pageContext.request.contextPath}/account/register">

					<label for="name">입력</label> <input class="input" id="name"
						name="name" type="text" required autofocus>
					<button class="button right" type="submit">가입</button>
				</form>

			</span>
		</div>



		<div class="text-set-1 red">
			<span class="title"> 이미 계정이 있으십니까? </span> <span class="description">

				이미 계정이 있으시면 <a
				href="${pageContext.request.contextPath}/account/login"><span
					class="button red">여기</span></a>에서 로그인하십시요.
			</span>
		</div>




	</div>
</body>
</html>
