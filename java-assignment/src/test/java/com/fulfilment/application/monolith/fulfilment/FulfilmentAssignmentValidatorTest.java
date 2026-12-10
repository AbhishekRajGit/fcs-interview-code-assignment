package com.fulfilment.application.monolith.fulfilment;

import com.fulfilment.application.monolith.fulfilment.domain.validator.FulfilmentAssignmentValidator;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FulfilmentAssignmentValidatorTest {
    private final FulfilmentAssignmentValidator validator =
            new FulfilmentAssignmentValidator();

    @Test
    void rejectsMissingRequestFields() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> validator.validateRequest(null, 1L, "WH-1"));
        assertEquals(400, exception.getResponse().getStatus());
    }

    @Test
    void rejectsDuplicateAssignment() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> validator.validateNotDuplicate(true));
        assertEquals(409, exception.getResponse().getStatus());
    }

    @Test
    void rejectsEachFulfilmentLimitAtItsBoundary() {
        assertEquals(400, assertThrows(WebApplicationException.class,
                () -> validator.validateProductWarehouseLimit(2))
                .getResponse().getStatus());
        assertEquals(400, assertThrows(WebApplicationException.class,
                () -> validator.validateStoreWarehouseLimit(3))
                .getResponse().getStatus());
        assertEquals(400, assertThrows(WebApplicationException.class,
                () -> validator.validateWarehouseProductLimit(5))
                .getResponse().getStatus());
    }

    @Test
    void acceptsCountsBelowTheLimits() {
        assertDoesNotThrow(() -> validator.validateProductWarehouseLimit(1));
        assertDoesNotThrow(() -> validator.validateStoreWarehouseLimit(2));
        assertDoesNotThrow(() -> validator.validateWarehouseProductLimit(4));
    }
}
