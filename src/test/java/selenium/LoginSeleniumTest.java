package selenium;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class LoginSeleniumTest {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeAll
    void setupClass() {
        // Si besoin, préciser le chemin de chromedriver :
        // System.setProperty("webdriver.chrome.driver", "C:/path/to/chromedriver.exe");

        driver = new ChromeDriver();
        // ⚠ Ici c'est juste Duration.ofSeconds(10), pas "seconds: 10"
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterAll
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void studentCanLoginWithValidCredentials() {
        // 1) Ouvrir la page de login (frontend React)
        driver.get("http://localhost:3000/login");

        // 2) Récupérer les champs email / password
        WebElement emailInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("input[type='email']")
                )
        );

        WebElement passwordInput = driver.findElement(
                By.cssSelector("input[type='password']")
        );

        WebElement submitButton = driver.findElement(
                By.cssSelector("button[type='submit']")
        );

        // 3) Remplir les champs
        emailInput.clear();
        emailInput.sendKeys("ayoub@enicar.ucar.tn");   // mettre un email valide

        passwordInput.clear();
        passwordInput.sendKeys("123456");       // mettre le bon mot de passe

        // 4) Cliquer sur "Se connecter"
        submitButton.click();

        // 5) Attendre la redirection vers /dashboard/profile
        wait.until(ExpectedConditions.urlContains("/dashboard/profile"));

        // 6) Vérifier que l’URL contient /dashboard/profile
        String currentUrl = driver.getCurrentUrl();
        Assertions.assertTrue(currentUrl.contains("/dashboard/profile"),
                "L'URL après connexion devrait contenir /dashboard/profile, mais c'est : " + currentUrl);
    }

    @Test
void studentCannotLoginWithWrongPassword() {
    // 1) Aller sur la page de login
    driver.get("http://localhost:3000/login");

    WebElement emailInput = wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("input[type='email']")
            )
    );

    WebElement passwordInput = driver.findElement(
            By.cssSelector("input[type='password']")
    );

    WebElement submitButton = driver.findElement(
            By.cssSelector("button[type='submit']")
    );

    // 2) Entrer un email valide mais un mauvais mot de passe
    emailInput.clear();
    emailInput.sendKeys("a@enicar.ucar.tn");   // email existant

    passwordInput.clear();
    passwordInput.sendKeys("WrongPassword123!");

    submitButton.click();

    // 3) Attendre un peu que la page réagisse (erreur, pas de redirection)
    // On attend soit une erreur, soit la fin du traitement
    // Ici on peut juste attendre que l'URL se stabilise
    wait.until(driver -> !driver.getCurrentUrl().contains("/dashboard/profile"));

    // 4) Vérifier qu'on est TOUJOURS sur la page de login
    String currentUrl = driver.getCurrentUrl();
    Assertions.assertTrue(
            currentUrl.contains("/login"),
            "Après un mauvais mot de passe, on devrait rester sur /login, mais l'URL est : " + currentUrl
    );
}

}
