package com.github.bernardopioner.resource;

import java.util.List;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import com.github.bernardopioner.client.ReservationService;
import com.github.bernardopioner.dto.ReservationStatusDTO;
import com.github.bernardopioner.enums.ReservationStatus;
import com.github.bernardopioner.model.Review;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/reviews")
public class ReviewResource {

    @Inject
    @RestClient
    ReservationService reservationService;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response addReview(Review review) {
        Response getReservationServiceResponse = reservationService.getReservation(review.getReservationId());

        if (getReservationServiceResponse.getStatusInfo().getStatusCode() == Response.Status.NOT_FOUND
                .getStatusCode()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        ReservationStatus reservationStatus = getReservationServiceResponse
                .readEntity(ReservationStatusDTO.class).reservationStatus;

        if (!reservationStatus.equals(ReservationStatus.CHECKED_OUT)
                && !reservationStatus.equals(ReservationStatus.CANCELLED)) {
            return Response.status(Response.Status.CONFLICT).build();
        }

        review.persist();

        return Response
                .status(Response.Status.OK)
                .entity(review)
                .build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Review> getAllPayments() {
        return Review.listAll();
    }
}
