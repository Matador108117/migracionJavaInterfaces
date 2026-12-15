package modelo;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class FaceletsNamespaceTest {
    private static final Path WEB_ROOT = Path.of("proyectoUII", "web");
    private static final List<Namespace> NAMESPACES = List.of(
            new Namespace("ui", "jakarta.faces.facelets"),
            new Namespace("h", "jakarta.faces.html"),
            new Namespace("f", "jakarta.faces.core"),
            new Namespace("c", "jakarta.tags.core"));

    @Test
    void allSixteenViewsAndTemplatesUseJakartaTagNamespaces() throws IOException {
        List<Path> views;
        try (Stream<Path> paths = Files.walk(WEB_ROOT)) {
            views = paths.filter(path -> path.toString().endsWith(".xhtml"))
                    .sorted()
                    .toList();
        }

        assertEquals(16, views.size(), "The baseline inventory contains 16 XHTML views/templates");
        for (Path view : views) {
            String content = Files.readString(view);
            assertFalse(content.contains("http://java.sun.com/jsf/"),
                    "Legacy JSF namespace remains in " + view);
            assertFalse(content.contains("http://java.sun.com/jsp/jstl/"),
                    "Legacy JSTL namespace remains in " + view);
            for (Namespace namespace : NAMESPACES) {
                assertDeclaredNamespaceIfUsed(content, namespace);
            }
        }
    }

    private static void assertDeclaredNamespaceIfUsed(String content, Namespace namespace) {
        Pattern declaration = Pattern.compile("xmlns:" + namespace.prefix() + "=\"([^\"]+)\"");
        Matcher matcher = declaration.matcher(content);
        if (matcher.find()) {
            assertEquals(namespace.uri(), matcher.group(1),
                    "Unexpected namespace for prefix " + namespace.prefix());
        }
    }

    private record Namespace(String prefix, String uri) {
    }
}
