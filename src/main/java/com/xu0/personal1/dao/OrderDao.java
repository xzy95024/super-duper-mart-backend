package com.xu0.personal1.dao;

import com.xu0.personal1.domain.Order;
import java.util.List;

public interface OrderDao {


    List<Order> findAllByUserId(Long userId);


    Order findByOrderIdAndUserId(Long orderId, Long userId);

    void update(Order order);

    Long save(Order order);

    List<Order> findAll();
    Order findByOrderId(Long orderId);
}
