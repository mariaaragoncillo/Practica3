import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class ReservaIT {
    private WebDriver driver;

    @BeforeEach
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.setAcceptInsecureCerts(true); // Acepta el certificado HTTPS de GlassFish
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }

    @Test
    public void testReservaExitosaIT() throws Exception {
        driver.get("https://USUARIO:usuario123@localhost:8181/UCHotelesWeb/centralReservas.xhtml");

        // 1. Buscar Santander
        driver.findElement(By.id("formBusqueda:localidad")).clear();
        driver.findElement(By.id("formBusqueda:localidad")).sendKeys("Santander");
        driver.findElement(By.id("formBusqueda:botonBuscar")).click();

        // 2. Introducir fechas y ver disponibilidad
        driver.findElement(By.id("formListaHoteles:fechaEntrada")).clear();
        driver.findElement(By.id("formListaHoteles:fechaEntrada")).sendKeys("2027-12-20");
        driver.findElement(By.id("formListaHoteles:fechaSalida")).clear();
        driver.findElement(By.id("formListaHoteles:fechaSalida")).sendKeys("2027-12-22");        
        driver.findElement(By.xpath("//table[@id='formListaHoteles:tablaHoteles']/tbody/tr/td[4]/input")).click();

        // 3. Comprobar disponibilidad inicial (5 y 5) y seleccionar 1 y 1
        assertEquals("5", driver.findElement(By.xpath("//table[@id='formDisponibilidad:tablaDisponibilidad']/tbody/tr/td[2]")).getText());
        assertEquals("5", driver.findElement(By.xpath("//table[@id='formDisponibilidad:tablaDisponibilidad']/tbody/tr[2]/td[2]")).getText());

        driver.findElement(By.id("formDisponibilidad:tablaDisponibilidad:0:numHabitaciones")).clear();
        driver.findElement(By.id("formDisponibilidad:tablaDisponibilidad:0:numHabitaciones")).sendKeys("1");
        driver.findElement(By.id("formDisponibilidad:tablaDisponibilidad:1:numHabitaciones")).clear();
        driver.findElement(By.id("formDisponibilidad:tablaDisponibilidad:1:numHabitaciones")).sendKeys("1");
        driver.findElement(By.id("formDisponibilidad:botonReservar")).click();

        // 4. Comprobar importe y rellenar datos de pago
        assertEquals("El importe total sería: 300.0€", driver.findElement(By.xpath("//form[@id='formDatosReserva']/div[2]")).getText());
        driver.findElement(By.id("formDatosReserva:nombre")).clear();
        driver.findElement(By.id("formDatosReserva:nombre")).sendKeys("Maria");
        driver.findElement(By.id("formDatosReserva:dni")).clear();
        driver.findElement(By.id("formDatosReserva:dni")).sendKeys("12345678T");
        driver.findElement(By.id("formDatosReserva:numTarjeta")).clear();
        driver.findElement(By.id("formDatosReserva:numTarjeta")).sendKeys("123");
        driver.findElement(By.id("formDatosReserva:botonConfirmarReserva")).click();

        // 5. Verificar confirmación y guardar el ID de la reserva
        String textoConfirmacion = driver.findElement(By.cssSelector("div.success-box")).getText();
        Matcher matcher = Pattern.compile("Número Reserva (\\d+)").matcher(textoConfirmacion);
        assertTrue(matcher.find(), "No se mostró el número de reserva");
        long idReserva = Long.parseLong(matcher.group(1));

        // 6. Volver a buscar y comprobar que se han descontado (4 y 4)
        driver.findElement(By.id("formConfirmacion:botonCerrar")).click();
        driver.findElement(By.id("formBusqueda:localidad")).clear();
        driver.findElement(By.id("formBusqueda:localidad")).sendKeys("Santander");
        driver.findElement(By.id("formBusqueda:botonBuscar")).click();
        driver.findElement(By.id("formListaHoteles:fechaEntrada")).clear();
        driver.findElement(By.id("formListaHoteles:fechaEntrada")).sendKeys("2027-12-20");
        driver.findElement(By.id("formListaHoteles:fechaSalida")).clear();
        driver.findElement(By.id("formListaHoteles:fechaSalida")).sendKeys("2027-12-22");
        driver.findElement(By.xpath("//table[@id='formListaHoteles:tablaHoteles']/tbody/tr/td[4]/input")).click();

        assertEquals("4", driver.findElement(By.xpath("//table[@id='formDisponibilidad:tablaDisponibilidad']/tbody/tr/td[2]")).getText());
        assertEquals("4", driver.findElement(By.xpath("//table[@id='formDisponibilidad:tablaDisponibilidad']/tbody/tr[2]/td[2]")).getText());

        // 7. Verificar en MySQL que la reserva persiste en estado CONFIRMADA
        String url = "jdbc:mysql://localhost:3306/UCHoteles";
        String user = "root";
        String pass = "admin";

        try (Connection conn = DriverManager.getConnection(url, user, pass);
             PreparedStatement ps = conn.prepareStatement("SELECT estado FROM reservas WHERE id = ?")) {
            ps.setLong(1, idReserva);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "La reserva no existe en la base de datos");
                assertEquals("CONFIRMADA", rs.getString("estado"));
            }
        }
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}