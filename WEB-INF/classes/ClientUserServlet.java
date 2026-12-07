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

public class ClientUserServlet extends HttpServlet {

    // process post requests from clients
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
                          throws ServletException, IOException {

        // check user access
        if (!"client".equals(request.getSession().getAttribute("user"))) {
            response.sendRedirect("authentication.html");
            return;
        }

        String sqlStatement = request.getParameter("sqlStatement");
        String message = "";

        try {
            // load client properties
            Properties properties = new Properties();
            FileInputStream filein = new FileInputStream(
                getServletContext().getRealPath("/WEB-INF/conf/client.properties"));

            properties.load(filein);
            filein.close();

            // connect to the database
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/project4", properties);

            Statement statement = connection.createStatement();

            // execute the SQL command
            if (sqlStatement.trim().toLowerCase().startsWith("select")) {
                ResultSet resultSet = statement.executeQuery(sqlStatement);

                message = SQLFormatter.getHtmlRows(resultSet);

                resultSet.close();
            }
            else {
                int rowsAffected = statement.executeUpdate(sqlStatement);

                message = "<tr><td>Rows affected: " + rowsAffected + "</td></tr>";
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
            getServletContext().getRequestDispatcher("/clientHome.jsp");

        dispatcher.forward(request, response);
    }
}