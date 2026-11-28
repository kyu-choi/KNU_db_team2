<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="Team2.DTO.DMembershipDTO" %>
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
    List<DMembershipDTO> memberships = (List<DMembershipDTO>) request.getAttribute("memberships");
    Map<Long, String> memberNames = (Map<Long, String>) request.getAttribute("memberNames");
    Long currentUserId = (Long) request.getAttribute("currentUserId");
    boolean isAdmin = Boolean.TRUE.equals(request.getAttribute("isAdmin"));
    String errorMessage = (String) request.getAttribute("errorMessage");
%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>유닛 회원 관리 - Team2</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/global.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/button.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/table.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/textset.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/input.css">
</head>
<body>
<main class="parent">
    <h1><%= escapeHtml(unit.getName()) %> 회원 목록</h1>
    <% if (isAdmin) { %>
        <p>이용 제한 관리: 아래 회원의 이용 제한 설정 또는 해제 버튼을 선택하세요. 회원 상태는 멤버십 상태입니다.</p>
    <% } %>

    <% if (errorMessage != null) { %>
        <p class="message-error"><%= escapeHtml(errorMessage) %></p>
    <% } %>

    <% if (memberships == null || memberships.isEmpty()) { %>
        <p>ACTIVE 회원이 없습니다.</p>
    <% } else { %>
        <table>
            <thead>
                <tr>
                    <th>Membership ID</th>
                    <th>사용자 ID</th>
                    <th>이름</th>
                    <th>역할</th>
                    <th>상태</th>
                    <th>작업</th>
                </tr>
            </thead>
            <tbody>
            <% for (DMembershipDTO membership : memberships) { %>
                <tr>
                    <td><%= membership.getMembershipId() %></td>
                    <td><%= membership.getUserId() %></td>
                    <td><%= escapeHtml(memberNames.get(Long.valueOf(membership.getUserId()))) %></td>
                    <td><%= escapeHtml(membership.getMemberRole()) %></td>
                    <td><%= escapeHtml(membership.getMemberStatus()) %></td>
                    <td>
                    <% if (membership.getUserId() == currentUserId.longValue()) { %>
                        <form method="post" action="<%= request.getContextPath() %>/unit/leave">
                            <input type="hidden" name="unitId" value="<%= unit.getUnitID() %>">
                            <button class="button red" type="submit">탈퇴</button>
                        </form>
                    <% } else if (isAdmin && "MEMBER".equals(membership.getMemberRole())) { %>
                        <form method="post" action="<%= request.getContextPath() %>/unit/kick">
                            <input type="hidden" name="unitId" value="<%= unit.getUnitID() %>">
                            <input type="hidden" name="targetUserId" value="<%= membership.getUserId() %>">
                            <button class="button red" type="submit">강퇴</button>
                        </form>
                    <% } %>
                    <% if (isAdmin) { %>
                        <a href="<%= request.getContextPath() %>/penalty/admin/add?unitId=<%= unit.getUnitID() %>&amp;membershipId=<%= membership.getMembershipId() %>">벌점 부여</a>
                        <a class="button red" href="<%= request.getContextPath() %>/penalty/admin/restrict?unitId=<%= unit.getUnitID() %>&amp;membershipId=<%= membership.getMembershipId() %>">이용 제한 설정</a>
                        <a class="button blue" href="<%= request.getContextPath() %>/penalty/admin/unban?unitId=<%= unit.getUnitID() %>&amp;membershipId=<%= membership.getMembershipId() %>">이용 제한 해제</a>
                    <% } %>
                    </td>
                </tr>
            <% } %>
            </tbody>
        </table>
    <% } %>

    <p><a href="<%= request.getContextPath() %>/unit/detail?unitId=<%= unit.getUnitID() %>">Unit 상세로 돌아가기</a></p>
</main>
</body>
</html>
