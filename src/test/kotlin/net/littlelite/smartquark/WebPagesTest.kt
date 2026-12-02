/*
 * The SmartQuark Project
 * Copyright (c) Alessio Saltarin, 2021-26
 * This software is licensed under MIT License
 * See LICENSE
 */

package net.littlelite.smartquark

import io.quarkus.test.junit.QuarkusTest
import io.restassured.RestAssured.given
import org.hamcrest.CoreMatchers.containsString
import org.hamcrest.CoreMatchers.not
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@QuarkusTest
@DisplayName("Web Pages")
class WebPagesTest {

    @Test
    @DisplayName("should render home page with Scalar documentation link")
    fun testHomePage() {
        given()
            .`when`().get("/")
            .then()
            .statusCode(200)
            .contentType("text/html")
            .body(containsString("/scalar"))
            .body(containsString("Scalar"))
            .body(not(containsString("/q/swagger-ui")))
    }

    @Test
    @DisplayName("should render Scalar documentation page")
    fun testScalarPage() {
        given()
            .`when`().get("/scalar")
            .then()
            .statusCode(200)
            .contentType("text/html")
            .body(containsString("@scalar/api-reference"))
            .body(containsString("/q/openapi"))
            .body(containsString("light-mode"))
            .body(containsString("Rubik"))
    }

    @Test
    @DisplayName("should have Swagger UI disabled")
    fun testSwaggerUiDisabled() {
        given()
            .`when`().get("/q/swagger-ui")
            .then()
            .statusCode(404)
    }

    @Test
    @DisplayName("should test GraphQL UI endpoint and assets")
    fun testGraphQLUi() {
        given()
            .redirects().follow(false)
            .`when`().get("/q/graphql-ui")
            .then()
            .statusCode(302)
            .header("Location", containsString("/q/graphql-ui/"))

        given()
            .`when`().get("/q/graphql-ui/")
            .then()
            .statusCode(200)
            .contentType("text/html")
            .body(containsString("SmallRye GraphQL"))
            .body(containsString("graphiql"))
            .body(containsString("render.js"))

        given()
            .`when`().get("/q/graphql-ui/render.js")
            .then()
            .statusCode(200)

        given()
            .`when`().get("/q/graphql-ui/graphiql-style.css")
            .then()
            .statusCode(200)

        given()
            .`when`().get("/q/graphql-ui/style.css")
            .then()
            .statusCode(200)
    }
}
