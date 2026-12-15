package modelo.jbs;

import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import org.junit.jupiter.api.Test;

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
