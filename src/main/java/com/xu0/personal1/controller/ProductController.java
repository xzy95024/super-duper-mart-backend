package com.xu0.personal1.controller;

import com.xu0.personal1.domain.User;
import com.xu0.personal1.dto.ProductCreateRequest;
import com.xu0.personal1.dto.ProductUpdateRequest;
import com.xu0.personal1.dto.ProductResponse;
import com.xu0.personal1.dto.Views;
import com.xu0.personal1.exception.ResourceNotFoundException;
import com.xu0.personal1.service.ProductService;
import com.xu0.personal1.service.ProductStatsService;
import com.xu0.personal1.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.json.MappingJacksonValue;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final ProductStatsService productStatsService;
    private final UserService userService;

    public ProductController(ProductService productService,
                             ProductStatsService productStatsService,
                             UserService userService) {
        this.productService = productService;
        this.productStatsService = productStatsService;
        this.userService = userService;
    }

    // GET /products
    @GetMapping
    public MappingJacksonValue getProducts(Authentication authentication) {
        boolean isAdmin = isAdmin(authentication);

        List<ProductResponse> data = productService.getProducts(isAdmin);

        MappingJacksonValue wrapper = new MappingJacksonValue(data);
        wrapper.setSerializationView(isAdmin ? Views.Admin.class : Views.User.class);
        return wrapper;
    }

    // GET /products/{id}
    @GetMapping("/{id}")
    public MappingJacksonValue getProduct(@PathVariable Long id, Authentication authentication) {
        boolean isAdmin = isAdmin(authentication);

        ProductResponse data = productService.getProductById(id, isAdmin);

        MappingJacksonValue wrapper = new MappingJacksonValue(data);
        wrapper.setSerializationView(isAdmin ? Views.Admin.class : Views.User.class);
        return wrapper;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createProduct(@Valid @RequestBody ProductCreateRequest request) {
        Long id = productService.createProduct(request);
        return Map.of("productId", id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}")
    public Map<String, Object> updateProduct(@PathVariable Long id,
                                             @Valid @RequestBody ProductUpdateRequest request) {
        productService.updateProduct(id, request);
        return Map.of("updated", true);
    }

    private boolean isAdmin(Authentication authentication) {
        if (authentication == null || authentication.getAuthorities() == null) return false;
        return authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    @GetMapping("/frequent/{topN}")
    public List<ProductResponse> mostFrequentlyPurchased(@PathVariable int topN,
                                                         Authentication authentication) {
        if (topN <= 0) throw new IllegalArgumentException("topN must be >= 1");

        Long userId = getCurrentUserId(authentication);
        return productStatsService.getTopFrequentlyPurchased(userId, topN);
    }

    @GetMapping("/recent/{topN}")
    public List<ProductResponse> mostRecentlyPurchased(@PathVariable int topN,
                                                       Authentication authentication) {
        if (topN <= 0) throw new IllegalArgumentException("topN must be >= 1");

        Long userId = getCurrentUserId(authentication);
        return productStatsService.getTopRecentlyPurchased(userId, topN);
    }

    private Long getCurrentUserId(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new ResourceNotFoundException("Unauthenticated");
        }

        String username = authentication.getPrincipal().toString();


        User user = userService.requireUserByUsername(username);

        if (user == null) throw new ResourceNotFoundException("User not found: " + username);
        return user.getUserId();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/profit/{topN}")
    public MappingJacksonValue mostProfitableProducts(@PathVariable int topN) {
        if (topN <= 0) throw new IllegalArgumentException("topN must be >= 1");

        List<ProductResponse> data = productStatsService.getTopMostProfitable(topN);

        MappingJacksonValue wrapper = new MappingJacksonValue(data);
        wrapper.setSerializationView(Views.Admin.class);
        return wrapper;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/popular/{topN}")
    public MappingJacksonValue mostPopularProducts(@PathVariable int topN) {
        if (topN <= 0) throw new IllegalArgumentException("topN must be >= 1");

        List<ProductResponse> data = productStatsService.getTopMostPopular(topN);

        MappingJacksonValue wrapper = new MappingJacksonValue(data);
        wrapper.setSerializationView(Views.Admin.class);
        return wrapper;
    }
}
