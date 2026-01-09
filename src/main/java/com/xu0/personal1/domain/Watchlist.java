package com.xu0.personal1.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "watchlist")
public class Watchlist {

    @EmbeddedId
    private WatchlistId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("userId")
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("productId")
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    public Watchlist() {}

    public Watchlist(WatchlistId id, User user, Product product) {
        this.id = id;
        this.user = user;
        this.product = product;
    }

    public WatchlistId getId() {
        return id;
    }

    public void setId(WatchlistId id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }
}
