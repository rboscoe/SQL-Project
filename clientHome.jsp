<%
    if (!"client".equals(session.getAttribute("user"))) {
        response.sendRedirect("authentication.html");
        return;
    }
        
    String sqlStatement = (String) session.getAttribute("sqlStatement");
    if (sqlStatement == null) sqlStatement = "select * from suppliers";

    String message = (String) session.getAttribute("message");
    if (message == null) message = " ";
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>CNT 4714 Fall 2026 - Project 4 Enterprise System - Client</title>

    <style>
        body {
            background-color: black;
            color: white;
            font-family: Arial;
            text-align: center;
            margin: 25px;
        }

        h1 {
            color: red;
        }

        h2 {
            color: cyan;
        }

        textarea {
            background-color: darkblue;
            color: white;
            width: 70%;
            height: 225px;
            margin: 15px;
            padding: 10px;
            font-size: 16px;
        }

        input {
            background-color: rgb(71, 67, 7);
            font-weight: bold;
            margin: 5px;
            padding: 6px 12px;
        }

        table {
            margin: auto;
            border-collapse: collapse;
            color: black;
        }

        th {
            background-color: red;
        }

        td {
            background-color: lightgray;
        }

        th, td {
            border: 1px solid black;
            padding: 5px 10px;
        }
    </style>

    <script>
        function resetForm() {
            document.getElementById("sqlStatement").value = "";
        }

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
        You are connected to the Project 4 Enterprise System database as a
        <span style="color: red;">client-level</span> user.
        <br>
        Please enter any SQL query or update command in the box below.
    </p>

    <form action="ClientUserApp" method="post">

        <textarea name="sqlStatement" id="sqlStatement"><%=sqlStatement%></textarea>

        <br>

        <input type="submit" value="Execute Command" style="color: lime;">
        <input type="button" value="Reset Form" onclick="resetForm()" style="color: red;">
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