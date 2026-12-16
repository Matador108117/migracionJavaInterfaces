package modelo.servicios;

import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import modelo.dto.ArticuloReporteDTO;
import modelo.Articulo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReporteApartadosServiceTest {
    private final ReporteApartadosService service = new ReporteApartadosService();

    @Test
    void generatesReadablePdfWithArticleDetailsAndCalculatedTotal() throws Exception {
        List<ArticuloReporteDTO> articulos = List.of(
                new ArticuloReporteDTO("SW00001", "Office 2010", "Suite de oficina", 2,
                        new BigDecimal("3000.00")),
                new ArticuloReporteDTO("SW00002", "Editor", "Herramienta de edición", 1,
                        new BigDecimal("125.50")));

        byte[] pdf = service.generar(articulos);

        assertTrue(new String(pdf, 0, 5, StandardCharsets.US_ASCII).startsWith("%PDF-"));
        PdfReader reader = new PdfReader(pdf);
        try {
            String contenido = new PdfTextExtractor(reader).getTextFromPage(1);
            assertTrue(contenido.contains("Office 2010"));
            assertTrue(contenido.contains("Suite de oficina"));
            assertTrue(contenido.contains("SW00001"));
            assertTrue(contenido.contains("3,000.00"));
            assertTrue(contenido.contains("6,000.00"));
            assertTrue(contenido.contains("125.50"));
            assertTrue(contenido.contains("6,125.50"));
        } finally {
            reader.close();
        }
    }

    @Test
    void calculatesLineSubtotalFromAuthoritativeArticlePrice() {
        ArticuloReporteDTO articulo = new ArticuloReporteDTO(
                "SW00001", "Office 2010", "Suite de oficina", 3, new BigDecimal("19.95"));

        assertEquals(new BigDecimal("19.95"), articulo.getPrecioUnitario());
        assertEquals(new BigDecimal("59.85"), articulo.getSubtotal());
    }

    @Test
    void reportDtoUsesArticleDescriptionAndCatalogPrice() {
        Articulo articulo = new Articulo();
        articulo.setClave("SW00001");
        articulo.setNombre("Office 2010");
        articulo.setDescripcion("Suite de oficina");
        articulo.setPrecio(3000.00f);

        ArticuloReporteDTO detalle = ArticuloReporteDTO.desde(articulo, 2);

        assertEquals("Suite de oficina", detalle.getDescripcion());
        assertEquals(new BigDecimal("3000.00"), detalle.getPrecioUnitario());
        assertEquals(new BigDecimal("6000.00"), detalle.getSubtotal());
    }

    @Test
    void longDescriptionsContinueAcrossPages() throws Exception {
        ArticuloReporteDTO articulo = new ArticuloReporteDTO(
                "SW00003", "Artículo extenso", "contenido de prueba ".repeat(750), 1,
                BigDecimal.ONE);

        PdfReader reader = new PdfReader(service.generar(List.of(articulo)));
        try {
            assertTrue(reader.getNumberOfPages() > 1);
            String segundaPagina = new PdfTextExtractor(reader).getTextFromPage(2);
            assertTrue(segundaPagina.contains("Descripción continúa: SW00003"));
            assertTrue(segundaPagina.contains("contenido de prueba"));
        } finally {
            reader.close();
        }
    }

    @Test
    void rejectsEmptyReportsAndNonPositiveQuantities() {
        assertThrows(IllegalArgumentException.class, () -> service.generar(List.of()));
        assertThrows(IllegalArgumentException.class, () -> new ArticuloReporteDTO(
                "SW00001", "Office 2010", "Suite de oficina", 0, BigDecimal.ONE));
    }
}
