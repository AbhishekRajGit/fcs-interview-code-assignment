package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@QuarkusTest
public class WarehouseResourceTest {
    @Test
    void createsRetrievesAndArchivesWarehouse() {
        String code = "TEST-" + System.nanoTime();
        String body = "{\"businessUnitCode\":\"" + code + "\",\"location\":\"AMSTERDAM-002\",\"capacity\":50,\"stock\":20}";

        given().contentType(ContentType.JSON).body(body).when().post("/warehouse")
                .then().statusCode(201).body("businessUnitCode", equalTo(code));

        given().when().get("/warehouse/" + code).then().statusCode(200)
                .body("businessUnitCode", equalTo(code)).body("stock", equalTo(20));

        given().when().delete("/warehouse/" + code).then().statusCode(204);
        given().when().get("/warehouse/" + code).then().statusCode(404);
    }

    @Test
    void rejectsInvalidWarehouseData() {
        String code = "BAD-" + System.nanoTime();
        String body = "{\"businessUnitCode\":\"" + code + "\",\"location\":\"AMSTERDAM-002\",\"capacity\":10,\"stock\":11}";
        given().contentType(ContentType.JSON).body(body).when().post("/warehouse").then().statusCode(400);
    }

    @Test
    void replacesWarehouseAndPreservesBusinessUnitCode() {
        String body = "{\"businessUnitCode\":\"MWH.001\",\"location\":\"ZWOLLE-001\",\"capacity\":40,\"stock\":10}";
        given().contentType(ContentType.JSON).body(body).when()
                .post("/warehouse/MWH.001/replacement").then().statusCode(200)
                .body("businessUnitCode", equalTo("MWH.001"))
                .body("capacity", equalTo(40));
        given().when().get("/warehouse/MWH.001").then().statusCode(200)
                .body("stock", equalTo(10));
    }

    @Test
    void returnsNotFoundForUnknownWarehouse() {
        given().when().get("/warehouse/NO-SUCH-WAREHOUSE").then().statusCode(404);
        given().when().delete("/warehouse/NO-SUCH-WAREHOUSE").then().statusCode(404);
    }
}
