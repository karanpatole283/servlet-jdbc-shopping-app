package com.chandu.web;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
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

	Connection connection = null;
	PreparedStatement psProducts = null;

	@Override
	public void init(ServletConfig config) throws ServletException {
		super.init(config);

		try {
			ServletContext context = config.getServletContext();

			String driver = context.getInitParameter("driver");
			String url = context.getInitParameter("url");
			String username = context.getInitParameter("username");
			String password = context.getInitParameter("password");

			Class.forName(driver);

			connection = DriverManager.getConnection(url, username, password);

			psProducts = connection.prepareStatement("select * from products where categoryId=?");

		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
		}
	}

	@Override
	public void destroy() {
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

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		response.setContentType("text/html");
		PrintWriter out = response.getWriter();

		ResultSet result = null;

		try {
			psProducts.clearParameters();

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
			out.println("<td>Add to Cart</td>");
			out.println("</tr>");

			while (result.next()) {
				out.println("<tr>");
				out.println("<td>" + result.getString(3) + "</td>");
				out.println("<td>" + result.getString(4) + "</td>");
				out.println("<td>" + result.getString(5) + "</td>");
				out.println("<td><img src='Images/" + result.getString(6)
						+ "' height='60px' width='60px' /></td>");
				out.println("<td><a href='AddCart?categoryId=" + result.getInt(1)
				+ "&productId=" + result.getInt(2) + "'>"
				+ "<img src='Images/AddCart.jpg' height='40px' width='100px' /></a></td>");
				out.println("</tr>");
			}

			out.println("</table>");
			out.println("<br/><a href='Category'>Back to Categories</a> | <a href='ListCart'>Checkout</a> | <a href='Logout'>Logout</a>");
			out.println("</body>");
			out.println("</html>");

		} catch (NumberFormatException | SQLException e) {
			e.printStackTrace();
		} finally {
			try {
				if (result != null) result.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

}