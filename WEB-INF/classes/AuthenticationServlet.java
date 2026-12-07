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

public class AuthenticationServlet extends HttpServlet {

    // process user authentication
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
                          throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String user = "";

        try {
            // load system properties
            Properties properties = new Properties();
            FileInputStream filein = new FileInputStream(
                getServletContext().getRealPath("/WEB-INF/conf/system.properties"));

            properties.load(filein);
            filein.close();

            // connect to the credentials database
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/credentialsDB", properties);

            // check the username and password
            PreparedStatement preparedStatement = connection.prepareStatement(
                "select * from usercredentials where login_username = ? "
                + "and login_password = ?");

            preparedStatement.setString(1, username);
            preparedStatement.setString(2, password);

            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                user = resultSet.getString("login_username");
            }

            resultSet.close();
            preparedStatement.close();
            connection.close();
        }
        catch (SQLException e) {
            response.sendRedirect("errorpage.html");
            return;
        }
        catch (ClassNotFoundException e) {
            response.sendRedirect("errorpage.html");
            return;
        }

        // clear the previous session
        HttpSession session = request.getSession();
        session.invalidate();

        session = request.getSession();
        session.setAttribute("user", user);

        // redirect the user to the correct page
        if (user.equals("root")) {
            response.sendRedirect("rootHome.jsp");
        }
        else if (user.equals("client")) {
            response.sendRedirect("clientHome.jsp");
        }
        else if (user.equals("theaccountant")) {
            response.sendRedirect("accountantHome.jsp");
        }
        else {
            response.sendRedirect("errorpage.html");
        }
    }
}