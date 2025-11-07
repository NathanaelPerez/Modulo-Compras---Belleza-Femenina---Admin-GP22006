package Unitarias;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.Test;

public class VolverAlListadoDeComprasDesdeDetalleTest extends BaseTest {

    @Test
    public void volverAlListadoDeComprasDesdeDetalle() {
        // Entra al detalle de una compra específica
        driver.get(BASE + "/detalleCompra/1");

        // Espera a que se cargue la vista de detalle
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'Detalle') or contains(text(),'Producto')]")
        ));
        System.out.println("✅ Vista de detalle cargada correctamente.");

        // Busca el botón de volver
        WebElement btnVolver = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(.,'Volver') or contains(@class,'btnVolver') or contains(@href,'compras')]")
        ));
        Assert.assertTrue(btnVolver.isDisplayed(), "❌ Botón Volver no visible.");
        System.out.println("🖱️ Botón 'Volver' localizado correctamente.");

        // Baja hasta el botón y da click
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", btnVolver);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btnVolver);

        // Espera a que redirija al listado
        wait.until(ExpectedConditions.urlContains("/compras"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/compras"),
                "❌ No redirigió correctamente al listado de compras.");

        System.out.println("✅ Redirección exitosa al listado de compras.");
    }
}
