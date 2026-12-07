package com.chandu.web;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet implementation class Authenticate
 */
@WebServlet("/Authenticate")
public class Authenticate extends HttpServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String userName = request.getParameter("userName");
		String password = request.getParameter("password");
		PrintWriter out = response.getWriter();

		if (userName == null || password == null) {
			out.println("authentication failed");
			return;
		}

		Connection connection = null;
		PreparedStatement psAuthenticate = null;
		ResultSet result = null;

		try {
			Class.forName("com.mysql.cj.jdbc.Driver");

			connection = DriverManager.getConnection(
					"jdbc:mysql://localhost:3306/cdacdb", "root", "12345");

			psAuthenticate = connection.prepareStatement(
					"select * from users where userName=? and password=?");

			psAuthenticate.setString(1, userName);
			psAuthenticate.setString(2, password);

			result = psAuthenticate.executeQuery();

			if (result.next())
			    response.sendRedirect("Category");
			else
			    out.println("authentication failed");

		} catch (ClassNotFoundException e) {
			e.printStackTrace();
			out.println("Driver not found. Check mysql-connector-j JAR in WEB-INF/lib");
		} catch (SQLException e) {
			e.printStackTrace();
			out.println("Database error: " + e.getMessage());
		} finally {
			try {
				if (result != null) result.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
			try {
				if (psAuthenticate != null) psAuthenticate.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
			try {
				if (connection != null) connection.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

}