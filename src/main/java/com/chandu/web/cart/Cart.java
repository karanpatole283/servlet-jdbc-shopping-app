package com.chandu.web.cart;

import java.util.List;

import com.chandu.web.beans.Product;

public interface Cart {

	void addProduct(Product product);

	void decreaseProduct(int categoryId, int productId);

	void removeProduct(int categoryId, int productId);

	List<Product> getProducts();

	float getTotal();

	int getItemCount();

}