package io.quarkus.sample.superheroes.hero;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;

import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.jupiter.api.Test;

/**
 * Verifies rest-heroes uses quarkus-openapi-generator-server 2.26.0.
 */
class OpenApiGeneratorVersionTests {
	@Test
	void pomHasUpgradedOpenapiGeneratorVersion() throws Exception {
		var pomFile = new File("pom.xml");

		if (!pomFile.exists()) {
			pomFile = new File("rest-heroes/pom.xml");
		}

		assertThat(pomFile).exists();

		var doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(pomFile);
		var nodes = doc.getElementsByTagName("openapi-generator-server.version");

		assertThat(nodes.getLength()).isGreaterThan(0);
		assertThat(nodes.item(0).getTextContent().trim()).isEqualTo("2.26.0");
	}
}
