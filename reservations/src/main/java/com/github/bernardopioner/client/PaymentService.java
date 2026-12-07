package com.github.bernardopioner.client;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import com.github.bernardopioner.dto.PaymentDTO;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@RegisterRestClient(configKey = "payments", baseUri = "http://localhost:8084/payments")
public interface PaymentService {

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    public Response addPayment(PaymentDTO payment);

    @PUT
    @Path("/{id}/cancel")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response cancelPayment(@PathParam("id") Long id);
}
