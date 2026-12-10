package com.chandu.web;

import java.io.IOException;

import com.chandu.web.cart.Cart;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Servlet implementation class RemoveCart
 */
@WebServlet("/RemoveCart")
public class RemoveCart extends HttpServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		try {
			int categoryId = Integer.parseInt(request.getParameter("categoryId"));
			int productId = Integer.parseInt(request.getParameter("productId"));
			String mode = request.getParameter("mode");

			HttpSession session = request.getSession(false);

			if (session != null) {
				Cart cart = (Cart) session.getAttribute("cart");

				if (cart != null) {
					if ("one".equals(mode))
						cart.decreaseProduct(categoryId, productId);
					else
						cart.removeProduct(categoryId, productId);
				}
			}

			response.sendRedirect("ListCart");

		} catch (NumberFormatException e) {
			e.printStackTrace();
		}
	}

}