package Unitarias;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.Test;

public class AbrirDetalleCompraTest extends BaseTest {

    @Test
    public void abrirDetalleCompra() {
        // Entra a la página de compras
        driver.get(BASE + "/compras");
        pausa(2);

        // Espera a que haya al menos una fila en la tabla
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(By.xpath("//table//tr"), 1));
        pausa(1);

        // Busca el botón de detalle en la segunda fila, se le cambia de acuerdo la fila que quieras
        WebElement botonDetalle = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("(//table//a[contains(.,'Detalle') or contains(.,'detalle')])[2]")
        ));

        // Baja hasta el botón para asegurarse que se vea
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", botonDetalle);
        pausa(1);

        // Da click con JavaScript por si el botón está cubierto
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", botonDetalle);
        System.out.println("🖱️ Click en botón 'Detalle' ejecutado correctamente.");
        pausa(1);

        // Espera a que cargue la página del detalle
        wait.until(ExpectedConditions.or(
            ExpectedConditions.urlContains("/compras/"),
            ExpectedConditions.urlContains("/detalleCompra/")
        ));

        // Verifica que haya redirigido bien
        Assert.assertTrue(
            driver.getCurrentUrl().contains("/compras/") || driver.getCurrentUrl().contains("/detalleCompra/"),
            "❌ No redirigió correctamente al detalle de compra."
        );

        System.out.println("✅ Redirección al detalle de compra exitosa.");
        pausa(1);
    }
}
