package com.github.bernardopioner.resource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import com.github.bernardopioner.client.*;
import com.github.bernardopioner.dto.PaymentDTO;
import com.github.bernardopioner.dto.RoomAvailabilityDTO;
import com.github.bernardopioner.dto.RoomPriceDTO;
import com.github.bernardopioner.enums.ReservationStatus;
import com.github.bernardopioner.model.Reservation;

import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.GET;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/reservations")
public class ReservationsResource {

    @Inject
    @RestClient
    GuestService guestService;

    @Inject
    @RestClient
    RoomService roomService;

    @Inject
    @RestClient
    PaymentService paymentService;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response addReservation(Reservation reservation) {
        Response findGuestByIdGuestServiceResponse = guestService.getGuest(reservation.getGuestId());
        Response findRoomByIdRoomServiceResponse = roomService.getRoom(reservation.getRoomId());

        if (findGuestByIdGuestServiceResponse.getStatusInfo().getStatusCode() != Response.Status.OK.getStatusCode()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        if (findRoomByIdRoomServiceResponse.getStatusInfo().getStatusCode() != Response.Status.OK.getStatusCode()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        List<Reservation> reservations = this.getAllReservations();
        for (Reservation reservationItem : reservations) {
            if (reservation.getRoomId() == reservationItem.getRoomId()
                    && reservation.getStartDate().before(reservationItem.getEndDate())
                    && reservation.getEndDate().after(reservationItem.getStartDate())
                    && !reservationItem.getReservationStatus().equals(ReservationStatus.CANCELLED)
                    && !reservationItem.getReservationStatus().equals(ReservationStatus.CHECKED_OUT)) {
                return Response.status(Response.Status.CONFLICT).build();
            }
        }

        BigDecimal roomPricePerNight = findRoomByIdRoomServiceResponse.readEntity(RoomPriceDTO.class).pricePerNight;

        ZoneId zone = ZoneId.systemDefault();
        LocalDate start = reservation.getStartDate().toInstant().atZone(zone).toLocalDate();
        LocalDate end = reservation.getEndDate().toInstant().atZone(zone).toLocalDate();
        long totalDays =  ChronoUnit.DAYS.between(start, end);

        reservation.setTotalPrice(BigDecimal.valueOf(totalDays).multiply(roomPricePerNight));
        reservation.setReservationStatus(ReservationStatus.PROVISIONAL);

        reservation.persist();

        PaymentDTO payment = new PaymentDTO();
        payment.reservationId = reservation.id;
        payment.totalAmount = reservation.getTotalPrice();

        paymentService.addPayment(payment);

        return Response
                .status(Response.Status.OK)
                .entity(reservation)
                .build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Reservation> getAllReservations() {
        return Reservation.listAll();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getReservation(@PathParam("id") Long id) {
        Reservation reservation = Reservation.findById(id);

        if (reservation == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response
                .status(Response.Status.FOUND)
                .entity(reservation)
                .build();
    }

    @PUT
    @Path("/{id}/confirm")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response confirmReservation(@PathParam("id") Long id) {

        Reservation reservation = Reservation.findById(id);

        if (reservation == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        if (!reservation.getReservationStatus().equals(ReservationStatus.PROVISIONAL)) {
            return Response.status(Response.Status.CONFLICT).build();
        }

        reservation.setReservationStatus(ReservationStatus.CONFIRMED);

        return Response.ok(reservation).build();
    }

    @PUT
    @Path("/{id}/checkin")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response checkIn(@PathParam("id") Long id) {

        Reservation reservation = Reservation.findById(id);

        if (reservation == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        if (reservation.getReservationStatus() != ReservationStatus.CONFIRMED) {
            return Response.status(Response.Status.NOT_ACCEPTABLE).build();
        }

        RoomAvailabilityDTO updatedRoom = new RoomAvailabilityDTO();
        updatedRoom.available = false;

        roomService.updateRoomAvailability(id, updatedRoom);

        reservation.setCheckIn(LocalDateTime.now());
        reservation.setReservationStatus(ReservationStatus.CHECKED_IN);

        return Response.ok(reservation).build();
    }

    @PUT
    @Path("/{id}/checkout")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response checkOut(@PathParam("id") Long id) {

        Reservation reservation = Reservation.findById(id);

        if (reservation == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        if (reservation.getReservationStatus() != ReservationStatus.CHECKED_IN) {
            return Response.status(Response.Status.NOT_ACCEPTABLE).build();
        }

        RoomAvailabilityDTO updatedRoom = new RoomAvailabilityDTO();
        updatedRoom.available = true;

        roomService.updateRoomAvailability(id, updatedRoom);

        reservation.setCheckOut(LocalDateTime.now());
        reservation.setReservationStatus(ReservationStatus.CHECKED_OUT);

        return Response.ok(reservation).build();
    }

    @PUT
    @Path("/{id}/cancel")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response cancelReservation(@PathParam("id") Long id) {

        Reservation reservation = Reservation.findById(id);

        if (reservation == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        if (!reservation.getReservationStatus().equals(ReservationStatus.PROVISIONAL)) {
            return Response.status(Response.Status.CONFLICT).build();
        }

        reservation.setReservationStatus(ReservationStatus.CANCELLED);
        paymentService.cancelPayment(reservation.id);

        return Response.ok(reservation).build();
    }

}