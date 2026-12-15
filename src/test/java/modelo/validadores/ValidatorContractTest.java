package modelo.validadores;

import jakarta.faces.validator.FacesValidator;
import jakarta.faces.validator.ValidatorException;
import org.junit.jupiter.api.Test;

import java.text.SimpleDateFormat;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidatorContractTest {
    @Test
    void preservesUsernameValidatorNameAndRules() {
        assertValidatorName(ValidarUsuarioNombre.class, "modelo.ValidarUsuarioNombre");
        assertDoesNotThrow(() ->
                new ValidarUsuarioNombre().validate(null, null, "abc123"));

        ValidatorException exception = assertThrows(
                ValidatorException.class,
                () -> new ValidarUsuarioNombre().validate(null, null, "ab"));
        assertEquals("nombre incorrecto", exception.getFacesMessage().getSummary());
        assertEquals(
                "Formato de nombre incorrecto y sólo se permiten números y letras",
                exception.getFacesMessage().getDetail());
    }

    @Test
    void preservesPasswordValidatorNameAndRules() {
        assertValidatorName(ValidarUsuarioPsswd.class, "modelo.ValidarUsuarioPsswd");
        assertDoesNotThrow(() ->
                new ValidarUsuarioPsswd().validate(null, null, "abc123"));

        ValidatorException exception = assertThrows(
                ValidatorException.class,
                () -> new ValidarUsuarioPsswd().validate(null, null, "abc"));
        assertEquals("contraseña incorrecta", exception.getFacesMessage().getSummary());
        assertEquals(
                "Formato de contraseña incorrecto y sólo se permiten números y letras",
                exception.getFacesMessage().getDetail());
    }

    @Test
    void preservesDateValidatorNameAndAcceptedDateInput() throws Exception {
        assertValidatorName(ValidarFechaSalida.class, "modelo.ValidarFechaSalida");
        assertDoesNotThrow(() -> new ValidarFechaSalida().validate(
                null,
                null,
                new SimpleDateFormat("yyyy-MM-dd").parse("2024-02-29")));
    }

    private static void assertValidatorName(Class<?> validatorClass, String expectedName) {
        FacesValidator validator = validatorClass.getAnnotation(FacesValidator.class);

        assertNotNull(validator);
        assertEquals(expectedName, validator.value());
    }
}
