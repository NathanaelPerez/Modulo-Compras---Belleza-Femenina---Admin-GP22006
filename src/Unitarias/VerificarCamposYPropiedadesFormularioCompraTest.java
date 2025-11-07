package Unitarias;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.Test;

public class VerificarCamposYPropiedadesFormularioCompraTest extends BaseTest {

    @Test
    public void verificarCamposYPropiedadesFormularioCompra() {
        // Entra al formulario de nueva compra
        driver.get(BASE + "/compras/create");

        // Verifica que el formulario esté cargado
        WebElement form = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("formCompra")));
        Assert.assertTrue(form.isDisplayed(), "❌ El formulario de registro no está visible");
        System.out.println("✅ Formulario cargado correctamente");

        // Campo fecha
        WebElement fecha = driver.findElement(By.name("fecha"));
        Assert.assertTrue(fecha.isDisplayed(), "❌ Campo Fecha no visible");
        Assert.assertEquals(fecha.getAttribute("type"), "date");
        Assert.assertEquals(fecha.getAttribute("readonly"), "true");
        System.out.println("✔️ Campo Fecha verificado correctamente");

        // Campo producto
        WebElement producto = driver.findElement(By.id("producto"));
        Assert.assertTrue(producto.isDisplayed());
        Assert.assertEquals(producto.getTagName(), "select");
        System.out.println("✔️ Campo Producto verificado correctamente");

        // Campo variante
        WebElement variante = driver.findElement(By.id("variante"));
        Assert.assertTrue(variante.isDisplayed());
        Assert.assertEquals(variante.getTagName(), "select");
        System.out.println("✔️ Campo Variante verificado correctamente");

        // Campo cantidad
        WebElement cantidad = driver.findElement(By.id("cantidad"));
        Assert.assertTrue(cantidad.isDisplayed());
        Assert.assertEquals(cantidad.getAttribute("type"), "number");
        Assert.assertEquals(cantidad.getAttribute("min"), "1");
        System.out.println("✔️ Campo Cantidad verificado correctamente");

        // Campo subtotal
        WebElement subtotal = driver.findElement(By.id("subtotal"));
        Assert.assertTrue(subtotal.isDisplayed());
        Assert.assertEquals(subtotal.getAttribute("type"), "number");
        Assert.assertEquals(subtotal.getAttribute("step"), "0.01");
        System.out.println("✔️ Campo Subtotal verificado correctamente");

        // Botón agregar
        WebElement btnAgregar = driver.findElement(By.id("agregar"));
        Assert.assertTrue(btnAgregar.isDisplayed());
        Assert.assertEquals(btnAgregar.getText().trim(), "Agregar");
        System.out.println("✔️ Botón Agregar verificado correctamente");

        // Campo total
        WebElement total = driver.findElement(By.id("total"));
        Assert.assertTrue(total.isDisplayed());
        Assert.assertEquals(total.getAttribute("readonly"), "true");
        Assert.assertEquals(total.getAttribute("value"), "0.00");
        System.out.println("✔️ Campo Total verificado correctamente");

        // Botón guardar compra
        WebElement btnGuardar = driver.findElement(By.xpath("//button[contains(.,'Guardar Compra')]"));
        Assert.assertTrue(btnGuardar.isDisplayed());
        Assert.assertEquals(btnGuardar.getTagName(), "button");
        System.out.println("✔️ Botón Guardar Compra verificado correctamente");

        System.out.println("✅ Todos los campos y propiedades del formulario fueron verificados exitosamente.");
    }
}
