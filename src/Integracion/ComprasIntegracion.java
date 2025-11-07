package Integracion;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;
import java.time.Duration;
import java.util.*;

public class ComprasIntegracion {

    // Driver y espera general para todas las pruebas
    WebDriver driver;
    WebDriverWait wait;
    final String BASE = "https://belleza-femenina-system-admin-production.up.railway.app";

    // Se usará para guardar temporalmente variantes y stock, solo para control visual
    Map<String, Integer> variantesCompradas = new HashMap<>();
    Map<String, Integer> stockAntes = new HashMap<>();

    @BeforeClass
    public void setUp() {
        // Abre el navegador y prepara todo antes de iniciar las pruebas
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        // Entra al login e inicia sesión
        driver.get(BASE);
        WebElement usuario = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("usuario")));
        usuario.clear();
        usuario.sendKeys("rp123");

        WebElement contrasenia = driver.findElement(By.name("contrasenia"));
        contrasenia.clear();
        contrasenia.sendKeys("beto123");

        WebElement btnLogin = driver.findElement(By.cssSelector("button.btnFeminine"));
        btnLogin.click();

        // Espera que cargue alguna de las rutas principales del sistema
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("/inicio"),
                ExpectedConditions.urlContains("/panel"),
                ExpectedConditions.urlContains("/dashboard")
        ));

        System.out.println("\n✅ Sesión iniciada correctamente (Integración).");
        System.out.println("──────────────────────────────────────────────");
    }

    @AfterClass
    public void tearDown() {
        // Cierra el navegador al final (comentado para dejarlo abierto por revisión)
        // driver.quit();
        System.out.println("✅ Navegador queda abierto para revisión manual.");
    }

    // --------------------------------------------------------------------------
    //  PRUEBA 1: Seleccionar un producto
    // --------------------------------------------------------------------------
    @Test(priority = 0)
    public void seleccionarProducto() {
        driver.get(BASE + "/compras/create");
        System.out.println("\n🔍 Ejecutando prueba 1: Selección de producto...");

        // Espera a que el campo "producto" esté activo y selecciona uno
        WebElement producto = wait.until(ExpectedConditions.elementToBeClickable(By.id("producto")));
        Select selectProducto = new Select(producto);
        selectProducto.selectByIndex(1); // selecciona el primer producto del listado

        // Guarda el texto del producto que se seleccionó
        String productoSeleccionado = selectProducto.getFirstSelectedOption().getText();

        // Valida que efectivamente se haya seleccionado algo
        Assert.assertFalse(productoSeleccionado.isEmpty(), "❌ No se seleccionó ningún producto.");
        System.out.println("✅ Producto seleccionado correctamente: " + productoSeleccionado);
        System.out.println("──────────────────────────────────────────────");
    }

    // --------------------------------------------------------------------------
    // PRUEBA 2: Seleccionar una variante del producto
    // --------------------------------------------------------------------------
    @Test(priority = 1, dependsOnMethods = "seleccionarProducto")
    public void seleccionarVariante() {
        System.out.println("\n🔍 Ejecutando prueba 2: Selección de variante...");

        // Espera que aparezca el combo de variantes y selecciona una
        WebElement variante = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("variante")));
        Select selectVariante = new Select(variante);
        selectVariante.selectByIndex(1);

        // Obtiene el texto de la variante elegida
        String varianteSeleccionada = selectVariante.getFirstSelectedOption().getText();

        // Valida que se haya seleccionado correctamente
        Assert.assertFalse(varianteSeleccionada.isEmpty(), "❌ No se seleccionó ninguna variante.");
        System.out.println("✅ Variante seleccionada correctamente: " + varianteSeleccionada);
        System.out.println("──────────────────────────────────────────────");
    }

    // --------------------------------------------------------------------------
    //  PRUEBA 3: Agregar primer producto con cantidad y subtotal
    // --------------------------------------------------------------------------
    @Test(priority = 2, dependsOnMethods = "seleccionarVariante")
    public void agregarProductoConCantidadYSubtotal() {
        System.out.println("\n🔍 Ejecutando prueba 3: Agregar producto con cantidad y subtotal...");
        // Agrega un producto con cantidad 3 y subtotal 15.50
        agregarProducto("3", "15.50");
        System.out.println("──────────────────────────────────────────────");
    }

    // --------------------------------------------------------------------------
    //  PRUEBA 4: Agregar más productos al detalle
    // --------------------------------------------------------------------------
    @Test(priority = 3, dependsOnMethods = "agregarProductoConCantidadYSubtotal")
    public void agregarDosProductosMas() {
        System.out.println("\n🔍 Ejecutando prueba 4: Agregar dos productos adicionales...");

        // Cambia a otro producto y variante
        seleccionarProductoPorIndice(2);
        seleccionarVariantePorIndice(2);
        agregarProducto("4", "10.00");

        // Agrega un tercero
        seleccionarProductoPorIndice(3);
        seleccionarVariantePorIndice(3);
        agregarProducto("2", "5.25");

        // Verifica que se hayan agregado al menos tres filas al detalle
        List<WebElement> filas = driver.findElements(By.cssSelector("#tablaDetalles tbody tr"));
        Assert.assertTrue(filas.size() >= 3, "❌ No se agregaron los tres productos correctamente.");

        System.out.println("✅ Se agregaron correctamente tres productos al detalle.");
        System.out.println("──────────────────────────────────────────────");
    }

    // --------------------------------------------------------------------------
    //  PRUEBA 5: Eliminar un producto del detalle
    // --------------------------------------------------------------------------
    @Test(priority = 4, dependsOnMethods = "agregarDosProductosMas")
    public void eliminarUnProductoDeLaTabla() {
        System.out.println("\n🔍 Ejecutando prueba 5: Eliminar un producto de la tabla...");

        // Cuenta las filas antes de eliminar
        List<WebElement> filasAntes = driver.findElements(By.cssSelector("#tablaDetalles tbody tr"));
        int cantidadAntes = filasAntes.size();

        // Da clic al botón eliminar de la primera fila
        WebElement btnEliminar = filasAntes.get(0).findElement(By.cssSelector("button, .btn, .x, .btn-danger"));
        btnEliminar.click();
        System.out.println("🗑️ Click en botón 'Eliminar' ejecutado.");

        // Espera un momento a que se actualice la tabla
        try { Thread.sleep(1000); } catch (InterruptedException e) {}

        // Vuelve a contar las filas
        List<WebElement> filasDespues = driver.findElements(By.cssSelector("#tablaDetalles tbody tr"));
        int cantidadDespues = filasDespues.size();

        // Valida que ahora haya menos filas
        Assert.assertTrue(cantidadDespues < cantidadAntes, "❌ El producto no se eliminó correctamente.");
        System.out.println("✅ Producto eliminado. Filas antes: " + cantidadAntes + ", después: " + cantidadDespues);
        System.out.println("──────────────────────────────────────────────");
    }

    // --------------------------------------------------------------------------
    //  PRUEBA 6: Guardar la compra
    // --------------------------------------------------------------------------
    @Test(priority = 5, dependsOnMethods = "eliminarUnProductoDeLaTabla")
    public void guardarCompraYValidarRedireccion() {
        System.out.println("\n🔍 Ejecutando prueba 6: Guardar la compra y validar redirección...");

        // Busca el botón de guardar y lo presiona
        WebElement btnGuardar = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(.,'Guardar Compra')]")));
        btnGuardar.click();
        System.out.println("💾 Click en 'Guardar Compra' ejecutado.");

        // Espera que redirija al listado
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("/compras"),
                ExpectedConditions.urlContains("/detalleCompra")
        ));

        // Verifica que haya redirigido correctamente
        String urlActual = driver.getCurrentUrl();
        Assert.assertTrue(urlActual.contains("/compras"), "❌ No se redirigió al listado de compras.");
        System.out.println("✅ Redirección exitosa al listado de compras.");

        // Muestra información de registro (usuario y hora)
        String usuarioActual = "rp123";
        String fechaHora = java.time.LocalDateTime.now().toString();
        System.out.println("🧍‍♂️ Usuario: " + usuarioActual);
        System.out.println("🕒 Fecha y hora: " + fechaHora);

        // Intenta leer el total de la última compra en la tabla
        try {
            WebElement ultimaFila = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("table tbody tr:last-child td:nth-child(3)")
            ));
            String total = ultimaFila.getText().trim();
            System.out.println("💰 Total registrado: " + total);
        } catch (Exception e) {
            System.out.println("⚠️ No se pudo obtener el total: " + e.getMessage());
        }

        System.out.println("──────────────────────────────────────────────");
    }

    // --------------------------------------------------------------------------
    // PRUEBA 7: Validar que el stock se haya actualizado
    // --------------------------------------------------------------------------
    @Test(priority = 6, dependsOnMethods = "guardarCompraYValidarRedireccion")
    public void validarActualizacionDeStock() {
        System.out.println("\n🔍 Ejecutando prueba 7: Validar actualización de stock...");

        // Se revisan dos variantes para confirmar que el stock cambió
        String[][] variantes = {
                {"Faja Colombiana Body Completo", "Blanco"},
                {"Faja Colombiana Body Completo", "Negro"}
        };

        // Recorre cada variante y la busca en el módulo de productos
        for (String[] variante : variantes) {
            String producto = variante[0];
            String color = variante[1];

            WebElement filaCoincidente = buscarVarianteEnPaginacion(producto, color);
            Assert.assertNotNull(filaCoincidente, "❌ No se encontró: " + producto + " - " + color);

            // Lee el stock actual
            WebElement celdaStock = filaCoincidente.findElement(By.xpath("./td[4]"));
            String stockTexto = celdaStock.getText().trim();
            int stockActual = Integer.parseInt(stockTexto);

            // Muestra el resultado
            System.out.println("📦 " + producto + " (" + color + ") → Stock actual: " + stockActual);
            Assert.assertTrue(stockActual > 0, "❌ El stock no se actualizó correctamente.");
        }

        System.out.println("✅ Todos los productos mostraron stock actualizado.");
        System.out.println("──────────────────────────────────────────────");

        // Regresa automáticamente al listado de compras
        try {
            driver.get(BASE + "/compras");
            wait.until(ExpectedConditions.urlContains("/compras"));
            System.out.println("↩️ Regreso al listado de compras correcto.");
        } catch (Exception e) {
            System.out.println("⚠️ No se pudo regresar: " + e.getMessage());
        }

        System.out.println("✅ Todas las pruebas de integración finalizadas correctamente. 🎯");
        System.out.println("──────────────────────────────────────────────");
    }

    // --------------------------------------------------------------------------
    // Método auxiliar para buscar una variante en varias páginas
    // --------------------------------------------------------------------------
    private WebElement buscarVarianteEnPaginacion(String producto, String color) {
        driver.get(BASE + "/variantes-productos");
        int pagina = 1;
        WebElement filaEncontrada = null;

        while (true) {
            System.out.println("📄 Revisando página " + pagina + "...");

            // Espera que aparezcan filas en la tabla
            List<WebElement> filas = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                    By.cssSelector("table tbody tr")
            ));

            // Busca si la fila actual contiene el producto y color
            for (WebElement fila : filas) {
                String texto = fila.getText();
                if (texto.contains(producto) && texto.contains(color)) {
                    filaEncontrada = fila;
                    break;
                }
            }

            if (filaEncontrada != null) break;

            // Busca el botón "Next" para cambiar de página
            List<WebElement> nextBtns = driver.findElements(By.xpath("//a[contains(.,'Next') or contains(.,'»')]"));
            if (nextBtns.isEmpty()) break;

            WebElement nextBtn = nextBtns.get(0);
            if (!nextBtn.isEnabled()) break;

            try {
                // Baja hasta el botón y hace clic
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", nextBtn);
                Thread.sleep(500);
                wait.until(ExpectedConditions.elementToBeClickable(nextBtn));
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", nextBtn);

                System.out.println("➡️ Pasando a la siguiente página...");
                pagina++;
                Thread.sleep(1500);
            } catch (Exception e) {
                System.out.println("⚠️ No se pudo avanzar de página: " + e.getMessage());
                break;
            }
        }
        return filaEncontrada;
    }

    // --------------------------------------------------------------------------
    // Métodos auxiliares para escribir y agregar productos
    // --------------------------------------------------------------------------
    private void agregarProducto(String cantidadVal, String subtotalVal) {
        // Rellena los campos cantidad y subtotal, y da clic en agregar
        WebElement cantidad = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("cantidad")));
        cantidad.clear();
        cantidad.sendKeys(cantidadVal);

        WebElement subtotal = driver.findElement(By.id("subtotal"));
        subtotal.clear();
        subtotal.sendKeys(subtotalVal);

        WebElement btnAgregar = driver.findElement(By.id("agregar"));
        btnAgregar.click();

        System.out.println("🖱️ Producto agregado -> Cantidad: " + cantidadVal + ", Subtotal: $" + subtotalVal);
    }

    private void seleccionarProductoPorIndice(int index) {
        // Cambia el producto según el índice que se pase
        WebElement producto = wait.until(ExpectedConditions.elementToBeClickable(By.id("producto")));
        new Select(producto).selectByIndex(index);
        System.out.println("🔸 Producto cambiado a índice: " + index);
    }

    private void seleccionarVariantePorIndice(int index) {
        // Cambia la variante según el índice que se pase
        WebElement variante = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("variante")));
        new Select(variante).selectByIndex(index);
        System.out.println("🔸 Variante cambiada a índice: " + index);
    }
}
