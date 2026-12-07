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
 * Servlet implementation class Products
 */
@WebServlet("/Products")
public class Products extends HttpServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		response.setContentType("text/html");
		PrintWriter out = response.getWriter();

		Connection connection = null;
		PreparedStatement psProducts = null;
		ResultSet result = null;

		try {
			Class.forName("com.mysql.cj.jdbc.Driver");

			connection = DriverManager.getConnection(
					"jdbc:mysql://localhost:3306/cdacdb", "root", "12345");

			psProducts = connection.prepareStatement("select * from products where categoryId=?");

			String tmp = request.getParameter("categoryId");
			int categoryId = Integer.parseInt(tmp);

			psProducts.setInt(1, categoryId);

			result = psProducts.executeQuery();

			out.println("<html>");
			out.println("<body>");
			out.println("<table border='1'>");
			out.println("<tr>");
			out.println("<td>Name</td>");
			out.println("<td>Desc</td>");
			out.println("<td>Price</td>");
			out.println("<td>Image</td>");
			out.println("</tr>");

			while (result.next()) {
				out.println("<tr>");
				out.println("<td>" + result.getString(3) + "</td>");
				out.println("<td>" + result.getString(4) + "</td>");
				out.println("<td>" + result.getString(5) + "</td>");
				out.println("<td><img src='Images/" + result.getString(6)
						+ "' height='60px' width='60px' /></td>");
				out.println("</tr>");
			}

			out.println("</table>");
			out.println("<br/><a href='Category'>Back to Categories</a>");
			out.println("</body>");
			out.println("</html>");

		} catch (NumberFormatException e) {
			out.println("Invalid category id");
		} catch (Exception e) {
			e.printStackTrace();
			out.println("Error: " + e.getMessage());
		} finally {
			try {
				if (result != null) result.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
			try {
				if (psProducts != null) psProducts.close();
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