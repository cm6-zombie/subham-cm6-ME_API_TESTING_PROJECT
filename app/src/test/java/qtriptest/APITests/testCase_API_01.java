// package qtriptest.APITests;
// import io.restassured.http.ContentType;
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
// import java.util.UUID;



// public class testCase_API_01 {
    
   
// }
//Version 1.0

package qtriptest.APITests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.Test;

public class testCase_API_01 {

    @Test(groups = {"API Tests"})
    public void TestCase01() {

        // Base URL
        RestAssured.baseURI = "https://qtrip-backend.labs.crio.do";

        // Generate unique user so registration does not fail
        String email = "qtrip_" + System.currentTimeMillis() + "@gmail.com";
        String password = "password123";

        // -------------------------------------------------------
        // STEP 1: REGISTER NEW USER
        // -------------------------------------------------------

        JSONObject registerBody = new JSONObject();

        registerBody.put("email", email);
        registerBody.put("password", password);
        registerBody.put("confirmpassword", password);

        Response registerResponse =
                RestAssured
                        .given()
                        .contentType(ContentType.JSON)
                        .body(registerBody.toString())
                        .when()
                        .post("/api/v1/register")
                        .then()
                        .extract()
                        .response();

        System.out.println("REGISTER RESPONSE:");
        System.out.println(registerResponse.asPrettyString());

        // Validate Register API status code
        Assert.assertEquals(
                registerResponse.statusCode(),
                201,
                "User registration failed"
        );

        System.out.println("User registered successfully");


        // -------------------------------------------------------
        // STEP 2: LOGIN WITH REGISTERED USER
        // -------------------------------------------------------

        JSONObject loginBody = new JSONObject();

        loginBody.put("email", email);
        loginBody.put("password", password);

        Response loginResponse =
                RestAssured
                        .given()
                        .contentType(ContentType.JSON)
                        .body(loginBody.toString())
                        .when()
                        .post("/api/v1/login")
                        .then()
                        .extract()
                        .response();

        System.out.println("LOGIN RESPONSE:");
        System.out.println(loginResponse.asPrettyString());

        // Validate Login API status code
        Assert.assertEquals(
                loginResponse.statusCode(),
                201,
                "Login failed"
        );


        // -------------------------------------------------------
        // STEP 3: VALIDATE LOGIN RESPONSE
        // -------------------------------------------------------

        boolean success =
                loginResponse.jsonPath().getBoolean("success");

        String token =
                loginResponse.jsonPath().getString("data.token");

        String userId =
                loginResponse.jsonPath().getString("data.id");

        Assert.assertTrue(
                success,
                "Login success should be true"
        );

        Assert.assertNotNull(
                token,
                "Token should be returned after login"
        );

        Assert.assertFalse(
                token.isEmpty(),
                "Token should not be empty"
        );

        Assert.assertNotNull(
                userId,
                "User ID should be returned after login"
        );

        Assert.assertFalse(
                userId.isEmpty(),
                "User ID should not be empty"
        );


        // -------------------------------------------------------
        // TEST RESULT
        // -------------------------------------------------------

        System.out.println("Login successful");
        System.out.println("Email   : " + email);
        System.out.println("User ID : " + userId);
        System.out.println("Token   : " + token);

        System.out.println("TEST CASE 01 PASSED");
    }
}
