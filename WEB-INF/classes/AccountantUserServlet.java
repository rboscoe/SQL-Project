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

public class AccountantUserServlet extends HttpServlet {

    // process post requests from accountant users
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
                          throws ServletException, IOException {

        // check user access
        if (!"theaccountant".equals(request.getSession().getAttribute("user"))) {
            response.sendRedirect("authentication.html");
            return;
        }

        String operation = request.getParameter("operation");
        String message = "";
        String command = "";

        // select the stored procedure
        if (operation != null) {
            int selection = Integer.parseInt(operation);

            if (selection == 1) {
                command = "{call Get_The_Maximum_Status_Of_All_Suppliers()}";
            }
            else if (selection == 2) {
                command = "{call Get_The_Sum_Of_All_Parts_Weights()}";
            }
            else if (selection == 3) {
                command = "{call Get_The_Total_Number_Of_Shipments()}";
            }
            else if (selection == 4) {
                command = "{call Get_The_Name_Of_The_Job_With_The_Most_Workers()}";
            }
            else if (selection == 5) {
                command = "{call List_The_Name_And_Status_Of_All_Suppliers()}";
            }
        }

        try {
            // load accountant properties
            Properties properties = new Properties();
            FileInputStream filein = new FileInputStream(
                getServletContext().getRealPath("/WEB-INF/conf/accountant.properties"));

            properties.load(filein);
            filein.close();

            // connect to the database
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/project4", properties);

            // execute the selected operation
            if (!command.equals("")) {
                CallableStatement callableStatement =
                    connection.prepareCall(command);

                if (callableStatement.execute()) {
                    ResultSet resultSet = callableStatement.getResultSet();

                    message = SQLFormatter.getHtmlRows(resultSet);

                    resultSet.close();
                }

                callableStatement.close();
            }
            else {
                message = "<tr><td style='background-color: red;'>"
                        + "Please select an operation.</td></tr>";
            }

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

        // save the operation and results
        HttpSession session = request.getSession();
        session.setAttribute("message", message);
        session.setAttribute("operation", operation);

        // return the results to the JSP page
        RequestDispatcher dispatcher =
            getServletContext().getRequestDispatcher("/accountantHome.jsp");

        dispatcher.forward(request, response);
    }
}