package com.xu0.personal1.controller;

import com.xu0.personal1.domain.User;
import com.xu0.personal1.dto.WatchlistProductResponse;
import com.xu0.personal1.exception.ResourceNotFoundException;
import com.xu0.personal1.service.UserService;
import com.xu0.personal1.service.WatchlistService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/watchlist")
public class WatchlistController {

    private final WatchlistService watchlistService;
    private final UserService userService;

    public WatchlistController(WatchlistService watchlistService, UserService userService) {
        this.watchlistService = watchlistService;
        this.userService = userService;
    }

    @GetMapping("/products/all")
    public List<WatchlistProductResponse> getAllWatchlist(Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        return watchlistService.getAllWatchlistProducts(userId);
    }

    @PostMapping("/product/{productId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> addToWatchlist(@PathVariable Long productId,
                                              Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        watchlistService.addToWatchlist(userId, productId);
        return Map.of("added", true, "productId", productId);
    }

    @DeleteMapping("/product/{productId}")
    public Map<String, Object> removeFromWatchlist(@PathVariable Long productId,
                                                   Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        watchlistService.removeFromWatchlist(userId, productId);
        return Map.of("removed", true, "productId", productId);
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
}
