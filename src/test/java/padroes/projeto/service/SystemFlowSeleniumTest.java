package padroes.projeto.service;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes de Sistema (CT15–CT18)")
public class SystemFlowSeleniumTest {

    private WebDriver driver;
    private Path downloadDir;
    private WebDriverWait wait;
    private final long uiDelayMs = Long.parseLong(System.getProperty("ui.delay", "0"));

    @BeforeEach
    void setup() throws Exception {
        downloadDir = Files.createTempDirectory("downloads-e2e");

        ChromeOptions options = new ChromeOptions();
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1366,900");
        options.setExperimentalOption("prefs", java.util.Map.of(
                "download.default_directory", downloadDir.toAbsolutePath().toString(),
                "download.prompt_for_download", false,
                "download.directory_upgrade", true,
                "safebrowsing.enabled", true
        ));
        driver = new ChromeDriver(options);
        driver.get(getFrontendIndexFileUrl());
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void tearDown() throws Exception {
        if (driver != null) driver.quit();
        if (downloadDir != null) {
            try (var s = Files.list(downloadDir)) {
                s.forEach(p -> { try { Files.deleteIfExists(p); } catch (Exception ignored) {} });
            } catch (Exception ignored) {}
            try { Files.deleteIfExists(downloadDir); } catch (Exception ignored) {}
        }
    }

    private String getFrontendIndexFileUrl() throws Exception {
        URL res = getClass().getClassLoader().getResource("frontend/index.html");
        assertNotNull(res, "Arquivo frontend/index.html não encontrado.");
        return Paths.get(res.toURI()).toUri().toString();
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

    private boolean waitForFile(String fileName, int timeoutSeconds) throws Exception {
        for (int i = 0; i < timeoutSeconds * 10; i++) {
            try (var stream = Files.list(downloadDir)) {
                boolean ok = stream.anyMatch(p -> {
                    try {
                        return p.getFileName().toString().equals(fileName) && Files.exists(p) && Files.size(p) >= 0;
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
                if (ok) return true;
            }
            Thread.sleep(100);
        }
        return false;
    }

    @Test
    @DisplayName("CT15 - Cadastro, Login e acesso ao Dashboard")
    void ct15_fluxoCompletoCadastroLoginDashboard() {
        typeSlow(driver.findElement(By.id("regNome")), "Teste");
        typeSlow(driver.findElement(By.id("regEmail")), "teste@mail.com");
        typeSlow(driver.findElement(By.id("regLogin")), "teste");
        typeSlow(driver.findElement(By.id("regSenha")), "Senha123");
        driver.findElement(By.id("btnRegistrar")).click();

        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("regMsg"), "Usuário cadastrado com sucesso."));
        assertTrue(driver.findElement(By.id("regMsg")).getText().contains("Usuário cadastrado com sucesso."));

        // 2) Fazer login
        typeSlow(driver.findElement(By.id("loginUser")), "teste");
        typeSlow(driver.findElement(By.id("loginPass")), "Senha123");
        driver.findElement(By.id("btnLogin")).click();

        // 3) Acessar dashboard (aguarda ficar visível)
        WebElement dash = driver.findElement(By.id("secDashboard"));
        wait.until(ExpectedConditions.visibilityOf(dash));
        assertTrue(dash.isDisplayed(), "Dashboard deveria estar visível.");

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("welcome")));
        assertTrue(driver.findElement(By.id("welcome")).getText().contains("Bem-vindo, Teste"));
    }

    @Test
    @DisplayName("CT16 - Criar tarefa e marcar como concluída")
    void ct16_criarEConcluirTarefa() {
        typeSlow(driver.findElement(By.id("regNome")), "User");
        typeSlow(driver.findElement(By.id("regEmail")), "user@mail.com");
        typeSlow(driver.findElement(By.id("regLogin")), "user");
        typeSlow(driver.findElement(By.id("regSenha")), "Senha123");
        driver.findElement(By.id("btnRegistrar")).click();

        typeSlow(driver.findElement(By.id("loginUser")), "user");
        typeSlow(driver.findElement(By.id("loginPass")), "Senha123");
        driver.findElement(By.id("btnLogin")).click();

        WebElement titulo = driver.findElement(By.id("titulo"));
        WebElement btnCriar = driver.findElement(By.id("btnCriar"));
        titulo.clear();
        typeSlow(titulo, "Implementar API");
        assertNull(btnCriar.getAttribute("disabled"));
        WebElement assignee = driver.findElement(By.id("assigneeId"));
        assignee.clear();
        typeSlow(assignee, "2");
        btnCriar.click();
        wait.until(ExpectedConditions.textMatches(By.id("taskMsg"), java.util.regex.Pattern.compile("Tarefa criada \\(ID \\d+\\)\\.")));
        assertTrue(driver.findElement(By.id("taskMsg")).getText().contains("Tarefa criada (ID"));

        // Recupera o ID para concluir
        String createdMsg = driver.findElement(By.id("taskMsg")).getText();
        String idStr = createdMsg.replaceAll(".*ID\\s*(\\d+).*", "$1");
        WebElement done = driver.findElement(By.id("taskIdDone"));
        done.clear();
        typeSlow(done, idStr);

        // 2) Marcar como Concluída
        driver.findElement(By.id("btnConcluir")).click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("taskMsg"), "marcada como concluída."));
        assertTrue(driver.findElement(By.id("taskMsg")).getText().contains("marcada como concluída."));

        // Verifica tabela de tarefas
        WebElement table = driver.findElement(By.id("tblTasks"));
        wait.until(ExpectedConditions.visibilityOf(table));
        String tableText = table.getText();
        assertTrue(tableText.contains("Implementar API"));
        assertTrue(tableText.contains("CONCLUIDA"));
    }

    @Test
    @DisplayName("CT17 - Gerar relatório por usuário (assignee)")
    void ct17_relatorioPorUsuarioAtribuido() {
        // Login e criar 2 tarefas (assignee=2)
        typeSlow(driver.findElement(By.id("regNome")), "Owner");
        typeSlow(driver.findElement(By.id("regEmail")), "owner@mail.com");
        typeSlow(driver.findElement(By.id("regLogin")), "owner");
        typeSlow(driver.findElement(By.id("regSenha")), "Senha123");
        driver.findElement(By.id("btnRegistrar")).click();

        typeSlow(driver.findElement(By.id("loginUser")), "owner");
        typeSlow(driver.findElement(By.id("loginPass")), "Senha123");
        driver.findElement(By.id("btnLogin")).click();

        WebElement titulo = driver.findElement(By.id("titulo"));
        WebElement btnCriar = driver.findElement(By.id("btnCriar"));
        WebElement assignee = driver.findElement(By.id("assigneeId"));

        // Tarefa 1
        titulo.clear(); typeSlow(titulo, "Revisar documento");
        assignee.clear(); typeSlow(assignee, "2");
        btnCriar.click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("taskMsg"), "Tarefa criada"));

        // Tarefa 2
        titulo.clear(); typeSlow(titulo, "Refatorar módulo");
        assignee.clear(); typeSlow(assignee, "2");
        btnCriar.click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("taskMsg"), "Tarefa criada"));

        // Gerar relatório para userId=2
        WebElement reportUserId = driver.findElement(By.id("reportUserId"));
        reportUserId.clear();
        typeSlow(reportUserId, "2");
        driver.findElement(By.id("btnGerarRelatorio")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("reportArea")));
        String json = driver.findElement(By.id("reportArea")).getText();
        assertTrue(json.contains("\"userId\": 2"));
        assertTrue(json.contains("Revisar documento"));
        assertTrue(json.contains("Refatorar módulo"));
    }

    @Test
    @DisplayName("CT18 - Exportar relatório em PDF")
    void ct18_exportarRelatorioPdf() throws Exception {
        typeSlow(driver.findElement(By.id("regNome")), "RelUser");
        typeSlow(driver.findElement(By.id("regEmail")), "rel@mail.com");
        typeSlow(driver.findElement(By.id("regLogin")), "rel");
        typeSlow(driver.findElement(By.id("regSenha")), "Senha123");
        driver.findElement(By.id("btnRegistrar")).click();

        typeSlow(driver.findElement(By.id("loginUser")), "rel");
        typeSlow(driver.findElement(By.id("loginPass")), "Senha123");
        driver.findElement(By.id("btnLogin")).click();

        WebElement titulo = driver.findElement(By.id("titulo"));
        WebElement btnCriar = driver.findElement(By.id("btnCriar"));
        WebElement assignee = driver.findElement(By.id("assigneeId"));

        titulo.clear(); typeSlow(titulo, "Documentar API");
        assignee.clear(); typeSlow(assignee, "2");
        btnCriar.click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("taskMsg"), "Tarefa criada"));

        // Gera relatório para userId=2
        WebElement reportUserId = driver.findElement(By.id("reportUserId"));
        reportUserId.clear();
        typeSlow(reportUserId, "2");
        driver.findElement(By.id("btnGerarRelatorio")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("reportArea")));
        assertFalse(driver.findElement(By.id("reportArea")).getText().isBlank());

        // Exporta PDF
        driver.findElement(By.id("btnExportarPdf")).click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("exportMsg"), "Exportação iniciada"));
        assertTrue(driver.findElement(By.id("exportMsg")).getText().contains("Exportação iniciada"));

        // Aguarda arquivo relatorio.pdf aparecer no diretório de downloads
        boolean found = waitForFile("relatorio.pdf", 5);
        assertTrue(found, "Arquivo PDF deveria ter sido baixado.");
    }
}