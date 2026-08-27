// package qtriptest.APITests;

// import io.restassured.RestAssured;
// import io.restassured.http.ContentType;
// import io.restassured.module.jsv.JsonSchemaValidator;
// import io.restassured.path.json.JsonPath;
// import io.restassured.response.Response;
// import io.restassured.specification.RequestSpecification;
// import org.json.JSONObject;
// import org.openqa.selenium.json.Json;
// import org.testng.Assert;
// import org.testng.annotations.Test;

// import java.io.File;
// import java.util.LinkedHashMap;
// import java.util.UUID;

// public class testCase_API_03 {
// }

package qtriptest.APITests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class testCase_API_03 {

    @Test(groups = {"API Tests"})
    public void TestCase03() {

        RestAssured.baseURI = "https://qtrip-backend.labs.crio.do";

        // Generate unique user
        String email =
                "qtrip_booking_" + System.currentTimeMillis() + "@gmail.com";

        String password = "password123";

        // Use a future booking date
        String bookingDate =
                LocalDate.now().plusDays(7).toString();


        // =====================================================
        // STEP 1: REGISTER NEW USER
        // =====================================================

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

        System.out.println("\nREGISTER RESPONSE:");
        System.out.println(registerResponse.asPrettyString());

        Assert.assertEquals(
                registerResponse.statusCode(),
                201,
                "Registration failed"
        );


        // =====================================================
        // STEP 2: LOGIN USER
        // =====================================================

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

        System.out.println("\nLOGIN RESPONSE:");
        System.out.println(loginResponse.asPrettyString());

        Assert.assertEquals(
                loginResponse.statusCode(),
                201,
                "Login failed"
        );

        Boolean success =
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
                "Token should not be null"
        );

        Assert.assertNotNull(
                userId,
                "User ID should not be null"
        );


        // =====================================================
        // STEP 3: CREATE RESERVATION
        // =====================================================

        String adventureId = "2447910730";
        String travellerName = "Testuser";

        JSONObject bookingBody = new JSONObject();

        bookingBody.put("userId", userId);
        bookingBody.put("name", travellerName);
        bookingBody.put("date", bookingDate);
        bookingBody.put("person", "1");
        bookingBody.put("adventure", adventureId);

        Response bookingResponse =
                RestAssured
                        .given()
                        .contentType(ContentType.JSON)
                        .header(
                                "Authorization",
                                "Bearer " + token
                        )
                        .body(bookingBody.toString())
                        .when()
                        .post("/api/v1/reservations/new")
                        .then()
                        .extract()
                        .response();

        System.out.println("\nBOOKING RESPONSE:");
        System.out.println(bookingResponse.asPrettyString());


        // =====================================================
        // VALIDATION 1:
        // Booking API should return 200
        // =====================================================

        Assert.assertEquals(
                bookingResponse.statusCode(),
                200,
                "Booking was not successful"
        );


        // =====================================================
        // STEP 4: GET RESERVATIONS
        // =====================================================

        Response getReservationResponse =
                RestAssured
                        .given()
                        .header(
                                "Authorization",
                                "Bearer " + token
                        )
                        .queryParam("id", userId)
                        .when()
                        .get("/api/v1/reservations")
                        .then()
                        .extract()
                        .response();

        System.out.println("\nGET RESERVATIONS RESPONSE:");
        System.out.println(
                getReservationResponse.asPrettyString()
        );

        Assert.assertEquals(
                getReservationResponse.statusCode(),
                200,
                "GET Reservations API failed"
        );


        // =====================================================
        // VALIDATION 2:
        // Check if created reservation is present
        // =====================================================

        List<Map<String, Object>> reservations =
                getReservationResponse
                        .jsonPath()
                        .getList("$");

        Assert.assertNotNull(
                reservations,
                "Reservations list should not be null"
        );

        Assert.assertTrue(
                reservations.size() > 0,
                "Reservation list should not be empty"
        );

        boolean reservationFound = false;

        for (Map<String, Object> reservation : reservations) {

            String returnedUserId =
                    String.valueOf(
                            reservation.get("userId")
                    );

            String returnedAdventure =
                    String.valueOf(
                            reservation.get("adventure")
                    );

            String returnedDate =
                    String.valueOf(
                            reservation.get("date")
                    );

            if (
                    userId.equals(returnedUserId)
                    && adventureId.equals(returnedAdventure)
                    && bookingDate.equals(returnedDate)
            ) {

                reservationFound = true;
                break;
            }
        }

        Assert.assertTrue(
                reservationFound,
                "Created reservation was not found"
        );


        // =====================================================
        // TEST RESULT
        // =====================================================

        System.out.println("\n------------------------------");
        System.out.println("TEST CASE 03 PASSED");
        System.out.println("------------------------------");

        System.out.println(
                "Registration Status : "
                        + registerResponse.statusCode()
        );

        System.out.println(
                "Login Status        : "
                        + loginResponse.statusCode()
        );

        System.out.println(
                "Booking Status      : "
                        + bookingResponse.statusCode()
        );

        System.out.println(
                "GET Reservation     : "
                        + getReservationResponse.statusCode()
        );

        System.out.println(
                "Reservation Found   : "
                        + reservationFound
        );
    }
}
