package com.universite.gestion.cucumber;

import com.universite.gestion.model.Etudiant;
import com.universite.gestion.repository.EtudiantRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.fr.*;
import java.net.URI;
import java.net.http.*;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import static org.junit.jupiter.api.Assertions.*;

public class ApiSteps {

    @Autowired
    private EtudiantRepository repository;

    @Autowired
    private ObjectMapper mapper;

    @Value("${local.server.port}")
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();
    private HttpResponse<String> reponse;

    @Soit("aucun étudiant n'est enregistré")
    public void aucunEtudiant() {
        repository.deleteAll();
    }

    @Soit("l'étudiant {string} avec l'email {string} existe")
    public void etudiantExiste(String nom, String email) {
        repository.save(new Etudiant(nom, email));
    }

    @Quand("j'ajoute l'étudiant {string} avec l'email {string}")
    public void ajouterEtudiant(String nom, String email) throws Exception {
        String json = mapper.writeValueAsString(
            Map.of("nom", nom, "email", email));

        HttpRequest requete = HttpRequest.newBuilder(
            URI.create("http://localhost:" + port + "/api/etudiants"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();

        reponse = client.send(
            requete, HttpResponse.BodyHandlers.ofString());
    }

    @Quand("je supprime l'étudiant d'email {string}")
    public void supprimerEtudiant(String email) throws Exception {
        Long id = repository.findByEmail(email).orElseThrow().getId();

        HttpRequest requete = HttpRequest.newBuilder(
            URI.create("http://localhost:" + port + "/api/etudiants/" + id))
            .DELETE()
            .build();

        reponse = client.send(
            requete, HttpResponse.BodyHandlers.ofString());
    }

    @Alors("la réponse a le code {int}")
    public void verifierCode(int code) {
        assertEquals(code, reponse.statusCode());
    }

    @Alors("le message d'erreur est {string}")
    public void verifierMessage(String message) throws Exception {
        assertEquals(message,
            mapper.readTree(reponse.body()).get("message").asText());
    }

    @Alors("la liste contient {int} étudiant(s)")
    public void verifierListe(int attendu) {
        assertEquals(attendu, repository.count());
    }
@Alors("l'inscription est refusée car l'email est déjà utilisé")
public void inscriptionRefuseeDoublon() throws Exception {
    verifierCode(409);
    verifierMessage("Cet email est déjà utilisé");
}
}