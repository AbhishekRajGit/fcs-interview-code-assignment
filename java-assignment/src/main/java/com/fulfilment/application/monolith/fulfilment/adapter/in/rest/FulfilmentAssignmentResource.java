package com.fulfilment.application.monolith.fulfilment.adapter.in.rest;

import com.fulfilment.application.monolith.fulfilment.application.FulfilmentAssignmentService;
import com.fulfilment.application.monolith.fulfilment.domain.model.FulfilmentAssignment;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("fulfilment")
@ApplicationScoped
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class FulfilmentAssignmentResource {
    private final FulfilmentAssignmentService service;

    public FulfilmentAssignmentResource(FulfilmentAssignmentService service) {
        this.service = service;
    }

    @POST
    public Response assign(AssignmentRequest request) {
        if (request == null) {
            throw new WebApplicationException(
                    "productId, storeId and businessUnitCode are required", 400);
        }
        FulfilmentAssignment result = service.assign(
                request.productId, request.storeId, request.businessUnitCode);
        return Response.status(Response.Status.CREATED).entity(toResponse(result)).build();
    }

    @GET
    @Path("store/{storeId}")
    public List<AssignmentResponse> listForStore(@PathParam("storeId") Long storeId) {
        return service.listForStore(storeId).stream().map(this::toResponse).toList();
    }

    private AssignmentResponse toResponse(FulfilmentAssignment assignment) {
        AssignmentResponse response = new AssignmentResponse();
        response.id = assignment.id();
        response.productId = assignment.product().id();
        response.productName = assignment.product().name();
        response.storeId = assignment.store().id();
        response.storeName = assignment.store().name();
        response.warehouseBusinessUnitCode = assignment.warehouse().businessUnitCode();
        return response;
    }

    public static class AssignmentRequest {
        public Long productId;
        public Long storeId;
        public String businessUnitCode;
    }

    public static class AssignmentResponse {
        public Long id;
        public Long productId;
        public String productName;
        public Long storeId;
        public String storeName;
        public String warehouseBusinessUnitCode;
    }
}
