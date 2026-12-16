package modelo.jbs;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsultaArticulosViewTest {
    @Test
    void catalogSubmitsBoundSelectionsToThePdfAction() throws IOException {
        String catalogo = Files.readString(Path.of("web/consultarCatalogo.xhtml"));

        assertTrue(catalogo.contains("value=\"#{oConsArticulos.cantidades[oArt.clave]}\""));
        assertTrue(catalogo.contains("value=\"#{oConsArticulos.seleccionados[oArt.clave]}\""));
        assertTrue(catalogo.contains("action=\"#{oConsArticulos.generarReporte}\""));
    }
}
