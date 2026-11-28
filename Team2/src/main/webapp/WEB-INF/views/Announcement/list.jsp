<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List,Team2.DTO.DNoticeDTO" %>
<%!
    private String escapeHtml(Object value) {
        if (value == null) return "";
        return value.toString().replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }
%>
<%
    Long unitId = (Long) request.getAttribute("unitId");
    List<DNoticeDTO> notices = (List<DNoticeDTO>) request.getAttribute("notices");
    boolean isAdmin = Boolean.TRUE.equals(request.getAttribute("isAdmin"));
    String errorMessage = (String) request.getAttribute("errorMessage");
%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>공지사항 - Team2</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/global.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/button.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/table.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/textset.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/input.css">
</head>
<body>
<main class="parent">
    <h1>공지사항</h1>
    <% if (errorMessage != null) { %>
        <p class="message-error"><%= escapeHtml(errorMessage) %></p>
    <% } %>
    <% if (isAdmin) { %>
        <a class="button blue" href="<%= request.getContextPath() %>/notice/create?unitId=<%= unitId %>">공지사항 등록</a>
    <% } %>
    <% if (notices == null || notices.isEmpty()) { %>
        <p>등록된 공지사항이 없습니다.</p>
    <% } else { %>
        <% for (DNoticeDTO notice : notices) { %>
            <article class="box-set-1">
                <h2><%= escapeHtml(notice.getTitle()) %></h2>
                <p style="white-space: pre-wrap"><%= escapeHtml(notice.getContent()) %></p>
                <p>작성자 멤버십 ID: <%= notice.getMembershipId() %></p>
                <p>작성일: <%= escapeHtml(notice.getCreatedAt()) %></p>
                <% if (notice.getUpdatedAt() != null) { %>
                    <p>수정일: <%= escapeHtml(notice.getUpdatedAt()) %></p>
                <% } %>
                <% if (isAdmin) { %>
                    <form method="post" action="<%= request.getContextPath() %>/notice/delete">
                        <input type="hidden" name="unitId" value="<%= unitId %>">
                        <input type="hidden" name="noticeId" value="<%= notice.getNoticeId() %>">
                        <button class="button red" type="submit">삭제</button>
                    </form>
                <% } %>
            </article>
        <% } %>
    <% } %>
    <p><a href="<%= request.getContextPath() %>/unit/detail?unitId=<%= unitId %>">Unit 상세로 돌아가기</a></p>
</main>
</body>
</html>
