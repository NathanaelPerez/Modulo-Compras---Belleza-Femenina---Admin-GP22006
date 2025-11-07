package Unitarias;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.Test;

public class AbrirFormularioNuevaCompraTest extends BaseTest {

    @Test
    public void abrirFormularioNuevaCompra() {
        // Entra a la página de compras
        driver.get(BASE + "/compras");

        // Espera hasta que el botón de nueva compra se pueda dar click
        WebElement btnNuevaCompra = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("a.btn.btnNuevaCompra")
        ));

        // Da click en el botón de "Nueva Compra"
        btnNuevaCompra.click();
        System.out.println("🖱️ Click en 'Nueva Compra' ejecutado");

        // Espera hasta que cambie la URL al formulario de creación
        wait.until(ExpectedConditions.urlContains("/compras/create"));

        // Verifica que la redirección haya sido correcta
        Assert.assertTrue(driver.getCurrentUrl().contains("/compras/create"),
                "❌ No redirigió correctamente al formulario de nueva compra");

        System.out.println("✅ Redirección al formulario de Nueva Compra exitosa");
    }
}
