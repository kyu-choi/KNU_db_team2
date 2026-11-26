<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="Team2.DTO.DResourceDTO" %>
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
    Long unitId = (Long) request.getAttribute("unitId");
    List<DResourceDTO> resources = (List<DResourceDTO>) request.getAttribute("resources");
    boolean isAdmin = Boolean.TRUE.equals(request.getAttribute("isAdmin"));
    String errorMessage = (String) request.getAttribute("errorMessage");
%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>Resource 목록 - Team2</title>
</head>
<body>
    <h1>Resource 목록</h1>

    <% if (errorMessage != null) { %>
        <p><%= escapeHtml(errorMessage) %></p>
    <% } %>

    <% if (isAdmin) { %>
        <p><a href="<%= request.getContextPath() %>/resource/create?unitId=<%= unitId %>">Resource 등록</a></p>
    <% } %>

    <% if (resources == null || resources.isEmpty()) { %>
        <p>등록된 Resource가 없습니다.</p>
    <% } else { %>
        <table border="1">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>이름</th>
                    <th>종류</th>
                    <th>위치</th>
                    <th>설명</th>
                    <th>상태</th>
                    <% if (isAdmin) { %><th>관리</th><% } %>
                </tr>
            </thead>
            <tbody>
            <% for (DResourceDTO resource : resources) { %>
                <tr>
                    <td><%= resource.getResourceId() %></td>
                    <td><%= escapeHtml(resource.getName()) %></td>
                    <td><%= escapeHtml(resource.getResourceType()) %></td>
                    <td><%= escapeHtml(resource.getLocation()) %></td>
                    <td><%= escapeHtml(resource.getDescription()) %></td>
                    <td><%= escapeHtml(resource.getResourceStatus()) %></td>
                    <% if (isAdmin) { %>
                        <td>
                            <form method="post" action="<%= request.getContextPath() %>/resource/delete">
                                <input type="hidden" name="unitId" value="<%= unitId %>">
                                <input type="hidden" name="resourceId" value="<%= resource.getResourceId() %>">
                                <button type="submit">삭제</button>
                            </form>
                        </td>
                    <% } %>
                </tr>
            <% } %>
            </tbody>
        </table>
    <% } %>

    <p><a href="<%= request.getContextPath() %>/loan/list?unitId=<%= unitId %>">예약 가능한 자원 보기</a></p>
    <p><a href="<%= request.getContextPath() %>/unit/detail?unitId=<%= unitId %>">Unit 상세로 돌아가기</a></p>
</body>
</html>
