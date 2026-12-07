package com.github.bernardopioner.resource;

import com.github.bernardopioner.model.Guest;

import java.util.List;

import jakarta.ws.rs.POST;
import jakarta.ws.rs.GET;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/guests")
public class GuestsResource {

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional 
    public Response addGuest(Guest guest){
        guest.persist();

        return Response
            .status(Response.Status.CREATED)
            .entity(guest)
            .build();
    }
    
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Guest> getAllGuests(){
        return Guest.listAll();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getGuest(@PathParam("id") Long id){
        Guest guest = Guest.findById(id);

        if (guest == null){
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response
                .status(Response.Status.OK)
                .entity(guest)
                .build();
    }
}