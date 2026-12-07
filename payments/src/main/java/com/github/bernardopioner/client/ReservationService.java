package com.github.bernardopioner.client;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@RegisterRestClient(
    configKey = "reservations",
    baseUri = "http://localhost:8083/reservations" 
)
public interface ReservationService {
     
    @GET 
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
        public Response getReservation(@PathParam("id") Long id);

    @PUT
    @Path("/{id}/confirm")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response confirmReservation(@PathParam("id") Long id);
}