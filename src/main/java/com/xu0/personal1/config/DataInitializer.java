package com.xu0.personal1.config;

import com.xu0.personal1.dao.ProductDao;
import com.xu0.personal1.dao.UserDao;
import com.xu0.personal1.domain.Order;
import com.xu0.personal1.domain.OrderItem;
import com.xu0.personal1.domain.Product;
import com.xu0.personal1.domain.User;
import jakarta.persistence.EntityManager;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserDao userDao;
    private final ProductDao productDao;
    private final PasswordEncoder passwordEncoder;
    private final EntityManager em;

    public DataInitializer(UserDao userDao,
                           ProductDao productDao,
                           PasswordEncoder passwordEncoder,
                           EntityManager em) {
        this.userDao = userDao;
        this.productDao = productDao;
        this.passwordEncoder = passwordEncoder;
        this.em = em;
    }

    @Override
    @Transactional
    public void run(String... args) {

        // =========================
        // 1. Seed users
        // =========================
        if (!userDao.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@test.com");
            admin.setRole(1);
            admin.setPassword(passwordEncoder.encode("admin123"));
            userDao.save(admin);
            System.out.println("Seeded ADMIN user");
        }

        if (!userDao.existsByUsername("user")) {
            User user = new User();
            user.setUsername("user");
            user.setEmail("user@test.com");
            user.setRole(0);
            user.setPassword(passwordEncoder.encode("user123"));
            userDao.save(user);
            System.out.println("Seeded USER user");
        }

        User user = userDao.findByUsername("user");

        // =========================
        // 2. Fetch products
        // =========================
        Product iphone = productDao.findById(1L);
        Product switchConsole = productDao.findById(2L);

        if (iphone == null || switchConsole == null) {
            System.out.println("Products not found, skip order seeding");
            return;
        }

        // =========================
        // 3. Order #1 - PROCESSING
        // =========================
        Order order1 = new Order();
        order1.setUser(user);
        order1.setOrderStatus("PROCESSING");
        order1.setDatePlaced(LocalDateTime.now().minusDays(1));

        OrderItem o1i1 = new OrderItem();
        o1i1.setOrder(order1);
        o1i1.setProduct(iphone);
        o1i1.setPurchasedPrice(999.0);
        o1i1.setWholesalePrice(700.0);
        o1i1.setQuantity(1);

        OrderItem o1i2 = new OrderItem();
        o1i2.setOrder(order1);
        o1i2.setProduct(switchConsole);
        o1i2.setPurchasedPrice(319.99);
        o1i2.setWholesalePrice(200.0);
        o1i2.setQuantity(1);

        order1.addItem(o1i1);
        order1.addItem(o1i2);

        em.persist(order1);

        // =========================
        // 4. Order #2 - COMPLETED
        // =========================
        Order order2 = new Order();
        order2.setUser(user);
        order2.setOrderStatus("COMPLETED");
        order2.setDatePlaced(LocalDateTime.now().minusDays(3));

        OrderItem o2i1 = new OrderItem();
        o2i1.setOrder(order2);
        o2i1.setProduct(switchConsole);
        o2i1.setPurchasedPrice(319.99);
        o2i1.setWholesalePrice(200.0);
        o2i1.setQuantity(2);

        order2.addItem(o2i1);
        em.persist(order2);

        // =========================
        // 5. Order #3 - CANCELED
        // =========================
        Order order3 = new Order();
        order3.setUser(user);
        order3.setOrderStatus("CANCELED");
        order3.setDatePlaced(LocalDateTime.now().minusDays(5));

        OrderItem o3i1 = new OrderItem();
        o3i1.setOrder(order3);
        o3i1.setProduct(iphone);
        o3i1.setPurchasedPrice(999.0);
        o3i1.setWholesalePrice(700.0);
        o3i1.setQuantity(1);

        order3.addItem(o3i1);
        em.persist(order3);

        System.out.println("Seeded 3 orders for user");
    }
}
