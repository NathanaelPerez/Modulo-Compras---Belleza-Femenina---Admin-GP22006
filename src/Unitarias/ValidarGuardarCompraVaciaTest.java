package Unitarias;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ValidarGuardarCompraVaciaTest extends BaseTest {

    @Test
    public void validarGuardarCompraVacia() {
        // Entra al formulario de nueva compra
        driver.get(BASE + "/compras/create");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("formCompra")));

        // Da click en el botón de guardar sin llenar nada
        WebElement btnGuardar = driver.findElement(By.xpath("//button[contains(.,'Guardar Compra')]"));
        btnGuardar.click();

        // Espera un momento para ver si redirige
        try { Thread.sleep(1500); } catch (InterruptedException e) { e.printStackTrace(); }

        // Si redirige, hay un fallo (debería validar en backend)
        if (driver.getCurrentUrl().contains("/compras")) {
            System.out.println("⚠️ El formulario redirigió aunque estaba vacío (debe validarse en backend).");
            Assert.fail("❌ El formulario permitió guardar con campos vacíos.");
        } else {
            // Si no redirige, está bien
            System.out.println("✅ El formulario no permitió guardar sin completar los campos obligatorios.");
        }
    }
}
