// package qtriptest.APITests;
// import io.restassured.http.ContentType;
// import io.restassured.module.jsv.JsonSchemaValidator;
// import io.restassured.path.json.JsonPath;
// import io.restassured.response.ResponseBody;
// import org.json.JSONObject;
// import org.testng.Assert;
// import org.testng.annotations.*;
// import org.testng.asserts.SoftAssert;
// import io.restassured.http.Method;
// import io.restassured.response.Response;
// import io.restassured.specification.RequestSpecification;
// import io.restassured.RestAssured;

// import java.io.File;
// import java.util.LinkedHashMap;
// import java.util.UUID;
// public class testCase_API_02 {





// }

//Version 1.1

package qtriptest.APITests;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchema;

public class testCase_API_02 {

    @Test(groups = {"API Tests"})
    public void TestCase02() {

        // Base URL
        RestAssured.baseURI = "https://qtrip-backend.labs.crio.do";

        // -------------------------------------------------------
        // STEP 1: SEARCH FOR CITY "beng"
        // -------------------------------------------------------

        Response response =
                RestAssured
                        .given()
                        .queryParam("q", "beng")
                        .when()
                        .get("/api/v1/cities")
                        .then()
                        .extract()
                        .response();

        System.out.println("SEARCH CITY RESPONSE:");
        System.out.println(response.asPrettyString());


        // -------------------------------------------------------
        // STEP 2: VALIDATE STATUS CODE
        // -------------------------------------------------------

        Assert.assertEquals(
                response.statusCode(),
                200,
                "Search City API should return status code 200"
        );


        // -------------------------------------------------------
        // STEP 3: VALIDATE NUMBER OF RESULTS
        // -------------------------------------------------------

        int resultCount = response.jsonPath().getList("$").size();

        Assert.assertEquals(
                resultCount,
                1,
                "Search result should contain exactly 1 city"
        );


        // -------------------------------------------------------
        // STEP 4: VALIDATE DESCRIPTION
        // -------------------------------------------------------

        String description =
                response.jsonPath().getString("[0].description");

        Assert.assertNotNull(
                description,
                "Description should not be null"
        );

        Assert.assertTrue(
                description.contains("100+ Places"),
                "Description should contain '100+ Places'"
        );


        // -------------------------------------------------------
        // STEP 5: VALIDATE CITY
        // -------------------------------------------------------

        String city =
                response.jsonPath().getString("[0].city");

        Assert.assertEquals(
                city,
                "Bengaluru",
                "Expected city should be Bengaluru"
        );


        // -------------------------------------------------------
        // STEP 6: JSON SCHEMA VALIDATION
        // -------------------------------------------------------

        String citySchema =
                "{"
                + "\"type\":\"array\","
                + "\"minItems\":1,"
                + "\"maxItems\":1,"
                + "\"items\":{"
                +     "\"type\":\"object\","
                +     "\"required\":[\"id\",\"city\",\"description\",\"image\"],"
                +     "\"properties\":{"
                +         "\"id\":{\"type\":\"string\"},"
                +         "\"city\":{\"type\":\"string\"},"
                +         "\"description\":{\"type\":\"string\"},"
                +         "\"image\":{\"type\":\"string\"}"
                +     "}"
                + "}"
                + "}";

        response
                .then()
                .assertThat()
                .body(matchesJsonSchema(citySchema));


        // -------------------------------------------------------
        // TEST RESULT
        // -------------------------------------------------------

        System.out.println("Status Code     : " + response.statusCode());
        System.out.println("Result Count    : " + resultCount);
        System.out.println("City            : " + city);
        System.out.println("Description     : " + description);
        System.out.println("Schema Validation: PASSED");

        System.out.println("TEST CASE 02 PASSED");
    }
}
