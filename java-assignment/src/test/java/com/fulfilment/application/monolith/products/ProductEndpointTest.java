package com.fulfilment.application.monolith.products;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.core.IsNot.not;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class ProductEndpointTest {

  @Test
  public void testCrudProduct() {
    final String name = "LIST-" + System.nanoTime();
    String body = "{\"name\":\"" + name + "\",\"stock\":1}";
    Long id = given().contentType("application/json").body(body).when().post("product")
            .then().statusCode(201).extract().jsonPath().getLong("id");
    given().when().get("product").then().statusCode(200).body(containsString(name));
    given().when().delete("product/" + id).then().statusCode(204);
    given().when().get("product").then().statusCode(200).body(not(containsString(name)));
  }

  @Test
  public void testCreateReadAndUpdateProduct() {
    String name = "TEST-" + System.nanoTime();
    String createBody = "{\"name\":\"" + name + "\",\"description\":\"initial\",\"price\":12.50,\"stock\":4}";
    Long id = given().contentType("application/json").body(createBody).when().post("product")
            .then().statusCode(201).extract().jsonPath().getLong("id");

    given().when().get("product/" + id).then().statusCode(200).body("name", containsString(name));

    String updateBody = "{\"name\":\"" + name + "-UPDATED\",\"description\":\"changed\",\"price\":15.00,\"stock\":8}";
    given().contentType("application/json").body(updateBody).when().put("product/" + id)
            .then().statusCode(200).body("name", containsString("UPDATED")).body("stock", org.hamcrest.Matchers.equalTo(8));

    given().when().delete("product/" + id).then().statusCode(204);
  }

  @Test
  public void testProductValidationAndNotFound() {
    given().when().get("product/999999999").then().statusCode(404);
    given().contentType("application/json").body("{\"id\":123,\"name\":\"INVALID\"}")
            .when().post("product").then().statusCode(422);
  }
}
