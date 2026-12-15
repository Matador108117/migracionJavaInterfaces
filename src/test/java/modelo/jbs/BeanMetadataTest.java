package modelo.jbs;

import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BeanMetadataTest {
    @Test
    void preservesManagedBeanNamesAndScopes() {
        assertBeanContract(LoginJB.class, "oLogin", RequestScoped.class);
        assertBeanContract(ConsultaArticulos.class, "oConsArticulos", RequestScoped.class);
        assertBeanContract(Identificado.class, "oIdentificado", SessionScoped.class);
        assertBeanContract(EdicionArticulo.class, "oEdicion", SessionScoped.class);
        assertTrue(Arrays.stream(LoginJB.class.getDeclaredFields())
                .anyMatch(field -> field.getType() == Identificado.class
                        && field.isAnnotationPresent(Inject.class)));
    }

    private static void assertBeanContract(
            Class<?> beanClass,
            String expectedName,
            Class<? extends java.lang.annotation.Annotation> expectedScope) {
        Named named = beanClass.getAnnotation(Named.class);

        assertNotNull(named);
        assertEquals(expectedName, named.value());
        assertTrue(beanClass.isAnnotationPresent(expectedScope));
    }
}
