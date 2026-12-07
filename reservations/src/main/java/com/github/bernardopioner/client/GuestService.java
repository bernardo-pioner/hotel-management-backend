package com.github.bernardopioner.client;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@RegisterRestClient(
    configKey = "guests",
    baseUri = "http://localhost:8081/guests" 
)
public interface GuestService {
     
    @GET 
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
        public Response getGuest(@PathParam("id") Long id);
}