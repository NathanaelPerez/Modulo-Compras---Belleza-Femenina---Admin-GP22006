package Unitarias;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginYIrAComprasTest extends BaseTest {

    @Test
    public void loginYIrACompras() {

        // Va directo a la sección de Compras
        driver.get(BASE + "/compras");

        // Espera a que se vea el botón de nueva compra
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("a.btn.btnNuevaCompra")
        ));

        System.out.println("✅ Página de Compras cargada correctamente");

        // Verifica que esté en la ruta correcta, si la ruta es correcta el test pasa sino el test falla 
        Assert.assertTrue(driver.getCurrentUrl().contains("/compras"));
    }
}
