/*
Name: Ryan Boscoe
Course: CNT 4714 - Fall 2026 - Project Four
Assignment title: A Three-Tier Distributed Web-Based Application
Date: Friday December 4, 2026
*/

import java.sql.*;

public class SQLFormatter {

    public static synchronized String getHtmlRows(ResultSet resultSet)
                                     throws SQLException {

        String message = "";

        ResultSetMetaData metaData = resultSet.getMetaData();
        int numberOfColumns = metaData.getColumnCount();

        // create the column headers
        message += "<tr>";

        for (int i = 1; i <= numberOfColumns; i++) {
            message += "<th>" + metaData.getColumnLabel(i) + "</th>";
        }

        message += "</tr>";

        // create a row for each record
        while (resultSet.next()) {
            message += "<tr>";

            for (int i = 1; i <= numberOfColumns; i++) {
                message += "<td>" + resultSet.getString(i) + "</td>";
            }

            message += "</tr>";
        }

        return message;
    }
}