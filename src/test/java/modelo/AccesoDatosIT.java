package modelo;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Date;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccesoDatosIT {
    private static final String AUTHORIZED_URL = "jdbc:postgresql://localhost:5432/migradbfinal";
    private static final String AUTHORIZED_USER = "migradb";
    private static final String URL_ENV = "UII_TEST_JDBC_URL";
    private static final String USER_ENV = "UII_TEST_JDBC_USER";
    private static final String PASSWORD_ENV = "UII_TEST_JDBC_PASSWORD";

    @Test
    void articleCrudUsesOnlyAuthorizedDatabaseAndRestoresRowCount() throws Exception {
        String url = requiredEnvironmentValue(URL_ENV);
        String user = requiredEnvironmentValue(USER_ENV);
        String password = requiredEnvironmentValue(PASSWORD_ENV);
        assertEquals(AUTHORIZED_URL, url);
        assertEquals(AUTHORIZED_USER, user);

        String key = "M5" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        long countBefore;
        try (Connection connection = connect(url, user, password)) {
            assertAuthorizedDatabase(connection);
            assertEquals(0, articleCount(connection, key));
            countBefore = articleCount(connection, null);
        }

        try {
            Articulo article = new Articulo();
            article.setClave(key);
            article.setNombre("MIG-05 test article");
            article.setMarca("migration-test");
            article.setFechaSalida(Date.valueOf(LocalDate.now().minusDays(2)));
            article.setTipo("test");
            article.setPrecio(1.25f);
            article.setExistencia(2);
            article.setRequisitosHW("test");
            article.setRequisitosSW("test");
            article.setDescripcion("Temporary integration-test record");

            assertEquals(1, article.insertar());
            try (Connection connection = connect(url, user, password)) {
                assertAuthorizedDatabase(connection);
                assertEquals(countBefore + 1, articleCount(connection, null));
            }

            Articulo loaded = new Articulo();
            loaded.setClave(key);
            assertTrue(loaded.buscar());
            assertEquals("MIG-05 test article", loaded.getNombre());

            loaded.setNombre("MIG-05 updated test article");
            assertEquals(1, loaded.modificar());
            try (Connection connection = connect(url, user, password)) {
                assertAuthorizedDatabase(connection);
                assertEquals("MIG-05 updated test article", articleName(connection, key));
            }

            Articulo toDelete = new Articulo();
            toDelete.setClave(key);
            assertEquals(1, toDelete.eliminar());
            Articulo hidden = new Articulo();
            hidden.setClave(key);
            assertFalse(hidden.buscar());
            try (Connection connection = connect(url, user, password)) {
                assertAuthorizedDatabase(connection);
                assertEquals(1, softDeletedArticleCount(connection, key));
            }
        } finally {
            try (Connection connection = connect(url, user, password);
                 PreparedStatement statement =
                         connection.prepareStatement("DELETE FROM articulo WHERE clave = ?")) {
                assertAuthorizedDatabase(connection);
                statement.setString(1, key);
                statement.executeUpdate();
                assertEquals(countBefore, articleCount(connection, null));
            }
        }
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
        try (PreparedStatement statement =
                     connection.prepareStatement("SELECT count(*) FROM articulo WHERE clave = ? AND bajalogica = 1")) {
            statement.setString(1, key);
            try (ResultSet resultSet = statement.executeQuery()) {
                assertTrue(resultSet.next());
                return resultSet.getLong(1);
            }
        }
    }

}
