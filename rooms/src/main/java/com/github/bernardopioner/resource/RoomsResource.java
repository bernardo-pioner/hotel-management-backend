package com.github.bernardopioner.resource;

import java.util.List;

import com.github.bernardopioner.model.Room;
import com.github.bernardopioner.model.RoomAvailabilityDTO;

import jakarta.ws.rs.POST;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/rooms")
public class RoomsResource {

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response addRoom(Room room) {
        room.setAvailable(true);
        room.persist();

        return Response
                .status(Response.Status.CREATED)
                .entity(room)
                .build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Room> getAllRooms() {
        return Room.listAll();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRoom(@PathParam("id") Long id) {
        Room room = Room.findById(id);

        if (room == null){
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response
                .status(Response.Status.OK)
                .entity(room)
                .build();
    }

    @PATCH
    @Path("/{id}/availability")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response updateRoomAvailability(
            @PathParam("id") Long id,
            RoomAvailabilityDTO updatedRoom) {

        Room room = Room.findById(id);

        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        room.setAvailable(updatedRoom.available);

        return Response.ok(room).build();
    }
}
