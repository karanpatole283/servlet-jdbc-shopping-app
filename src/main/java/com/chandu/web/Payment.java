package com.chandu.web;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.chandu.web.cart.Cart;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Servlet implementation class Payment
 */
@WebServlet("/Payment")
public class Payment extends HttpServlet {
	private static final long serialVersionUID = 1L;

	String url;
	String username;
	String password;

	@Override
	public void init(ServletConfig config) throws ServletException {
		super.init(config);

		try {
			ServletContext context = config.getServletContext();

			String driver = context.getInitParameter("driver");
			url = context.getInitParameter("url");
			username = context.getInitParameter("username");
			password = context.getInitParameter("password");

			Class.forName(driver);

		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		}
	}

	private void logTransaction(Connection connection, String cardNumber, float amount, int status)
			throws SQLException {

		try (PreparedStatement ps = connection.prepareStatement(
				"insert into transactions (cardNumber, amount, transactionDate, status) "
						+ "values (?, ?, CURDATE(), ?)")) {

			ps.setString(1, cardNumber);
			ps.setFloat(2, amount);
			ps.setInt(3, status);
			ps.executeUpdate();
		}
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		response.setContentType("text/html");
		PrintWriter out = response.getWriter();

		HttpSession session = request.getSession(false);
		Cart cart = null;

		if (session != null)
			cart = (Cart) session.getAttribute("cart");

		if (cart == null || cart.getProducts().isEmpty()) {
			out.println("<html><body>");
			out.println("<p>Your cart is empty.</p>");
			out.println("<a href='Category'>Continue Shopping</a>");
			out.println("</body></html>");
			return;
		}

		float amount = cart.getTotal();

		String cardNumber = request.getParameter("cardNumber");
		String expiry = request.getParameter("expiry");
		String cvvText = request.getParameter("cvv");

		Connection connection = null;
		PreparedStatement psCard = null;
		PreparedStatement psUpdate = null;
		ResultSet result = null;

		boolean success = false;

		try {
			int cvv = Integer.parseInt(cvvText);

			connection = DriverManager.getConnection(url, username, password);
			connection.setAutoCommit(false);

			psCard = connection.prepareStatement(
					"select expiry, cvv, balance from cards where cardNumber=? for update");
			psCard.setString(1, cardNumber);

			result = psCard.executeQuery();

			boolean paid = false;

			if (result.next()) {
				float balance = result.getFloat("balance");

				boolean detailsOk = result.getString("expiry").equals(expiry)
						&& result.getInt("cvv") == cvv;

				if (detailsOk && balance >= amount) {
					psUpdate = connection.prepareStatement(
							"update cards set balance = balance - ? where cardNumber=?");
					psUpdate.setFloat(1, amount);
					psUpdate.setString(2, cardNumber);
					psUpdate.executeUpdate();

					logTransaction(connection, cardNumber, amount, 1);
					paid = true;
				} else {
					logTransaction(connection, cardNumber, amount, 0);
				}
			}

			connection.commit();
			success = paid;

		} catch (NumberFormatException e) {
			e.printStackTrace();
		} catch (SQLException e) {
			e.printStackTrace();
			try {
				if (connection != null) connection.rollback();
			} catch (SQLException ex) {
				ex.printStackTrace();
			}
		} finally {
			try {
				if (result != null) result.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
			try {
				if (psCard != null) psCard.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
			try {
				if (psUpdate != null) psUpdate.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
			try {
				if (connection != null) connection.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}

		out.println("<html>");
		out.println("<body>");

		if (success) {
			session.removeAttribute("cart");
			out.println("<h2>Order has been successfully placed</h2>");
			out.println("<p>Amount paid: " + String.format("%.2f", amount) + "</p>");
			out.println("<a href='Category'>Continue Shopping</a> | <a href='Logout'>Logout</a>");
		} else {
			out.println("<h2>Payment failed</h2>");
			out.println("<p>Invalid card details or insufficient balance.</p>");
			out.println("<a href='payment.html'>Try Again</a> | <a href='ListCart'>Back to Cart</a>");
		}

		out.println("</body>");
		out.println("</html>");
	}

}