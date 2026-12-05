package com.universite.gestion.cucumber;

import io.cucumber.java.*;
import io.cucumber.java.fr.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.remote.RemoteWebDriver;
import java.net.URI;
import org.springframework.beans.factory.annotation.Value;

public class UiSteps {

    @Value("${local.server.port}")
    private int port;

    private WebDriver driver;
    private HomePage page;

    @Before("@ui or @smoke")
    public void ouvrirLeNavigateur() throws Exception {
        ChromeOptions options = new ChromeOptions();

        if (!"false".equals(System.getProperty("headless"))) {
            options.addArguments("--headless=new");
        }

        options.addArguments("--no-sandbox",
            "--disable-dev-shm-usage", "--window-size=1280,900");

        String grid = System.getProperty("selenium.url");
        driver = grid == null
            ? new ChromeDriver(options)
            : new RemoteWebDriver(URI.create(grid).toURL(), options);
        page = new HomePage(driver);
    }

    @After("@ui or @smoke")
    public void fermerLeNavigateur(Scenario scenario) {
        if (driver == null) return;

        try {
            if (scenario.isFailed()) {
                scenario.attach(
                    ((TakesScreenshot) driver)
                        .getScreenshotAs(OutputType.BYTES),
                    "image/png", "capture-echec");
            }
        } finally {
            driver.quit();
        }
    }

    @Soit("je suis sur la page d'accueil")
    public void ouvrirAccueil() {
        String externe = System.getProperty("app.baseUrl");
        String host = System.getProperty("selenium.url") == null
            ? "localhost" : "host.docker.internal";
        page.ouvrir(externe != null ? externe : "http://" + host + ":" + port);
    }

    @Quand("j'ajoute depuis l'interface l'étudiant {string} avec l'email {string}")
    public void ajouter(String nom, String email) {
        page.ajouter(nom, email);
    }

    @Alors("l'étudiant {string} apparaît dans la liste affichée")
    public void verifierEtudiant(String nom) {
        page.verifierEtudiant(nom);
    }

    @Alors("le message affiché est {string}")
    public void verifierMessage(String message) {
        page.verifierMessage(message);
    }

    @Quand("je recharge la page")
    public void recharger() {
        page.recharger();
    }
}