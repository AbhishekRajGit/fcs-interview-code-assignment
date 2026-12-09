package com.fulfilment.application.monolith.fulfilment;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;

@QuarkusTest
public class FulfilmentAssignmentResourceTest {

    @Test
    void createsAndListsFulfilmentAssignment() {
        String body = "{\"productId\":1,\"storeId\":1,\"businessUnitCode\":\"MWH.001\"}";
        given().contentType(ContentType.JSON).body(body).when().post("/fulfilment")
                .then().statusCode(201).body("warehouseBusinessUnitCode", equalTo("MWH.001"));
        given().when().get("/fulfilment/store/1").then().statusCode(200)
                .body(containsString("MWH.001"));
    }

    @Test
    void rejectsMissingEntities() {
        String body = "{\"productId\":999999,\"storeId\":1,\"businessUnitCode\":\"MWH.001\"}";
        given().contentType(ContentType.JSON).body(body).when().post("/fulfilment").then().statusCode(404);
    }
}
