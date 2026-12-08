package io.quarkus.sample.superheroes.villain.rest;

import static io.restassured.RestAssured.*;
import static io.restassured.http.ContentType.*;
import static jakarta.ws.rs.core.Response.Status.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;

import io.quarkus.sample.superheroes.villain.Villain;
import io.quarkus.sample.superheroes.villain.service.VillainService;

import io.restassured.RestAssured;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.xml.sax.SAXException;

/**
 * Test to verify OpenAPI-generated endpoints work correctly after
 * upgrading quarkus-openapi-generator-server from 2.24.0 to 2.25.0.
 */
@QuarkusTest
class OpenApiGeneratorUpgradeTest {
	@InjectMock
	VillainService villainService;

	@BeforeAll
	static void beforeAll() {
		RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
	}

	@Test
	void pomHasCorrectOpenapiGeneratorVersion() throws Exception {
		var pomPath = "rest-villains/pom.xml";
		var pomFile = new java.io.File(pomPath);
		
		if (!pomFile.exists()) {
			// Try from project root
			pomFile = new java.io.File("pom.xml");
		}
		
		assertThat(pomFile)
			.as("POM file must exist")
			.exists();
		
		var factory = DocumentBuilderFactory.newInstance();
		var builder = factory.newDocumentBuilder();
		var doc = builder.parse(pomFile);
		
		var versionNodes = doc.getElementsByTagName("openapi-generator-server.version");
		assertThat(versionNodes.getLength())
			.as("POM must have openapi-generator-server.version property")
			.isGreaterThan(0);
		
		var version = versionNodes.item(0).getTextContent();
		assertThat(version).isEqualTo("2.25.0");
	}

	@Test
	void getAllVillainsReturnsJsonArray() {
		var villain1 = new Villain();
		villain1.id = 1L;
		villain1.name = "Dr. Evil";
		villain1.level = 10;

		var villain2 = new Villain();
		villain2.id = 2L;
		villain2.name = "The Joker";
		villain2.level = 15;

		when(this.villainService.findAllVillains())
			.thenReturn(List.of(villain1, villain2));

		get("/api/villains")
			.then()
				.statusCode(OK.getStatusCode())
				.contentType(JSON)
				.body("$", hasSize(2))
				.body("[0].name", equalTo("Dr. Evil"))
				.body("[1].name", equalTo("The Joker"));

		verify(this.villainService).findAllVillains();
		verifyNoMoreInteractions(this.villainService);
	}

	@Test
	void getRandomVillainReturnsVillainWithNonBlankName() {
		var villain = new Villain();
		villain.id = 42L;
		villain.name = "Thanos";
		villain.otherName = "The Mad Titan";
		villain.level = 20;
		villain.powers = "Infinity Stones";

		when(this.villainService.findRandomVillain())
			.thenReturn(Optional.of(villain));

		var returnedVillain = get("/api/villains/random")
			.then()
				.statusCode(OK.getStatusCode())
				.contentType(JSON)
				.extract().as(Villain.class);

		assertThat(returnedVillain)
			.isNotNull()
			.extracting(v -> v.name)
			.isNotNull()
			.asString()
			.isNotBlank();

		verify(this.villainService).findRandomVillain();
		verifyNoMoreInteractions(this.villainService);
	}
}
