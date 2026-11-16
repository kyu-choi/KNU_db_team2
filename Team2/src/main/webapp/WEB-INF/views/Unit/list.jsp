<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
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
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>Unit 목록 - Team2</title>
</head>
<body>
    <h1>Unit 목록</h1>
    <form method="post" action="<%= request.getContextPath() %>/account/logout">
        <button type="submit">로그아웃</button>
    </form>

    <%
        List<DUnitDTO> units = (List<DUnitDTO>) request.getAttribute("units");
        if (units == null || units.isEmpty()) {
    %>
        <p>등록된 Unit이 없습니다.</p>
    <%
        } else {
            for (DUnitDTO unit : units) {
    %>
        <section>
            <h2>
                <a href="<%= request.getContextPath() %>/unit/detail?unitId=<%= unit.getUnitID() %>">
                    <%= escapeHtml(unit.getName()) %>
                </a>
            </h2>
            <p><%= escapeHtml(unit.getDescription()) %></p>
            <p>상태: <%= escapeHtml(unit.getUnitStatus()) %></p>
        </section>
    <%
            }
        }
    %>
</body>
</html>
