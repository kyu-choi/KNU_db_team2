<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="Team2.DTO.DUnitDTO" %>
<%!
    private String escapeHtml(Object value) {
        if (value == null) {
            return "";
        }
        return value.toString()
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
%>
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
    <title>Unit 상세 - Team2</title>
</head>
<body>
    <h1><%= escapeHtml(unit.getName()) %></h1>
    <p><%= escapeHtml(unit.getDescription()) %></p>
    <dl>
        <dt>Unit ID</dt>
        <dd><%= unit.getUnitID() %></dd>
        <dt>상태</dt>
        <dd><%= escapeHtml(unit.getUnitStatus()) %></dd>
        <dt>공개 여부</dt>
        <dd><%= unit.getInviteCode() == null ? "공개" : "비공개" %></dd>
        <dt>생성 시각</dt>
        <dd><%= escapeHtml(unit.getCreatedAt()) %></dd>
        <dt>생성자 사용자 ID</dt>
        <dd><%= unit.getCreatorUserId() %></dd>
    </dl>

    <% if (errorMessage != null) { %>
        <p><%= escapeHtml(errorMessage) %></p>
    <% } %>

    <% if (isMember) { %>
        <p>이 Unit에 참여 중입니다.<%= isAdmin ? " 관리자 권한이 있습니다." : "" %></p>
        <p><a href="<%= request.getContextPath() %>/unit/members?unitId=<%= unit.getUnitID() %>">회원 목록 보기</a></p>
        <p><a href="<%= request.getContextPath() %>/resource/list?unitId=<%= unit.getUnitID() %>">Resource 목록 보기</a></p>
        <p><a href="<%= request.getContextPath() %>/notice/list?unitId=<%= unit.getUnitID() %>">공지사항 보기</a></p>
        <p><a href="<%= request.getContextPath() %>/loan/mystatus?unitId=<%= unit.getUnitID() %>">내 예약·대여 현황 및 이력</a></p>
        <p><a href="<%= request.getContextPath() %>/penalty/status?unitId=<%= unit.getUnitID() %>">내 벌점 조회</a></p>
        <% if (isAdmin) { %>
            <p><a href="<%= request.getContextPath() %>/penalty/admin/list?unitId=<%= unit.getUnitID() %>">Unit 벌점 관리</a></p>
            <p>벌점 부여와 이용 제한 설정·해제는 회원 목록에서 대상을 선택하세요.</p>
            <form method="post" action="<%= request.getContextPath() %>/unit/delete">
                <input type="hidden" name="unitId" value="<%= unit.getUnitID() %>">
                <button type="submit">Unit 삭제</button>
            </form>
        <% } %>
    <% } else if (!"ACTIVE".equals(unit.getUnitStatus())) { %>
        <p>현재 상태에서는 이 Unit에 참여할 수 없습니다.</p>
    <% } else { %>
        <p>이 Unit에 참여하지 않았습니다. 기본 정보만 조회할 수 있습니다.</p>
        <form method="post" action="<%= request.getContextPath() %>/unit/join">
            <input type="hidden" name="unitId" value="<%= unit.getUnitID() %>">
            <% if (unit.getInviteCode() != null) { %>
                <p>
                    <label for="inviteCode">초대코드</label>
                    <input type="text" id="inviteCode" name="inviteCode" required>
                </p>
            <% } %>
            <button type="submit">Unit 참여</button>
        </form>
    <% } %>

    <p><a href="<%= request.getContextPath() %>/unit/list">목록으로 돌아가기</a></p>
</body>
</html>
