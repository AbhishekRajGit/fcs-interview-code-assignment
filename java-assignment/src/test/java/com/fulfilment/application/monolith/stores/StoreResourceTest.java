package com.fulfilment.application.monolith.stores;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@QuarkusTest
public class StoreResourceTest {
    @Test
    void createsAndUpdatesStore() {
        String name = "TEST-" + System.nanoTime();
        String createBody = "{\"name\":\"" + name + "\",\"quantityProductsInStock\":5}";
        long id = given().contentType(ContentType.JSON).body(createBody).when().post("/store")
                .then().statusCode(201).extract().jsonPath().getLong("id");

        String updateBody = "{\"name\":\"" + name + "-UPDATED\",\"quantityProductsInStock\":7}";
        given().contentType(ContentType.JSON).body(updateBody).when().put("/store/" + id)
                .then().statusCode(200).body("name", equalTo(name + "-UPDATED"))
                .body("quantityProductsInStock", equalTo(7));

        String patchBody = "{\"name\":\"" + name + "-PATCHED\"}";
        given().contentType(ContentType.JSON).body(patchBody).when().patch("/store/" + id)
                .then().statusCode(200).body("name", equalTo(name + "-PATCHED"));
        given().when().get("/store/" + id).then().statusCode(200);
        given().when().delete("/store/" + id).then().statusCode(204);
        given().when().get("/store/" + id).then().statusCode(404);
    }


    @Test
    void patchCanSetStockQuantityToZero() {
        String name = "PATCH-ZERO-" + System.nanoTime();
        long id = given().contentType(ContentType.JSON)
                .body("{\"name\":\"" + name + "\",\"quantityProductsInStock\":4}")
                .when().post("/store")
                .then().statusCode(201).extract().jsonPath().getLong("id");

        given().contentType(ContentType.JSON)
                .body("{\"quantityProductsInStock\":0}")
                .when().patch("/store/" + id)
                .then().statusCode(200)
                .body("quantityProductsInStock", equalTo(0));

        given().when().delete("/store/" + id).then().statusCode(204);
    }

    @Test
    void returnsNotFoundForMissingStore() {

        given()
                .when()
                .get("/store/999999999")
                .then()
                .statusCode(404);

        given()
                .contentType(ContentType.JSON)
                .body("{\"name\":\"Missing\"}")
                .when()
                .put("/store/999999999")
                .then()
                .statusCode(404);

        given()
                .when()
                .delete("/store/999999999")
                .then()
                .statusCode(404);
    }


    @Test
    void rejectsStoreWithBlankName() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"name\":\"  \",\"quantityProductsInStock\":5}")
                .when()
                .post("/store")
                .then()
                .statusCode(422);
    }

    @Test
    void rejectsStoreWithIdInCreateRequest() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"id\":100,\"name\":\"INVALID\",\"quantityProductsInStock\":5}")
                .when()
                .post("/store")
                .then()
                .statusCode(422);
    }

    @Test
    void rejectsPatchWithNegativeStock() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"quantityProductsInStock\":-1}")
                .when()
                .patch("/store/1")
                .then()
                .statusCode(422);
    }

    @Test
    void rejectsPatchWithEmptyRequest() {
        given()
                .contentType(ContentType.JSON)
                .body("{}")
                .when()
                .patch("/store/1")
                .then()
                .statusCode(422);
    }

}
