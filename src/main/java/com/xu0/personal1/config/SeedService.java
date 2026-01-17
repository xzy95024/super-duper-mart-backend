package com.xu0.personal1.config;

import com.xu0.personal1.dao.OrderDao;
import com.xu0.personal1.dao.ProductDao;
import com.xu0.personal1.dao.UserDao;
import com.xu0.personal1.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class SeedService {

    private final UserDao userDao;
    private final ProductDao productDao;
    private final OrderDao orderDao;

    public SeedService(UserDao userDao, ProductDao productDao, OrderDao orderDao) {
        this.userDao = userDao;
        this.productDao = productDao;
        this.orderDao = orderDao;
    }

    @Transactional
    public void seed(PasswordEncoderFacade password) {
        if (!userDao.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@test.com");
            admin.setRole(1);
            admin.setPassword(password.encode("admin123"));
            userDao.save(admin);
            System.out.println("Seeded ADMIN user");
        }

        if (!userDao.existsByUsername("user")) {
            User user = new User();
            user.setUsername("user");
            user.setEmail("user@test.com");
            user.setRole(0);
            user.setPassword(password.encode("user123"));
            userDao.save(user);
            System.out.println("Seeded USER user");
        }

        User user = userDao.findByUsername("user");

        Product iphone = productDao.findById(1L);
        Product switchConsole = productDao.findById(2L);

        if (iphone == null || switchConsole == null) {
            System.out.println("Products not found, skip order seeding");
            return;
        }

        Order order1 = new Order();
        order1.setUser(user);
        order1.setOrderStatus("PROCESSING");
        order1.setDatePlaced(LocalDateTime.now().minusDays(1));

        OrderItem o1i1 = new OrderItem();
        o1i1.setProduct(iphone);
        o1i1.setPurchasedPrice(999.0);
        o1i1.setWholesalePrice(700.0);
        o1i1.setQuantity(1);

        OrderItem o1i2 = new OrderItem();
        o1i2.setProduct(switchConsole);
        o1i2.setPurchasedPrice(319.99);
        o1i2.setWholesalePrice(200.0);
        o1i2.setQuantity(1);

        order1.addItem(o1i1);
        order1.addItem(o1i2);
        orderDao.save(order1);

        Order order2 = new Order();
        order2.setUser(user);
        order2.setOrderStatus("COMPLETED");
        order2.setDatePlaced(LocalDateTime.now().minusDays(3));

        OrderItem o2i1 = new OrderItem();
        o2i1.setProduct(switchConsole);
        o2i1.setPurchasedPrice(319.99);
        o2i1.setWholesalePrice(200.0);
        o2i1.setQuantity(2);

        order2.addItem(o2i1);
        orderDao.save(order2);

        Order order3 = new Order();
        order3.setUser(user);
        order3.setOrderStatus("CANCELED");
        order3.setDatePlaced(LocalDateTime.now().minusDays(5));

        OrderItem o3i1 = new OrderItem();
        o3i1.setProduct(iphone);
        o3i1.setPurchasedPrice(999.0);
        o3i1.setWholesalePrice(700.0);
        o3i1.setQuantity(1);

        order3.addItem(o3i1);
        orderDao.save(order3);

        System.out.println("Seeded 3 orders for user");
    }

    public interface PasswordEncoderFacade {
        String encode(String raw);
    }
}
