package com.chandu.web;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.chandu.web.beans.Product;
import com.chandu.web.cart.Cart;
import com.chandu.web.cart.ShoppingCart;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Servlet implementation class AddCart
 */
@WebServlet("/AddCart")
public class AddCart extends HttpServlet {
	private static final long serialVersionUID = 1L;

	Connection connection = null;
	PreparedStatement psProduct = null;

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

			psProduct = connection.prepareStatement(
					"select productName, productPrice from products where categoryId=? and productId=?");

		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
		}
	}

	@Override
	public void destroy() {
		try {
			if (psProduct != null) psProduct.close();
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

		ResultSet result = null;

		try {
			int categoryId = Integer.parseInt(request.getParameter("categoryId"));
			int productId = Integer.parseInt(request.getParameter("productId"));

			psProduct.clearParameters();
			psProduct.setInt(1, categoryId);
			psProduct.setInt(2, productId);

			result = psProduct.executeQuery();

			if (result.next()) {
				Product product = new Product(categoryId, productId,
						result.getString("productName"), result.getFloat("productPrice"), 1);

				HttpSession session = request.getSession();

				Cart cart = (Cart) session.getAttribute("cart");
				if (cart == null) {
					cart = new ShoppingCart();
					session.setAttribute("cart", cart);
				}

				cart.addProduct(product);
			}

			if ("cart".equals(request.getParameter("from")))
				response.sendRedirect("ListCart");
			else
				response.sendRedirect("Products?categoryId=" + categoryId);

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