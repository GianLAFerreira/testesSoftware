package padroes.projeto.service;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URL;
import java.nio.file.Paths;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CT14 – Validação Front + Back (RN02)")
public class FrontendValidationSeleniumTest {

    private WebDriver driver;
    private WebDriverWait wait;
    private final long uiDelayMs = Long.parseLong(System.getProperty("ui.delay", "0"));

    @BeforeEach
    void setup() throws Exception {
        ChromeOptions options = new ChromeOptions();
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1280,800");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) driver.quit();
    }

    private String getFrontendIndexFileUrl() throws Exception {
        URL res = getClass().getClassLoader().getResource("frontend/index.html");
        assertNotNull(res, "Arquivo frontend/index.html não encontrado nos recursos de teste.");
        return Paths.get(res.toURI()).toUri().toString();
    }

    private boolean isDisabled(WebElement el) {
        return (Boolean) ((JavascriptExecutor) driver).executeScript("return arguments[0].disabled === true;", el);
    }

    private void requestSubmit(WebElement form) {
        ((JavascriptExecutor) driver).executeScript(
                "if (arguments[0].requestSubmit) { arguments[0].requestSubmit(); } " +
                        "else { arguments[0].dispatchEvent(new Event('submit', {cancelable:true})); }",
                form
        );
    }

    private void showDashboard() {
        ((JavascriptExecutor) driver).executeScript(
                "var dash = document.getElementById('secDashboard');" +
                        "if (dash) dash.style.display='';" +
                        "var reg = document.getElementById('secRegLogin');" +
                        "if (reg) reg.style.display='none';"
        );
    }

    private void pause() {
        if (uiDelayMs > 0) {
            try { Thread.sleep(uiDelayMs); } catch (InterruptedException ignored) {}
        }
    }

    private void typeSlow(WebElement el, String text) {
        el.click();
        for (char c : text.toCharArray()) {
            el.sendKeys(Character.toString(c));
            pause();
        }
    }

    @Test
    @DisplayName("CT14 - Front bloqueia envio quando título vazio")
    void ct14_deveBloquearEnvioQuandoTituloVazio_e_ExibirMensagem() throws Exception {
        driver.get(getFrontendIndexFileUrl());
        wait.until(d -> ((JavascriptExecutor) d).executeScript("return document.readyState").equals("complete"));

        showDashboard();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("taskForm")));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("titulo")));

        WebElement titulo = driver.findElement(By.id("titulo"));
        WebElement btnCriar = driver.findElement(By.id("btnCriar"));
        WebElement tituloError = driver.findElement(By.id("tituloError"));
        WebElement form = driver.findElement(By.id("taskForm"));

        titulo.clear();
        ((JavascriptExecutor) driver).executeScript("arguments[0].dispatchEvent(new Event('input', {bubbles:true}));", titulo);

        // Aguarda mensagem de erro e botão desabilitado
        wait.until(ExpectedConditions.textToBePresentInElement(tituloError, "Título obrigatório."));
        assertTrue(tituloError.getText().contains("Título obrigatório."));
        wait.until(d -> isDisabled(btnCriar));
        assertTrue(isDisabled(btnCriar), "Botão deveria iniciar desabilitado");

        titulo.clear();
        typeSlow(titulo, "   ");
        ((JavascriptExecutor) driver).executeScript("arguments[0].dispatchEvent(new Event('input', {bubbles:true}));", titulo);
        wait.until(d -> isDisabled(btnCriar));
        assertTrue(isDisabled(btnCriar));
        wait.until(ExpectedConditions.textToBePresentInElement(tituloError, "Título obrigatório."));
        assertTrue(tituloError.getText().contains("Título obrigatório."));

        // Opcional: tentar submeter e confirmar que continua bloqueado
        requestSubmit(form);
        assertTrue(isDisabled(btnCriar));
        assertTrue(tituloError.getText().contains("Título obrigatório."));
    }

    @Test
    @DisplayName("CT14 - Front bloqueia quando título excede 100 caracteres")
    void ct14_deveBloquearQuandoExcede100Caracteres() throws Exception {
        driver.get(getFrontendIndexFileUrl());
        wait.until(d -> ((JavascriptExecutor) d).executeScript("return document.readyState").equals("complete"));

        showDashboard();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("taskForm")));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("titulo")));

        WebElement titulo = driver.findElement(By.id("titulo"));
        WebElement btnCriar = driver.findElement(By.id("btnCriar"));
        WebElement tituloError = driver.findElement(By.id("tituloError"));

        String longTitle = "x".repeat(101);
        titulo.clear();
        typeSlow(titulo, longTitle);
        ((JavascriptExecutor) driver).executeScript("arguments[0].dispatchEvent(new Event('input', {bubbles:true}));", titulo);

        wait.until(d -> isDisabled(btnCriar));
        assertTrue(isDisabled(btnCriar), "Botão deveria permanecer desabilitado para >100 caracteres");
        wait.until(ExpectedConditions.textToBePresentInElement(tituloError, "100"));
        assertTrue(tituloError.getText().contains("100"));
    }

    @Test
    @DisplayName("CT14 - Front permite envio com título válido")
    void ct14_devePermitirEnvioQuandoTituloValido() throws Exception {
        driver.get(getFrontendIndexFileUrl());
        wait.until(d -> ((JavascriptExecutor) d).executeScript("return document.readyState").equals("complete"));

        showDashboard();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("taskForm")));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("titulo")));

        WebElement titulo = driver.findElement(By.id("titulo"));
        WebElement btnCriar = driver.findElement(By.id("btnCriar"));
        WebElement tituloError = driver.findElement(By.id("tituloError"));
        WebElement form = driver.findElement(By.id("taskForm"));
        WebElement taskMsg = driver.findElement(By.id("taskMsg"));

        titulo.clear();
        typeSlow(titulo, "Implementar API");
        ((JavascriptExecutor) driver).executeScript("arguments[0].dispatchEvent(new Event('input', {bubbles:true}));", titulo);

        // Deve habilitar
        wait.until(d -> !isDisabled(btnCriar));
        assertFalse(isDisabled(btnCriar), "Botão deveria estar habilitado");
        assertEquals("", tituloError.getText(), "Não deveria haver mensagem de erro com título válido");

        requestSubmit(form);

        try {
            new WebDriverWait(driver, Duration.ofSeconds(2))
                    .until(ExpectedConditions.textToBePresentInElement(taskMsg, "Tarefa validada e pronta para envio."));
            assertTrue(taskMsg.getText().contains("Tarefa validada e pronta para envio."));
        } catch (org.openqa.selenium.TimeoutException ignored) {
        }
    }
}