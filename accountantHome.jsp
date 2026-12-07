<%
    if (!"theaccountant".equals(session.getAttribute("user"))) {
        response.sendRedirect("authentication.html");
        return;
    }
    
    String operation = (String) session.getAttribute("operation");
    if (operation == null) operation = "";
    String message = (String) session.getAttribute("message");
    if (message == null) message = " ";
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>CNT 4714 Fall 2026 - Project 4 Enterprise System - Accountant</title>
    <style>
        body {background-color: black; color: white; font-family: Arial; text-align: center; margin: 25px;}
        h1 {color: cyan;}
        h2 {color: lime;}
        form {background-color: gray; color: black; padding: 15px; margin: 25px auto; width: 90%;}
        form p {text-align: left; margin: 20px;}
        label {color: darkblue;}
        input[type="submit"], input[type="button"] {background-color: rgb(71, 67, 7); font-weight: bold; margin: 5px; padding: 6px 12px;}
        table {margin: auto; border-collapse: collapse; color: black;}
        th {background-color: red;}
        td {background-color: lightgray;}
        th, td {border: 1px solid black; padding: 5px 10px;}
    </style>
    <script>
        function clearResults() {
            document.getElementById("results").innerHTML = "";
        }
    </script>
</head>
<body>
    <h1>Welcome to the Fall 2026 Project 4 Enterprise System</h1>
    <h2>A Servlet/JSP-based Multi-tiered Enterprise Application Using A Tomcat Container</h2>
    <hr>
    <p>
        You are connected to the Project 4 Enterprise System database as an
        <span style="color: cyan;">accountant-level</span> user.
        <br>
        Please select the operation you would like to perform from the list below.
    </p>
    <form action="AccountantUserApp" method="post">
        <p>
            <input type="radio" name="operation" value="1" id="operation1" <%=operation.equals("1") ? "checked" : ""%>>
            <label for="operation1">Get The Maximum Status Value Of All Suppliers</label>
            (Returns a maximum value)
        </p>
        <p>
            <input type="radio" name="operation" value="2" id="operation2" <%=operation.equals("2") ? "checked" : ""%>>
            <label for="operation2">Get The Total Weight Of All Parts</label>
            (Returns a sum)
        </p>
        <p>
            <input type="radio" name="operation" value="3" id="operation3" <%=operation.equals("3") ? "checked" : ""%>>
            <label for="operation3">Get The Total Number of Shipments</label>
            (Returns the current number of shipments in total)
        </p>
        <p>
            <input type="radio" name="operation" value="4" id="operation4" <%=operation.equals("4") ? "checked" : ""%>>
            <label for="operation4">Get The Name And Number Of Workers Of The Job With The Most Workers</label>
            (Returns two values)
        </p>
        <p>
            <input type="radio" name="operation" value="5" id="operation5" <%=operation.equals("5") ? "checked" : ""%>>
            <label for="operation5">List The Name And Status Of Every Supplier</label>
            (Returns a list of supplier names with their current status)
        </p>
        <input type="submit" value="Execute Command" style="color: lime;">
        <input type="button" value="Clear Results" onclick="clearResults()" style="color: yellow;">
    </form>
    <p>All execution results will appear below this line.</p>
    <hr>
    <p><b>Execution Results:</b></p>
    <div id="results">
        <table>
            <%=message%>
        </table>
    </div>
</body>
</html>