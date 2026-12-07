package com.github.bernardopioner.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;

@Entity 
public class Review extends PanacheEntity {
    private Long reservationId;
    private int rating;

    public Review(Long reservationId, int rating) {
        this.reservationId = reservationId;
        this.rating = rating;
    }

    public Long getReservationId() {
        return reservationId;
    }

    public void setReservationId(Long reservationId) {
        this.reservationId = reservationId;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }
}
