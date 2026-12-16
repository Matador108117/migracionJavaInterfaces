package modelo;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlassFishFlowIT {
    private static final String AUTHORIZED_URL = "jdbc:postgresql://localhost:5432/migradbfinal";
    private static final String AUTHORIZED_USER = "migradb";
    private static final URI APPLICATION_ROOT =
            URI.create("http://localhost:8080/proyectoUII-1.0-SNAPSHOT/");
    private static final Pattern FORM_PATTERN =
            Pattern.compile("(?is)<form\\b([^>]*)>(.*?)</form>");
    private static final Pattern INPUT_PATTERN = Pattern.compile("(?is)<input\\b([^>]*)>");
    private static final Pattern IMAGE_PATTERN = Pattern.compile("(?is)<img\\b([^>]*)>");
    private static final Pattern TEXTAREA_PATTERN =
            Pattern.compile("(?is)<textarea\\b([^>]*)>(.*?)</textarea>");
    private static final Pattern ATTRIBUTE_PATTERN =
            Pattern.compile("(?is)([a-z_:][-a-z0-9_:.]*)\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)'|([^\\s>]+))");

    @Test
    void loginMaintainsCdiSessionAuthorizationAndLogoutInvalidatesIt() throws Exception {
        String username = "m5" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String password = "Pw" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String reportUsername = "r" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String reportPassword = "Pw" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String url = requiredEnvironmentValue("UII_TEST_JDBC_URL");
        String user = requiredEnvironmentValue("UII_TEST_JDBC_USER");
        String jdbcPassword = requiredEnvironmentValue("UII_TEST_JDBC_PASSWORD");
        assertEquals(AUTHORIZED_URL, url);
        assertEquals(AUTHORIZED_USER, user);

        long userCountBefore;
        long clientCountBefore;
        long articleCountBefore;
        String articleKey = "U" + UUID.randomUUID().toString().replace("-", "").substring(0, 6);
        try (Connection connection = connect(url, user, jdbcPassword)) {
            assertAuthorizedDatabase(connection);
            assertEquals(0, userCount(connection, username));
            assertEquals(0, userCount(connection, reportUsername));
            assertEquals(0, clientCount(connection, reportUsername));
            assertEquals(0, articleCount(connection, articleKey));
            userCountBefore = userCount(connection, null);
            clientCountBefore = clientCount(connection, null);
            articleCountBefore = articleCount(connection, null);
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO usuario (clave, psswd, tipo) VALUES (?, ?, 0)")) {
                statement.setString(1, username);
                statement.setString(2, password);
                assertEquals(1, statement.executeUpdate());
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO usuario (clave, psswd, tipo) VALUES (?, ?, 1)")) {
                statement.setString(1, reportUsername);
                statement.setString(2, reportPassword);
                assertEquals(1, statement.executeUpdate());
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO cliente (clave, nombreUsuario, apellidoP, apellidoM, telefonoF, telefonoC, correoE)"
                            + " VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                statement.setString(1, reportUsername);
                statement.setString(2, "UII Test");
                statement.setString(3, "Reporte");
                statement.setString(4, "Integracion");
                statement.setString(5, "5555555555");
                statement.setString(6, "5555555555");
                statement.setString(7, reportUsername + "@example.test");
                assertEquals(1, statement.executeUpdate());
            }
        }

        try {
            HttpClient client = HttpClient.newBuilder()
                    .cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL))
                    .followRedirects(HttpClient.Redirect.NORMAL)
                    .build();

            HttpResponse<String> anonymousEdit = get(client, "faces/articuloEdicion.xhtml");
            assertContains(anonymousEdit.body(), "Sección restringida");

            HttpResponse<String> loginPage = get(client, "faces/login.xhtml");
            assertContains(loginPage.body(), "Favor de ingresar sus datos");
            HtmlForm loginForm = findForm(loginPage.body(),
                    form -> form.values.keySet().stream().anyMatch(name -> name.endsWith(":txtCve")));
            loginForm.setFieldEndingWith(":txtCve", username);
            loginForm.setFieldEndingWith(":txtPwd", password);
            HttpResponse<String> loginResult = submit(client, loginForm, "Login");
            assertEquals(200, loginResult.statusCode());
            assertContains(loginResult.body(), "Logout");
            assertContains(loginResult.body(), username);

            HttpClient reportClient = HttpClient.newBuilder()
                    .cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL))
                    .followRedirects(HttpClient.Redirect.NORMAL)
                    .build();
            verifyReportDownload(reportClient, reportUsername, reportPassword);

            HttpResponse<String> index = get(client, "faces/index.xhtml");
            assertContains(index.body(), "Logout");
            assertContains(index.body(), username);
            assertRenderedImagesLoad(client, index.body());

            HttpResponse<String> catalog = get(client, "faces/consultarCatalogo.xhtml");
            assertEquals(200, catalog.statusCode());
            assertContains(catalog.body(), "Catálogo");
            assertContains(catalog.body(), "Agregar");
            assertContains(catalog.body(), "Modificar");
            assertContains(catalog.body(), "Eliminar");
            assertRenderedImagesLoad(client, catalog.body());

            HttpResponse<String> staticCatalog = get(client, "faces/consultarCatalogo_1.xhtml");
            assertContains(staticCatalog.body(), "Office 2010");
            assertRenderedImagesLoad(client, staticCatalog.body());

            HtmlForm modifyForm = findForm(catalog.body(),
                    form -> form.submitButtons.stream().anyMatch(button -> button.value.equals("Modificar")));
            HttpResponse<String> detailPage = submit(client, modifyForm, "Modificar");
            assertEquals(200, detailPage.statusCode());
            assertContains(detailPage.body(), "Clave:");
            assertRenderedImagesLoad(client, detailPage.body());

            catalog = get(client, "faces/consultarCatalogo.xhtml");

            HtmlForm catalogForm = findForm(catalog.body(),
                    form -> form.submitButtons.stream().anyMatch(button -> button.value.equals("Agregar")));
            HttpResponse<String> editPage = submit(client, catalogForm, "Agregar");
            assertEquals(200, editPage.statusCode());
            assertContains(editPage.body(), "Clave:");
            HtmlForm articleForm = findForm(editPage.body(),
                    form -> form.values.keySet().stream().anyMatch(name -> name.endsWith(":txtClave")));
            articleForm.setFieldEndingWith(":txtClave", articleKey);
            articleForm.setFieldEndingWith(":txtNombre", "MIG-07 UI regression article");
            articleForm.setFieldEndingWith(":txtMarca", "migration-test");
            articleForm.setFieldEndingWith(":txtCategoria", "test");
            articleForm.setFieldEndingWith(":txtPrecio", "1.25");
            articleForm.setFieldEndingWith(":txtExistencia", "2");
            articleForm.setFieldEndingWith(":txtFecha", LocalDate.now().plusDays(1).toString());
            articleForm.setFieldEndingWith(":txtRequisitosHW", "test");
            articleForm.setFieldEndingWith(":txtRequisitosSW", "test");
            articleForm.setFieldEndingWith(":txtDescripcion", "Temporary UI integration record");
            HttpResponse<String> addedArticle = submit(client, articleForm, "Agregar");
            assertEquals(200, addedArticle.statusCode());
            assertContains(addedArticle.body(), "MIG-07 UI regression article");
            assertContains(addedArticle.body(), articleKey);

            catalog = get(client, "faces/consultarCatalogo.xhtml");
            HtmlForm catalogActions = findForm(catalog.body(),
                    form -> form.submitButtons.stream().anyMatch(button -> button.value.equals("Modificar")));
            SubmitButton modifyArticle = findSubmitButtonAfter(catalog.body(), articleKey, "Modificar");
            HttpResponse<String> articleDetails = submit(client, catalogActions, modifyArticle);
            assertEquals(200, articleDetails.statusCode());
            assertContains(articleDetails.body(), articleKey);

            HtmlForm updateForm = findForm(articleDetails.body(),
                    form -> form.values.keySet().stream().anyMatch(name -> name.endsWith(":txtNombre")));
            updateForm.setFieldEndingWith(":txtNombre", "MIG-07 UI regression article updated");
            HttpResponse<String> updatedArticle = submit(client, updateForm, "Modificar");
            assertEquals(200, updatedArticle.statusCode());
            assertContains(updatedArticle.body(), "MIG-07 UI regression article updated");
            try (Connection connection = connect(url, user, jdbcPassword)) {
                assertAuthorizedDatabase(connection);
                assertEquals("MIG-07 UI regression article updated", articleName(connection, articleKey));
            }

            catalog = get(client, "faces/consultarCatalogo.xhtml");
            catalogActions = findForm(catalog.body(),
                    form -> form.submitButtons.stream().anyMatch(button -> button.value.equals("Eliminar")));
            SubmitButton deleteArticle = findSubmitButtonAfter(catalog.body(), articleKey, "Eliminar");
            HttpResponse<String> deleteDetails = submit(client, catalogActions, deleteArticle);
            assertEquals(200, deleteDetails.statusCode());
            assertContains(deleteDetails.body(), "MIG-07 UI regression article updated");
            HtmlForm deleteForm = findForm(deleteDetails.body(),
                    form -> form.submitButtons.stream().anyMatch(button -> button.value.equals("Eliminar")));
            HttpResponse<String> deletedArticle = submit(client, deleteForm, "Eliminar");
            assertEquals(200, deletedArticle.statusCode());
            assertFalse(deletedArticle.body().contains(articleKey));
            try (Connection connection = connect(url, user, jdbcPassword)) {
                assertAuthorizedDatabase(connection);
                assertEquals(1, softDeletedArticleCount(connection, articleKey));
            }

            HtmlForm menuForm = findForm(index.body(), form -> form.id != null);
            HttpResponse<String> logoutResult = submitLink(client, index.body(), menuForm, "Logout");
            assertEquals(200, logoutResult.statusCode());
            HttpResponse<String> loggedOutIndex = get(client, "faces/index.xhtml");
            assertContains(loggedOutIndex.body(), "Login");
            assertFalse(loggedOutIndex.body().contains("Logout"));
            HttpResponse<String> loggedOutEdit = get(client, "faces/articuloEdicion.xhtml");
            assertContains(loggedOutEdit.body(), "Sección restringida");
        } finally {
            try (Connection connection = connect(url, user, jdbcPassword)) {
                assertAuthorizedDatabase(connection);
                try (PreparedStatement statement =
                             connection.prepareStatement("DELETE FROM articulo WHERE clave = ?")) {
                    statement.setString(1, articleKey);
                    assertTrue(statement.executeUpdate() <= 1);
                }
                try (PreparedStatement statement =
                             connection.prepareStatement("DELETE FROM cliente WHERE clave = ?")) {
                    statement.setString(1, reportUsername);
                    assertEquals(1, statement.executeUpdate());
                }
                try (PreparedStatement statement =
                             connection.prepareStatement("DELETE FROM usuario WHERE clave = ?")) {
                    statement.setString(1, reportUsername);
                    assertEquals(1, statement.executeUpdate());
                }
                try (PreparedStatement statement =
                             connection.prepareStatement("DELETE FROM usuario WHERE clave = ?")) {
                    statement.setString(1, username);
                    assertEquals(1, statement.executeUpdate());
                }
                assertEquals(clientCountBefore, clientCount(connection, null));
                assertEquals(articleCountBefore, articleCount(connection, null));
                assertEquals(userCountBefore, userCount(connection, null));
            }
        }
    }

    private static void verifyReportDownload(HttpClient client, String username, String password)
            throws Exception {
        HttpResponse<String> loginPage = get(client, "faces/login.xhtml");
        HtmlForm loginForm = findForm(loginPage.body(),
                form -> form.values.keySet().stream().anyMatch(name -> name.endsWith(":txtCve")));
        loginForm.setFieldEndingWith(":txtCve", username);
        loginForm.setFieldEndingWith(":txtPwd", password);
        HttpResponse<String> login = submit(client, loginForm, "Login");
        assertEquals(200, login.statusCode());
        assertContains(login.body(), "Logout");
        assertContains(login.body(), username);

        HttpResponse<String> catalog = get(client, "faces/consultarCatalogo.xhtml");
        assertContains(catalog.body(), "Enviar");
        HtmlForm form = findForm(catalog.body(),
                candidate -> candidate.values.keySet().stream().anyMatch(name -> name.contains(":nCantidad")));
        SubmitButton sendButton = form.submitButtons.stream()
                .filter(button -> button.value.equals("Enviar"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Catalog form has no Enviar button"));
        String quantityField = form.values.keySet().stream()
                .filter(name -> name.contains(":nCantidad"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No rendered article quantity field"));
        String selectedArticleKey = quantityField.substring(
                quantityField.lastIndexOf("nCantidad") + "nCantidad".length());
        String checkboxField = form.values.keySet().stream()
                .filter(name -> name.endsWith(":checkbox" + selectedArticleKey))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No rendered selection checkbox"));
        Map<String, String> fields = new LinkedHashMap<>(form.values);
        fields.keySet().removeIf(name -> name.contains(":checkbox"));
        fields.put(quantityField, "2");
        fields.put(checkboxField, "on");
        fields.put(sendButton.name, sendButton.value);

        HttpResponse<byte[]> report = postBytes(client, form.action, fields);
        assertEquals(200, report.statusCode());
        assertTrue(report.headers().firstValue("Content-Type").orElse("").startsWith("application/pdf"));
        assertTrue(report.headers().firstValue("Content-Disposition").orElse("")
                .contains("articulos-apartados.pdf"));
        assertTrue(report.body().length >= 5);
        assertTrue(new String(report.body(), 0, 5, StandardCharsets.US_ASCII).startsWith("%PDF-"));
    }

    private static HttpResponse<String> get(HttpClient client, String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(APPLICATION_ROOT.resolve(path)).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode(), "Unexpected HTTP status for " + path);
        return response;
    }

    private static HttpResponse<String> submit(HttpClient client, HtmlForm form, String buttonValue)
            throws Exception {
        SubmitButton button = form.submitButtons.stream()
                .filter(candidate -> candidate.value.equals(buttonValue))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Expected form submit button was not rendered"));
        return submit(client, form, button);
    }

    private static HttpResponse<String> submit(
            HttpClient client, HtmlForm form, SubmitButton button) throws Exception {
        Map<String, String> fields = new LinkedHashMap<>(form.values);
        fields.put(button.name, button.value);
        return post(client, form.action, fields);
    }

    private static SubmitButton findSubmitButtonAfter(String html, String marker, String buttonValue) {
        int markerIndex = html.indexOf(marker);
        assertTrue(markerIndex >= 0, "Expected article marker was not rendered");
        Matcher inputs = INPUT_PATTERN.matcher(html);
        inputs.region(markerIndex, html.length());
        while (inputs.find()) {
            String attributes = inputs.group(1);
            if ("submit".equalsIgnoreCase(attribute(attributes, "type"))
                    && buttonValue.equals(attribute(attributes, "value"))) {
                return new SubmitButton(attribute(attributes, "name"), buttonValue);
            }
        }
        throw new AssertionError("Expected article action button was not rendered after its article marker");
    }

    private static HttpResponse<String> submitLink(
            HttpClient client, String html, HtmlForm form, String linkText) throws Exception {
        Matcher links = Pattern.compile("(?is)<a\\b([^>]*)>(.*?)</a>").matcher(html);
        while (links.find()) {
            String text = links.group(2).replaceAll("(?is)<[^>]+>", "").trim();
            if (!linkText.equals(text)) {
                continue;
            }
            String onclick = attribute(links.group(1), "onclick");
            assertNotNull(onclick);
            Matcher command = Pattern.compile("\\{'([^']+)':'([^']+)'").matcher(onclick);
            assertTrue(command.find(), "Could not read JSF command-link parameters");
            Map<String, String> fields = new LinkedHashMap<>(form.values);
            fields.put(command.group(1), command.group(2));
            return post(client, form.action, fields);
        }
        throw new AssertionError("Expected command link was not rendered");
    }

    private static void assertRenderedImagesLoad(HttpClient client, String html) throws Exception {
        Matcher images = IMAGE_PATTERN.matcher(html);
        int imageCount = 0;
        while (images.find()) {
            String source = attribute(images.group(1), "src");
            assertNotNull(source, "Rendered image must have a source");
            String contextPath = APPLICATION_ROOT.getPath();
            assertTrue(source.startsWith(contextPath),
                    "Image URL must include the application context path: " + source);
            String assetPath = source.substring(contextPath.length());
            assertTrue(assetPath.startsWith("images/") || assetPath.startsWith("imagenes/"),
                    "Image URL must point to an application image directory: " + source);
            URI imageUri = APPLICATION_ROOT.resolve(source);
            assertEquals(APPLICATION_ROOT.getAuthority(), imageUri.getAuthority());
            assertEquals(source, imageUri.getPath());

            HttpRequest request = HttpRequest.newBuilder(imageUri).GET().build();
            HttpResponse<byte[]> response =
                    client.send(request, HttpResponse.BodyHandlers.ofByteArray());
            assertEquals(200, response.statusCode(), "Image request failed: " + imageUri);
            String contentType = response.headers().firstValue("Content-Type").orElse(null);
            assertNotNull(contentType);
            assertTrue(contentType.startsWith("image/"), "Unexpected image type: " + contentType);
            assertNotNull(ImageIO.read(new ByteArrayInputStream(response.body())),
                    "Image response could not be decoded: " + imageUri);
            imageCount++;
        }
        assertTrue(imageCount > 0, "Expected at least one rendered image");
    }

    private static HttpResponse<String> post(
            HttpClient client, URI action, Map<String, String> fields) throws Exception {
        String body = fields.entrySet().stream()
                .map(entry -> encode(entry.getKey()) + "=" + encode(entry.getValue()))
                .reduce((left, right) -> left + "&" + right)
                .orElse("");
        HttpRequest request = HttpRequest.newBuilder(action)
                .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<byte[]> postBytes(
            HttpClient client, URI action, Map<String, String> fields) throws Exception {
        String body = fields.entrySet().stream()
                .map(entry -> encode(entry.getKey()) + "=" + encode(entry.getValue()))
                .reduce((left, right) -> left + "&" + right)
                .orElse("");
        HttpRequest request = HttpRequest.newBuilder(action)
                .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofByteArray());
    }

    private static HtmlForm findForm(String html, java.util.function.Predicate<HtmlForm> predicate) {
        Matcher forms = FORM_PATTERN.matcher(html);
        while (forms.find()) {
            String attributes = forms.group(1);
            String action = attribute(attributes, "action");
            URI formAction = action == null || action.isBlank()
                    ? APPLICATION_ROOT.resolve("faces/index.xhtml")
                    : APPLICATION_ROOT.resolve(action);
            HtmlForm form = new HtmlForm(attribute(attributes, "id"), formAction);
            Matcher inputs = INPUT_PATTERN.matcher(forms.group(2));
            while (inputs.find()) {
                String inputAttributes = inputs.group(1);
                String name = attribute(inputAttributes, "name");
                if (name == null || inputAttributes.matches("(?is).*\\bdisabled(?:\\s|=|$).*")) {
                    continue;
                }
                String type = attribute(inputAttributes, "type");
                String value = decode(attribute(inputAttributes, "value"));
                if ("submit".equalsIgnoreCase(type) || "image".equalsIgnoreCase(type)) {
                    form.submitButtons.add(new SubmitButton(name, value == null ? "" : value));
                } else {
                    form.values.put(name, value == null ? "" : value);
                }
            }
            Matcher textareas = TEXTAREA_PATTERN.matcher(forms.group(2));
            while (textareas.find()) {
                String name = attribute(textareas.group(1), "name");
                if (name != null) {
                    form.values.put(name, decode(textareas.group(2)));
                }
            }
            if (predicate.test(form)) {
                return form;
            }
        }
        throw new AssertionError("Expected JSF form was not rendered");
    }

    private static String attribute(String attributes, String name) {
        Matcher matcher = ATTRIBUTE_PATTERN.matcher(attributes);
        while (matcher.find()) {
            if (name.equalsIgnoreCase(matcher.group(1))) {
                return decode(matcher.group(2) != null ? matcher.group(2)
                        : matcher.group(3) != null ? matcher.group(3) : matcher.group(4));
            }
        }
        return null;
    }

    private static String decode(String value) {
        if (value == null) {
            return null;
        }
        return value.replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&#x27;", "'")
                .replace("&#39;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">");
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String requiredEnvironmentValue(String name) {
        String value = System.getenv(name);
        assertNotNull(value, name + " must be provided through the local secure environment");
        assertFalse(value.isBlank(), name + " must not be blank");
        return value;
    }

    private static Connection connect(String url, String user, String password) throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private static void assertAuthorizedDatabase(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT current_database(), current_user")) {
            assertTrue(resultSet.next());
            assertEquals("migradbfinal", resultSet.getString(1));
            assertEquals("migradb", resultSet.getString(2));
        }
    }

    private static long userCount(Connection connection, String username) throws SQLException {
        String query = username == null
                ? "SELECT count(*) FROM usuario"
                : "SELECT count(*) FROM usuario WHERE clave = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            if (username != null) {
                statement.setString(1, username);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                assertTrue(resultSet.next());
                return resultSet.getLong(1);
            }
        }
    }

    private static long clientCount(Connection connection, String username) throws SQLException {
        String query = username == null
                ? "SELECT count(*) FROM cliente"
                : "SELECT count(*) FROM cliente WHERE clave = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            if (username != null) {
                statement.setString(1, username);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                assertTrue(resultSet.next());
                return resultSet.getLong(1);
            }
        }
    }

    private static long articleCount(Connection connection, String key) throws SQLException {
        String query = key == null
                ? "SELECT count(*) FROM articulo"
                : "SELECT count(*) FROM articulo WHERE clave = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            if (key != null) {
                statement.setString(1, key);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                assertTrue(resultSet.next());
                return resultSet.getLong(1);
            }
        }
    }

    private static String articleName(Connection connection, String key) throws SQLException {
        try (PreparedStatement statement =
                     connection.prepareStatement("SELECT nombre FROM articulo WHERE clave = ?")) {
            statement.setString(1, key);
            try (ResultSet resultSet = statement.executeQuery()) {
                assertTrue(resultSet.next());
                return resultSet.getString(1);
            }
        }
    }

    private static long softDeletedArticleCount(Connection connection, String key) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT count(*) FROM articulo WHERE clave = ? AND bajalogica = 1")) {
            statement.setString(1, key);
            try (ResultSet resultSet = statement.executeQuery()) {
                assertTrue(resultSet.next());
                return resultSet.getLong(1);
            }
        }
    }

    private static void assertContains(String content, String expected) {
        assertTrue(content.contains(expected), "Expected rendered content was not present");
    }

    private static final class HtmlForm {
        private final String id;
        private final URI action;
        private final Map<String, String> values = new LinkedHashMap<>();
        private final List<SubmitButton> submitButtons = new ArrayList<>();

        private HtmlForm(String id, URI action) {
            this.id = id;
            this.action = action;
        }

        private void setFieldEndingWith(String suffix, String value) {
            String name = values.keySet().stream()
                    .filter(candidate -> candidate.endsWith(suffix))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("Expected JSF form field was not rendered"));
            values.put(name, value);
        }
    }

    private record SubmitButton(String name, String value) {
    }
}
