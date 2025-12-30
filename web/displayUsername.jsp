<%-- 
    Document   : displayUsername
    Created on : Aug 15, 2025, 5:04:40 PM
    Author     : Dell
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>JSP Page</title>
    </head>
    <body>
        
        <%
          String username =(String) session.getAttribute("username");
        %>    
        <h1>Hello <%= username%>!</h1>
    </body>
</html>
