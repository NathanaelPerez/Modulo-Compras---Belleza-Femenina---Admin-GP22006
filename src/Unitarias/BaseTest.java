package Unitarias;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.annotations.*;
import java.time.Duration;

public class BaseTest {

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected final String BASE = "https://belleza-femenina-system-admin-production.up.railway.app";

    @BeforeClass
    public void setUp() {
        // Abre el navegador y configura la espera
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        // Inicia sesión antes de empezar las pruebas
        iniciarSesion();
    }

    public void iniciarSesion() {
        driver.get(BASE);

        // Campo usuario
        WebElement usuario = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("usuario")));
        usuario.clear();
        usuario.sendKeys("rp123");

        // Campo contraseña
        WebElement contrasenia = driver.findElement(By.name("contrasenia"));
        contrasenia.clear();
        contrasenia.sendKeys("beto123");

        // Botón de inicio de sesión
        WebElement btnLogin = driver.findElement(By.cssSelector("button.btnFeminine, button[class*='btnFeminine']"));
        btnLogin.click();

        // Espera hasta que cargue el panel o dashboard
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("/inicio"),
                ExpectedConditions.urlContains("/panel"),
                ExpectedConditions.urlContains("/dashboard")
        ));

        System.out.println("✅ Sesión iniciada correctamente.");
    }

    // Pausa simple en segundos
    protected void pausa(int segundos) {
        try {
            Thread.sleep(segundos * 1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @AfterClass
    public void tearDown() {
        // driver.quit(); // Dejar abierto por si quiero revisar
        System.out.println("✅ Navegador queda abierto para inspección manual.");
    }
}
