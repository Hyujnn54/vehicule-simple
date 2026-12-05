package com.autoloc.vehicule;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class VehiculeApiIntegrationTest {

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void detailAndSearchEndpointsReturnDtosAndJoinData() throws Exception {
        ResponseEntity<String> detail = rest.getForEntity("/api/vehicules/1", String.class);
        assertThat(detail.getStatusCode()).isEqualTo(HttpStatus.OK);

        JsonNode response = objectMapper.readTree(detail.getBody());
        assertThat(response.get("agenceNom").asText()).isEqualTo("AutoLoc Tunis Centre");
        assertThat(response.get("equipements").size()).isEqualTo(2);
        assertThat(response.has("reservations")).isFalse();
        assertThat(response.has("agence")).isFalse();

        ResponseEntity<String> search = rest.getForEntity("/api/vehicules/ville/Tunis", String.class);
        assertThat(search.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(objectMapper.readTree(search.getBody()).size()).isEqualTo(2);
    }

    @Test
    void validationAndAgencyLookupReturnExpectedErrors() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String invalidRequest = """
                {
                  "immatriculation": "bad",
                  "marque": " ",
                  "modele": "Clio",
                  "categorie": null,
                  "tarifJournalier": -1,
                  "agenceId": 1
                }
                """;
        ResponseEntity<String> invalid = rest.postForEntity("/api/vehicules",
                new HttpEntity<>(invalidRequest, headers), String.class);
        assertThat(invalid.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(invalid.getBody()).contains("immatriculation", "marque", "categorie", "tarifJournalier");

        String missingAgencyRequest = """
                {
                  "immatriculation": "120TU9999",
                  "marque": "Renault",
                  "modele": "Clio",
                  "categorie": "CITADINE",
                  "tarifJournalier": 45.00,
                  "agenceId": 999
                }
                """;
        ResponseEntity<String> missingAgency = rest.postForEntity("/api/vehicules",
                new HttpEntity<>(missingAgencyRequest, headers), String.class);
        assertThat(missingAgency.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void validCreationReturnsCreatedAndSwaggerIsAvailable() {
        String request = """
                {
                  "immatriculation": "120TU9998",
                  "marque": "Renault",
                  "modele": "Clio",
                  "categorie": "CITADINE",
                  "tarifJournalier": 45.00,
                  "agenceId": 1
                }
                """;
        ResponseEntity<String> created = rest.postForEntity("/api/vehicules",
                new HttpEntity<>(request, jsonHeaders()), String.class);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getBody()).contains("\"statut\":\"DISPONIBLE\"", "AutoLoc Tunis Centre");
        assertThat(created.getHeaders().getLocation()).isNotNull();

        ResponseEntity<String> swagger = rest.exchange("/v3/api-docs", HttpMethod.GET, null, String.class);
        assertThat(swagger.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(swagger.getBody()).contains("/api/vehicules");
    }

    private HttpHeaders jsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }
}
