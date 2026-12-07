package com.github.bernardopioner.resource;

import java.math.BigDecimal;
import java.util.List;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import com.github.bernardopioner.client.ReservationService;
import com.github.bernardopioner.dto.ReservationPriceDTO;
import com.github.bernardopioner.enums.PaymentStatus;
import com.github.bernardopioner.model.Payment;

import jakarta.ws.rs.Produces;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/payments")
public class PaymentResource {

    @Inject
    @RestClient
    ReservationService reservationService;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response addPayment(Payment payment) {
        payment.setPaymentStatus(PaymentStatus.PENDING);
        payment.persist();

        return Response
                .status(Response.Status.OK)
                .entity(payment)
                .build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Payment> getAllPayments() {
        return Payment.listAll();
    }

    @PUT
    @Path("/{id}/confirm")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response confirmPayment(@PathParam("id") Long id) {

        Payment payment = Payment.findById(id);

        if (payment == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        Response getReservationServiceResponse = reservationService.getReservation(payment.getReservationId());

        if (getReservationServiceResponse.getStatusInfo().getStatusCode() == Response.Status.NOT_FOUND
                .getStatusCode()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        BigDecimal reservationPrice = getReservationServiceResponse.readEntity(ReservationPriceDTO.class).totalPrice;

        if (payment.getTotalAmount().compareTo(reservationPrice) != 0) {
            return Response.status(Response.Status.CONFLICT).build();
        }

        reservationService.confirmReservation(payment.getReservationId());
        payment.setPaymentStatus(PaymentStatus.COMPLETED);

        return Response.ok(payment).build();
    }

    @PUT
    @Path("/{id}/cancel")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response cancelPayment(@PathParam("id") Long reservationId) {

        Payment payment = null;
        List<Payment> payments = Payment.listAll();

        for (Payment paymentItem : payments) {
            if (paymentItem.getReservationId().equals(reservationId)){
                payment = paymentItem;
            }
        }

        if (payment == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        payment.setPaymentStatus(PaymentStatus.CANCELLED);

        return Response.ok(payment).build();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getPayment(@PathParam("id") Long id) {
        Payment payment = Payment.findById(id);

        if (payment == null){
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response
                .status(Response.Status.OK)
                .entity(payment)
                .build();
    }

}