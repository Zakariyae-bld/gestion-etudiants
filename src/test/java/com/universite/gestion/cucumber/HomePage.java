package com.universite.gestion.cucumber;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;

public class HomePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    public void ouvrir(String url) {
        driver.get(url);
    }

    public void ajouter(String nom, String email) {
        driver.findElement(By.id("nom")).sendKeys(nom);
        driver.findElement(By.id("email")).sendKeys(email);
        driver.findElement(By.id("ajouter")).click();
    }

    public List<String> noms() {
        return driver.findElements(By.cssSelector("#liste .etudiant"))
            .stream()
            .map(WebElement::getText)
            .toList();
    }

    public void verifierEtudiant(String nom) {
        wait.until(d -> noms().stream()
            .anyMatch(n -> n.contains(nom)));
    }

    public void verifierMessage(String message) {
        wait.until(d -> message.equals(
            d.findElement(By.id("message")).getText()));
    }

    public void recharger() {
        driver.navigate().refresh();
    }
}
