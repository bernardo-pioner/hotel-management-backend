package com.github.bernardopioner.client;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import jakarta.ws.rs.GET;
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
}
