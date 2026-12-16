package modelo.servicios;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.util.List;
import java.util.ArrayList;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import jakarta.enterprise.context.ApplicationScoped;
import modelo.dto.ArticuloReporteDTO;

@ApplicationScoped
public class ReporteApartadosService {
    private static final Charset WIN_ANSI = Charset.forName("windows-1252");

    public byte[] generar(List<ArticuloReporteDTO> articulos) {
        if (articulos == null || articulos.isEmpty()) {
            throw new IllegalArgumentException("El reporte requiere al menos un artículo.");
        }

        BigDecimal total = articulos.stream()
                .map(ArticuloReporteDTO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        DecimalFormat formatoMoneda = new DecimalFormat(
                "$#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));

        List<String> paginas = new ArrayList<>();
        StringBuilder pagina = new StringBuilder();
        int y = encabezadoPagina(pagina);
        for (ArticuloReporteDTO articulo : articulos) {
            List<String> nombre = envolver(articulo.getNombre(), 46);
            List<String> descripcion = envolver("Descripción: " + articulo.getDescripcion(), 92);
            if (y < 95) {
                paginas.add(pagina.toString());
                pagina = new StringBuilder();
                y = encabezadoPagina(pagina);
            }

            agregarTexto(pagina, "F1", 8, 36, y, articulo.getClave());
            agregarTexto(pagina, "F1", 8, 100, y, nombre.get(0));
            agregarTexto(pagina, "F1", 8, 350, y, Integer.toString(articulo.getCantidad()));
            agregarTexto(pagina, "F1", 8, 400, y, formatoMoneda.format(articulo.getPrecioUnitario()));
            agregarTexto(pagina, "F1", 8, 500, y, formatoMoneda.format(articulo.getSubtotal()));
            y -= 11;
            for (int i = 1; i < nombre.size(); i++) {
                if (y < 72) {
                    paginas.add(pagina.toString());
                    pagina = new StringBuilder();
                    y = encabezadoPagina(pagina);
                    agregarTexto(pagina, "F2", 8, 36, y, "Continúa: " + articulo.getClave());
                    y -= 12;
                }
                agregarTexto(pagina, "F1", 8, 100, y, nombre.get(i));
                y -= 10;
            }
            for (String linea : descripcion) {
                if (y < 72) {
                    paginas.add(pagina.toString());
                    pagina = new StringBuilder();
                    y = encabezadoPagina(pagina);
                    agregarTexto(pagina, "F2", 8, 36, y, "Descripción continúa: " + articulo.getClave());
                    y -= 12;
                }
                agregarTexto(pagina, "F1", 8, 100, y, linea);
                y -= 10;
            }
            y -= 7;
        }

        if (y - 24 < 72) {
            paginas.add(pagina.toString());
            pagina = new StringBuilder();
            y = encabezadoPagina(pagina);
        }
        agregarTexto(pagina, "F2", 11, 400, y, "Total: " + formatoMoneda.format(total));
        paginas.add(pagina.toString());
        return serializarPdf(paginas);
    }

    private static int encabezadoPagina(StringBuilder pagina) {
        agregarTexto(pagina, "F2", 18, 185, 756, "Artículos apartados");
        agregarTexto(pagina, "F2", 8, 36, 724, "Clave");
        agregarTexto(pagina, "F2", 8, 100, 724, "Artículo");
        agregarTexto(pagina, "F2", 8, 350, 724, "Cantidad");
        agregarTexto(pagina, "F2", 8, 400, 724, "Precio unitario");
        agregarTexto(pagina, "F2", 8, 500, 724, "Subtotal");
        pagina.append("0.6 w 36 718 m 576 718 l S\n");
        return 704;
    }

    private static List<String> envolver(String texto, int limite) {
        String contenido = texto == null ? "" : texto.replaceAll("\\s+", " ").trim();
        List<String> lineas = new ArrayList<>();
        StringBuilder linea = new StringBuilder();
        for (String palabra : contenido.split(" ")) {
            if (linea.length() > 0 && linea.length() + palabra.length() + 1 > limite) {
                lineas.add(linea.toString());
                linea.setLength(0);
            }
            if (linea.length() > 0) {
                linea.append(' ');
            }
            linea.append(palabra);
        }
        if (linea.length() > 0 || lineas.isEmpty()) {
            lineas.add(linea.toString());
        }
        return lineas;
    }

    private static void agregarTexto(StringBuilder contenido, String fuente, int tamanio,
            int x, int y, String texto) {
        contenido.append("BT /").append(fuente).append(' ').append(tamanio)
                .append(" Tf 1 0 0 1 ").append(x).append(' ').append(y)
                .append(" Tm (").append(escaparPdf(texto)).append(") Tj ET\n");
    }

    private static String escaparPdf(String texto) {
        return (texto == null ? "" : texto.replace("\\", "\\\\")
                .replace("(", "\\(").replace(")", "\\)")
                .replace('\r', ' ').replace('\n', ' '));
    }

    private static byte[] serializarPdf(List<String> paginas) {
        List<byte[]> objetos = new ArrayList<>();
        objetos.add(ascii("<< /Type /Catalog /Pages 2 0 R >>"));
        StringBuilder referencias = new StringBuilder("<< /Type /Pages /Kids [");
        for (int i = 0; i < paginas.size(); i++) {
            referencias.append(5 + i * 2).append(" 0 R ");
        }
        referencias.append("] /Count ").append(paginas.size()).append(" >>");
        objetos.add(ascii(referencias.toString()));
        objetos.add(ascii("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>"));
        objetos.add(ascii("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>"));

        for (int i = 0; i < paginas.size(); i++) {
            int contenidoId = 6 + i * 2;
            objetos.add(ascii("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792]"
                    + " /Resources << /Font << /F1 3 0 R /F2 4 0 R >> >>"
                    + " /Contents " + contenidoId + " 0 R >>"));
            byte[] contenido = paginas.get(i).getBytes(WIN_ANSI);
            ByteArrayOutputStream objetoContenido = new ByteArrayOutputStream();
            objetoContenido.writeBytes(ascii("<< /Length " + contenido.length + " >>\nstream\n"));
            objetoContenido.writeBytes(contenido);
            objetoContenido.writeBytes(ascii("endstream"));
            objetos.add(objetoContenido.toByteArray());
        }

        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        salida.writeBytes(ascii("%PDF-1.4\n%\u00e2\u00e3\u00cf\u00d3\n"));
        List<Integer> offsets = new ArrayList<>();
        offsets.add(0);
        for (int i = 0; i < objetos.size(); i++) {
            offsets.add(salida.size());
            salida.writeBytes(ascii((i + 1) + " 0 obj\n"));
            salida.writeBytes(objetos.get(i));
            salida.writeBytes(ascii("\nendobj\n"));
        }
        int xref = salida.size();
        salida.writeBytes(ascii("xref\n0 " + (objetos.size() + 1) + "\n"));
        salida.writeBytes(ascii("0000000000 65535 f \n"));
        for (int i = 1; i < offsets.size(); i++) {
            salida.writeBytes(ascii(String.format(Locale.ROOT, "%010d 00000 n \n", offsets.get(i))));
        }
        salida.writeBytes(ascii("trailer\n<< /Size " + (objetos.size() + 1) + " /Root 1 0 R >>\n"));
        salida.writeBytes(ascii("startxref\n" + xref + "\n%%EOF\n"));
        return salida.toByteArray();
    }

    private static byte[] ascii(String valor) {
        return valor.getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);
    }
}
