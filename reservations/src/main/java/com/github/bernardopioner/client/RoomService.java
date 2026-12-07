package com.github.bernardopioner.client;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import com.github.bernardopioner.dto.RoomAvailabilityDTO;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@RegisterRestClient(configKey = "rooms", baseUri = "http://localhost:8082/rooms")
public interface RoomService {

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRoom(@PathParam("id") Long id);

    @PATCH
    @Path("/{id}/availability")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response updateRoomAvailability(@PathParam("id") Long id, RoomAvailabilityDTO updatedRoom);

}