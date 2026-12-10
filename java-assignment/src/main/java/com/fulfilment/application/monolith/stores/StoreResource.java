package com.fulfilment.application.monolith.stores;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.transaction.Status;
import jakarta.transaction.Synchronization;
import jakarta.transaction.TransactionSynchronizationRegistry;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.List;
import org.jboss.logging.Logger;

@Path("store")
@ApplicationScoped
@Produces("application/json")
@Consumes("application/json")
public class StoreResource {

  @Inject
  Event<StoreChangedEvent> storeChangedEvents;

  private static final Logger LOGGER = Logger.getLogger(StoreResource.class);

  @GET
  public List<Store> get() {
    return Store.listAll(Sort.by("name"));
  }

  @GET
  @Path("{id}")
  public Store getSingle(@PathParam("id") Long id) {
    return findStore(id);
  }

  @POST
  @Transactional
  public Response create(Store store) {
    if (store == null) {
      throw new WebApplicationException("Store request body is required.", 400);
    }
    if (store.id != null) {
      throw new WebApplicationException("Id was invalidly set on request.", 422);
    }
    if (store.name == null || store.name.isBlank()) {
      throw new WebApplicationException("Store Name is required.", 422);
    }

    store.persist();
    storeChangedEvents.fire(new StoreChangedEvent(
            StoreChangedEvent.Operation.CREATED, StoreSnapshot.from(store)));
    return Response.status(Response.Status.CREATED).entity(store).build();
  }


  @PUT
  @Path("/{id}")
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Transactional
  public Store update(@PathParam("id") Long id, Store updatedStore) {

    if (updatedStore == null || updatedStore.name == null
            || updatedStore.name.isBlank()) {
      throw new WebApplicationException(
              "Store Name was not set on request.", 422);
    }

    Store entity = findStore(id);

    entity.name = updatedStore.name;
    entity.quantityProductsInStock =
            updatedStore.quantityProductsInStock;

    storeChangedEvents.fire(
            new StoreChangedEvent(
                    StoreChangedEvent.Operation.UPDATED,
                    StoreSnapshot.from(entity)
            )
    );

    return entity;
  }


  @PATCH
  @Path("{id}")
  @Transactional
  public Store patch(@PathParam("id") Long id, StorePatchRequest request) {
    if (request == null || (request.name == null && request.quantityProductsInStock == null)) {
      throw new WebApplicationException("At least one Store field must be provided.", 422);
    }
    if (request.name != null && request.name.isBlank()) {
      throw new WebApplicationException("Store Name cannot be blank.", 422);
    }

    Store entity = findStore(id);
    if (request.name != null) {
      entity.name = request.name;
    }
    if (request.quantityProductsInStock != null) {
      if (request.quantityProductsInStock < 0) {
        throw new WebApplicationException("Stock quantity cannot be negative.", 422);
      }
      entity.quantityProductsInStock = request.quantityProductsInStock;
    }
    storeChangedEvents.fire(new StoreChangedEvent(
            StoreChangedEvent.Operation.UPDATED, StoreSnapshot.from(entity)));
    return entity;
  }

  @DELETE
  @Path("{id}")
  @Transactional
  public Response delete(@PathParam("id") Long id) {
    Store entity = findStore(id);
    StoreSnapshot snapshot = StoreSnapshot.from(entity);
    entity.delete();
    storeChangedEvents.fire(new StoreChangedEvent(StoreChangedEvent.Operation.DELETED, snapshot));
    return Response.noContent().build();
  }

  private Store findStore(Long id) {
    Store entity = Store.findById(id);
    if (entity == null) {
      throw new WebApplicationException("Store with id of " + id + " does not exist.", 404);
    }
    return entity;
  }

  public static class StorePatchRequest {
    public String name;
    public Integer quantityProductsInStock;
  }

  @Provider
  public static class ErrorMapper implements ExceptionMapper<Exception> {
    @Inject ObjectMapper objectMapper;

    @Override
    public Response toResponse(Exception exception) {
      LOGGER.error("Failed to handle request", exception);
      int code = exception instanceof WebApplicationException
              ? ((WebApplicationException) exception).getResponse().getStatus() : 500;
      ObjectNode exceptionJson = objectMapper.createObjectNode();
      exceptionJson.put("exceptionType", exception.getClass().getName());
      exceptionJson.put("code", code);
      if (exception.getMessage() != null) exceptionJson.put("error", exception.getMessage());
      return Response.status(code).entity(exceptionJson).build();
    }
  }
}
