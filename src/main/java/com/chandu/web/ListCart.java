package com.chandu.web;

import java.io.IOException;
import java.io.PrintWriter;

import com.chandu.web.beans.Product;
import com.chandu.web.cart.Cart;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Servlet implementation class ListCart
 */
@WebServlet("/ListCart")
public class ListCart extends HttpServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		response.setContentType("text/html");
		PrintWriter out = response.getWriter();

		HttpSession session = request.getSession(false);
		Cart cart = null;

		if (session != null)
			cart = (Cart) session.getAttribute("cart");

		out.println("<html>");
		out.println("<body>");
		out.println("<h2>Your Cart</h2>");

		if (cart == null || cart.getProducts().isEmpty()) {
			out.println("<p>Your cart is empty.</p>");
		} else {
			out.println("<table border='1'>");
			out.println("<tr>");
			out.println("<td>Product</td>");
			out.println("<td>Price</td>");
			out.println("<td>Quantity</td>");
			out.println("<td>Subtotal</td>");
			out.println("<td>Action</td>");
			out.println("</tr>");

			for (Product p : cart.getProducts()) {
				String key = "categoryId=" + p.getCategoryId() + "&productId=" + p.getProductId();

				out.println("<tr>");
				out.println("<td>" + p.getProductName() + "</td>");
				out.println("<td>" + String.format("%.2f", p.getPrice()) + "</td>");
				out.println("<td>" + p.getQuantity() + "</td>");
				out.println("<td>" + String.format("%.2f", p.getSubtotal()) + "</td>");
				out.println("<td>"
						+ "<a href='AddCart?" + key + "&from=cart'>+</a> "
						+ "<a href='RemoveCart?" + key + "&mode=one'>-</a> "
						+ "<a href='RemoveCart?" + key + "&mode=all'>Remove</a>"
						+ "</td>");
				out.println("</tr>");
			}

			out.println("<tr>");
			out.println("<td colspan='3'><b>Total (" + cart.getItemCount() + " items)</b></td>");
			out.println("<td colspan='2'><b>" + String.format("%.2f", cart.getTotal()) + "</b></td>");
			out.println("</tr>");
			out.println("</table>");
			out.println("<br/><form action='payment.html'><input type='submit' value='Proceed to Payment'/></form>");
		}

		out.println("<br/><a href='Category'>Continue Shopping</a> | <a href='Logout'>Logout</a>");
		out.println("</body>");
		out.println("</html>");
	}

}