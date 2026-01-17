package com.xu0.personal1.service.impl;

import com.xu0.personal1.dao.OrderDao;
import com.xu0.personal1.dao.OrderItemDao;
import com.xu0.personal1.dao.ProductDao;
import com.xu0.personal1.dao.UserDao;
import com.xu0.personal1.domain.Order;
import com.xu0.personal1.domain.OrderItem;
import com.xu0.personal1.domain.Product;
import com.xu0.personal1.domain.User;
import com.xu0.personal1.dto.OrderDetailResponse;
import com.xu0.personal1.dto.OrderItemResponse;
import com.xu0.personal1.dto.OrderSummaryResponse;
import com.xu0.personal1.dto.PlaceNewOrderRequest;
import com.xu0.personal1.exception.ResourceNotFoundException;
import com.xu0.personal1.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private final OrderDao orderDao;
    private final OrderItemDao orderItemDao;
    private final ProductDao productDao;
    private final UserDao userDao;

    public OrderServiceImpl(OrderDao orderDao,
                            OrderItemDao orderItemDao,
                            ProductDao productDao,
                            UserDao userDao) {
        this.orderDao = orderDao;
        this.orderItemDao = orderItemDao;
        this.productDao = productDao;
        this.userDao = userDao;
    }


    @Override
    public List<OrderSummaryResponse> getAllOrdersForUser(Long userId) {

        List<Order> orders = orderDao.findAllByUserId(userId);

        return orders.stream().map(o -> {
            // 为了算 totalPrice，这里单独查 items（避免 LAZY 问题）
            List<OrderItem> items = orderItemDao.findAllByOrderId(o.getOrderId());

            OrderSummaryResponse r = new OrderSummaryResponse();
            r.setId(o.getOrderId());
            r.setOrderStatus(o.getOrderStatus());
            r.setUserId(o.getUser().getUserId());
            r.setCreatedAt(toOffsetDateTime(o.getDatePlaced()));
            r.setTotalPrice(calcTotalPrice(items));
            return r;
        }).toList();
    }


    @Override
    public OrderDetailResponse getOrderDetailForUser(Long userId, Long orderId) {

        Order order = orderDao.findByOrderIdAndUserId(orderId, userId);
        if (order == null) {
            throw new ResourceNotFoundException("Order not found with id: " + orderId);
        }

        List<OrderItem> items = orderItemDao.findAllByOrderId(orderId);

        OrderDetailResponse r = new OrderDetailResponse();
        r.setId(order.getOrderId());
        r.setOrderStatus(order.getOrderStatus());
        r.setUserId(order.getUser().getUserId());
        r.setCreatedAt(toOffsetDateTime(order.getDatePlaced()));
        r.setTotalPrice(calcTotalPrice(items));
        r.setOrderItems(items.stream().map(this::toItemResponse).toList());

        return r;
    }


    @Override
    @Transactional
    public void cancelOrderForUser(Long userId, Long orderId) {

        Order order = orderDao.findByOrderIdAndUserId(orderId, userId);
        if (order == null) {

            throw new ResourceNotFoundException("Order not found with id: " + orderId);
        }

        String status = order.getOrderStatus();


        if ("CANCELED".equalsIgnoreCase(status)) {
            return;
        }

        if ("PROCESSING".equalsIgnoreCase(status)) {
            order.setOrderStatus("CANCELED");
            orderDao.update(order);
            return;
        }


        if ("COMPLETED".equalsIgnoreCase(status)) {
            throw new IllegalStateException(
                    "Completed orders cannot be canceled. Please request a refund instead."
            );
        }


        throw new IllegalStateException(
                "Order status cannot be changed from: " + status
        );


    }


    @Override
    @Transactional
    public Long placeNewOrder(User user, PlaceNewOrderRequest request) {

        if (user == null) {
            throw new IllegalArgumentException("User is required.");
        }
        if (request == null || request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order items cannot be empty.");
        }


        Order order = new Order();
        order.setUser(user);
        order.setOrderStatus("PROCESSING");
        order.setDatePlaced(LocalDateTime.now());


        for (PlaceNewOrderRequest.Item it : request.getItems()) {

            Product product = productDao.findById(it.getProductId());
            if (product == null) {
                throw new ResourceNotFoundException("Product not found: " + it.getProductId());
            }

            int qty = it.getQuantity();
            if (qty <= 0) {
                throw new IllegalArgumentException("Quantity must be >= 1");
            }


            if (product.getQuantity() != null && product.getQuantity() < qty) {
                throw new IllegalStateException("Not enough stock for productId=" + product.getProductId());
            }

            if (product.getQuantity() != null) {
                product.setQuantity(product.getQuantity() - qty);
                productDao.update(product);
            }

            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(product);
            oi.setQuantity(qty);
            oi.setPurchasedPrice(product.getRetailPrice());
            oi.setWholesalePrice(product.getWholesalePrice());

            order.addItem(oi);
        }


        orderDao.save(order);

        return order.getOrderId();
    }


    // -----------------------
    // helpers
    // -----------------------



    private OrderItemResponse toItemResponse(OrderItem i) {
        OrderItemResponse r = new OrderItemResponse();
        r.setProductId(i.getProduct().getProductId());
        r.setProductName(i.getProduct().getName());
        r.setQuantity(i.getQuantity());
        r.setRetailPriceAtPurchase(i.getPurchasedPrice());
        r.setWholesalePriceAtPurchase(i.getWholesalePrice());
        return r;
    }

    private double calcTotalPrice(List<OrderItem> items) {
        if (items == null) return 0.0;

        return items.stream().mapToDouble(i -> {
            double price = i.getPurchasedPrice() == null ? 0.0 : i.getPurchasedPrice();
            int qty = i.getQuantity() == null ? 0 : i.getQuantity();
            return price * qty;
        }).sum();
    }

    private OffsetDateTime toOffsetDateTime(LocalDateTime dt) {
        if (dt == null) return null;
        return dt.atZone(ZoneId.systemDefault()).toOffsetDateTime();
    }

    @Override
    public List<OrderSummaryResponse> getAllOrdersForAdmin() {
        List<Order> orders = orderDao.findAll();

        return orders.stream().map(o -> {
            List<OrderItem> items = orderItemDao.findAllByOrderId(o.getOrderId());

            OrderSummaryResponse r = new OrderSummaryResponse();
            r.setId(o.getOrderId());
            r.setOrderStatus(o.getOrderStatus());
            r.setUserId(o.getUser().getUserId());
            r.setCreatedAt(toOffsetDateTime(o.getDatePlaced()));
            r.setTotalPrice(calcTotalPrice(items));
            return r;
        }).toList();
    }

    @Override
    public OrderDetailResponse getOrderDetailForAdmin(Long orderId) {
        Order order = orderDao.findByOrderId(orderId);
        if (order == null) {
            throw new ResourceNotFoundException("Order not found with id: " + orderId);
        }

        List<OrderItem> items = orderItemDao.findAllByOrderId(orderId);

        OrderDetailResponse r = new OrderDetailResponse();
        r.setId(order.getOrderId());
        r.setOrderStatus(order.getOrderStatus());
        r.setUserId(order.getUser().getUserId());
        r.setCreatedAt(toOffsetDateTime(order.getDatePlaced()));
        r.setTotalPrice(calcTotalPrice(items));
        r.setOrderItems(items.stream().map(this::toItemResponse).toList());
        return r;
    }

    @Override
    @Transactional
    public void adminCancelOrder(Long orderId) {
        Order order = orderDao.findByOrderId(orderId);
        if (order == null) {
            throw new ResourceNotFoundException("Order not found with id: " + orderId);
        }
        order.setOrderStatus("CANCELED");
        orderDao.update(order);
    }

    @Override
    @Transactional
    public void adminCompleteOrder(Long orderId) {
        Order order = orderDao.findByOrderId(orderId);
        if (order == null) {
            throw new ResourceNotFoundException("Order not found with id: " + orderId);
        }
        order.setOrderStatus("COMPLETED");
        orderDao.update(order);
    }

}
