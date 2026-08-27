// package qtriptest.APITests;

// import io.restassured.RestAssured;
// import io.restassured.http.ContentType;
// import io.restassured.path.json.JsonPath;
// import io.restassured.response.Response;
// import io.restassured.specification.RequestSpecification;
// import org.json.JSONObject;
// import org.testng.Assert;
// import org.testng.annotations.Test;

// import java.util.UUID;

// public class testCase_API_04 {
//     }

package qtriptest.APITests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.Test;

public class testCase_API_04 {

    @Test(groups = {"API Tests"})
    public void TestCase04() {

        RestAssured.baseURI =
                "https://qtrip-backend.labs.crio.do";

        // Generate a unique email
        String email =
                "qtrip_duplicate_" +
                System.currentTimeMillis() +
                "@gmail.com";

        String password = "password123";

        // Create registration request body
        JSONObject registerBody = new JSONObject();

        registerBody.put("email", email);
        registerBody.put("password", password);
        registerBody.put(
                "confirmpassword",
                password
        );


        // ==============================================
        // STEP 1: FIRST REGISTRATION
        // ==============================================

        Response firstRegisterResponse =
                RestAssured
                        .given()
                        .contentType(ContentType.JSON)
                        .body(registerBody.toString())
                        .when()
                        .post("/api/v1/register")
                        .then()
                        .extract()
                        .response();

        System.out.println(
                "\nFIRST REGISTRATION RESPONSE:"
        );

        System.out.println(
                firstRegisterResponse.asPrettyString()
        );


        // First registration should succeed
        Assert.assertEquals(
                firstRegisterResponse.statusCode(),
                201,
                "First registration should be successful"
        );


        // ==============================================
        // STEP 2: REGISTER SAME USER AGAIN
        // ==============================================

        Response secondRegisterResponse =
                RestAssured
                        .given()
                        .contentType(ContentType.JSON)
                        .body(registerBody.toString())
                        .when()
                        .post("/api/v1/register")
                        .then()
                        .extract()
                        .response();

        System.out.println(
                "\nSECOND REGISTRATION RESPONSE:"
        );

        System.out.println(
                secondRegisterResponse.asPrettyString()
        );


        // ==============================================
        // VALIDATION 1
        // Second registration should return 400
        // ==============================================

        Assert.assertEquals(
                secondRegisterResponse.statusCode(),
                400,
                "Second registration should return 400"
        );


        // ==============================================
        // VALIDATION 2
        // Message should contain Email already exists
        // ==============================================

        String message =
                secondRegisterResponse
                        .jsonPath()
                        .getString("message");

        Assert.assertNotNull(
                message,
                "Message should be present"
        );

        Assert.assertTrue(
                message.contains("Email already exists"),
                "Response should contain 'Email already exists'"
        );


        // ==============================================
        // RESULT
        // ==============================================

        System.out.println(
                "\n------------------------------"
        );

        System.out.println(
                "TEST CASE 04 PASSED"
        );

        System.out.println(
                "------------------------------"
        );

        System.out.println(
                "First Registration Status  : "
                        + firstRegisterResponse.statusCode()
        );

        System.out.println(
                "Second Registration Status : "
                        + secondRegisterResponse.statusCode()
        );

        System.out.println(
                "Error Message               : "
                        + message
        );
    }
}

  

