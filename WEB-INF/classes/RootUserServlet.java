/*
Name: Ryan Boscoe
Course: CNT 4714 - Fall 2026 - Project Four
Assignment title: A Three-Tier Distributed Web-Based Application
Date: Friday December 4, 2026
*/

import java.io.*;
import java.sql.*;
import java.util.Properties;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class RootUserServlet extends HttpServlet {

    // process post requests from root users
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
                          throws ServletException, IOException {

        // check user access
        if (!"root".equals(request.getSession().getAttribute("user"))) {
            response.sendRedirect("authentication.html");
            return;
        }

        String sqlStatement = request.getParameter("sqlStatement");
        String message = "";

        try {
            // load root properties
            Properties properties = new Properties();
            FileInputStream filein = new FileInputStream(
                getServletContext().getRealPath("/WEB-INF/conf/root.properties"));

            properties.load(filein);
            filein.close();

            // connect to the database
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/project4", properties);

            Statement statement = connection.createStatement();

            statement.executeUpdate("set sql_safe_updates = 0");

            String command = sqlStatement.trim().toLowerCase();
            command = command.replaceAll("\\s+", " ");

            // execute the SQL command
            if (command.startsWith("select")) {
                ResultSet resultSet = statement.executeQuery(sqlStatement);

                message = SQLFormatter.getHtmlRows(resultSet);

                resultSet.close();
            }
            else {
                int rowsAffected = statement.executeUpdate(sqlStatement);

                message = "<tr><td style='background-color: lime;'>"
                        + "The statement executed successfully.<br>"
                        + rowsAffected + " row(s) affected.<br>";

                // check if the business logic is triggered
                if (rowsAffected > 0 &&
                    (command.startsWith("insert into shipments") ||
                     command.startsWith("update shipments") ||
                     command.startsWith("replace into shipments"))) {

                    int suppliersAffected = statement.executeUpdate(
                        "update suppliers set status = status + 5 "
                        + "where snum in (select snum from shipments "
                        + "where quantity >= 100)");

                    message += "Business Logic Detected! - Updating Supplier Status<br>"
                            + "Business Logic updated " + suppliersAffected
                            + " supplier status marks.";
                }
                else {
                    message = "<tr><td style='background-color: lime;'>"
                            + "The statement executed successfully. A total of "
                            + rowsAffected + " row(s) were updated.<br>"
                            + "Business Logic Not Triggered!";
                }

                message += "</td></tr>";
            }

            statement.close();
            connection.close();
        }
        catch (SQLException e) {
            message = "<tr><td style='background-color: red;'>"
                    + "Error executing the SQL statement:<br>"
                    + e.getMessage() + "</td></tr>";
        }
        catch (ClassNotFoundException e) {
            message = "<tr><td style='background-color: red;'>"
                    + "Error executing the SQL statement:<br>"
                    + e.getMessage() + "</td></tr>";
        }

        // save the SQL command and results
        HttpSession session = request.getSession();
        session.setAttribute("message", message);
        session.setAttribute("sqlStatement", sqlStatement);

        // return the results to the JSP page
        RequestDispatcher dispatcher =
            getServletContext().getRequestDispatcher("/rootHome.jsp");

        dispatcher.forward(request, response);
    }
}