package com.xu0.personal1.service;

import com.xu0.personal1.domain.User;
import com.xu0.personal1.dto.OrderDetailResponse;
import com.xu0.personal1.dto.OrderSummaryResponse;
import com.xu0.personal1.dto.PlaceNewOrderRequest;

import java.util.List;

public interface OrderService {

    List<OrderSummaryResponse> getAllOrdersForUser(Long userId);
    OrderDetailResponse getOrderDetailForUser(Long userId, Long orderId);
    void cancelOrderForUser(Long userId, Long orderId);
    Long placeNewOrder(User user, PlaceNewOrderRequest request);
    List<OrderSummaryResponse> getAllOrdersForAdmin();
    OrderDetailResponse getOrderDetailForAdmin(Long orderId);

    void adminCancelOrder(Long orderId);
    void adminCompleteOrder(Long orderId);
}
