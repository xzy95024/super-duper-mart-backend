package com.xu0.personal1.dao;

import com.xu0.personal1.domain.OrderItem;
import com.xu0.personal1.domain.Product;

import java.util.List;

public interface OrderItemDao {


    List<OrderItem> findAllByOrderId(Long orderId);


    List<Product> findTopFrequentlyPurchasedProducts(Long userId, int topN);


    List<Product> findTopRecentlyPurchasedProducts(Long userId, int topN);

    List<Product> findTopMostProfitableProducts(int topN);
    List<Product> findTopMostPopularProducts(int topN);
}
