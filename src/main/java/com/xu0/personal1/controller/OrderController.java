package com.xu0.personal1.controller;

import com.xu0.personal1.domain.User;
import com.xu0.personal1.dto.OrderDetailResponse;
import com.xu0.personal1.dto.OrderSummaryResponse;
import com.xu0.personal1.dto.PlaceNewOrderRequest;
import com.xu0.personal1.exception.ResourceNotFoundException;
import com.xu0.personal1.service.OrderService;
import com.xu0.personal1.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;

    public OrderController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    /**
     * =====================================================
     * GET /orders/all
     * User - GetAllOrders
     * =====================================================
     */
    @GetMapping("/all")
    public List<OrderSummaryResponse> getAllOrders(Authentication authentication) {

        boolean isAdmin = isAdmin(authentication);

        if (isAdmin) {
            return orderService.getAllOrdersForAdmin();
        }

        Long userId = getCurrentUserId(authentication);
        return orderService.getAllOrdersForUser(userId);
    }

    /**
     * =====================================================
     * GET /orders/{id}
     * User - GetOrderDetailById
     * =====================================================
     */
    @GetMapping("/{id}")
    public OrderDetailResponse getOrderDetail(@PathVariable Long id,
                                              Authentication authentication) {

        boolean isAdmin = isAdmin(authentication);

        if (isAdmin) {
            return orderService.getOrderDetailForAdmin(id);
        }

        Long userId = getCurrentUserId(authentication);
        return orderService.getOrderDetailForUser(userId, id);
    }

    /**
     * =====================================================
     * PATCH /orders/{id}/cancel
     * Cancel Processing Order
     * =====================================================
     */
    @PatchMapping("/{id}/cancel")
    public Map<String, Object> cancelOrder(@PathVariable Long id,
                                           Authentication authentication) {

        if (isAdmin(authentication)) {
            orderService.adminCancelOrder(id);
            return Map.of("orderId", id, "updated", true, "newStatus", "CANCELED");
        }

        Long userId = getCurrentUserId(authentication);
        orderService.cancelOrderForUser(userId, id);
        return Map.of("orderId", id, "updated", true, "newStatus", "CANCELED");
    }

    @PatchMapping("/{id}/complete")
    public Map<String, Object> completeOrder(@PathVariable Long id,
                                             Authentication authentication) {

        if (!isAdmin(authentication)) {
            throw new org.springframework.security.access.AccessDeniedException("Only admin can complete orders.");
        }

        orderService.adminCompleteOrder(id);
        return Map.of("orderId", id, "updated", true, "newStatus", "COMPLETED");
    }

    // helper

    private Long getCurrentUserId(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new ResourceNotFoundException("Unauthenticated");
        }

        String username = authentication.getPrincipal().toString();


        User user = userService.requireUserByUsername(username);

        if (user == null) {
            throw new ResourceNotFoundException("User not found: " + username);
        }

        return user.getUserId();
    }

    private boolean isAdmin(Authentication authentication) {
        if (authentication == null || authentication.getAuthorities() == null) return false;
        return authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> placeNewOrder(@Valid @RequestBody PlaceNewOrderRequest request,
                                             Authentication authentication) {
        String username = authentication.getPrincipal().toString();


        User user = userService.requireUserByUsername(username);

        if (user == null) {
            throw new ResourceNotFoundException("User not found: " + username);
        }

        Long orderId = orderService.placeNewOrder(user, request);
        return Map.of("orderId", orderId);
    }
}
