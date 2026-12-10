package com.chandu.web.cart;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.chandu.web.beans.Product;

public class ShoppingCart implements Cart, Serializable {

	private static final long serialVersionUID = 1L;

	private ArrayList<Product> products = new ArrayList<>();

	@Override
	public void addProduct(Product product) {
		for (Product p : products) {
			if (p.getCategoryId() == product.getCategoryId()
					&& p.getProductId() == product.getProductId()) {
				p.setQuantity(p.getQuantity() + 1);
				return;
			}
		}
		product.setQuantity(1);
		products.add(product);
	}

	@Override
	public void decreaseProduct(int categoryId, int productId) {
		Iterator<Product> it = products.iterator();
		while (it.hasNext()) {
			Product p = it.next();
			if (p.getCategoryId() == categoryId && p.getProductId() == productId) {
				if (p.getQuantity() > 1)
					p.setQuantity(p.getQuantity() - 1);
				else
					it.remove();
				return;
			}
		}
	}

	@Override
	public void removeProduct(int categoryId, int productId) {
		products.removeIf(p -> p.getCategoryId() == categoryId && p.getProductId() == productId);
	}

	@Override
	public List<Product> getProducts() {
		return products;
	}

	@Override
	public float getTotal() {
		float total = 0;
		for (Product p : products) {
			total += p.getSubtotal();
		}
		return total;
	}

	@Override
	public int getItemCount() {
		int count = 0;
		for (Product p : products) {
			count += p.getQuantity();
		}
		return count;
	}

}