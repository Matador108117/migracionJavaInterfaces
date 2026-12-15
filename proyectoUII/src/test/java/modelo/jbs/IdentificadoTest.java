package modelo.jbs;

import modelo.Cliente;
import modelo.Usuario;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IdentificadoTest {
    @Test
    void distingueUsuarioAnonimoClienteYAdministrador() {
        Identificado identificado = new Identificado();
        assertFalse(identificado.isIdentificado());

        identificado.setUsuario(new Cliente());
        assertTrue(identificado.isIdentificado());
        assertTrue(identificado.isCliente());
        assertFalse(identificado.isAdministrador());

        identificado.setUsuario(new Usuario());
        assertTrue(identificado.isIdentificado());
        assertFalse(identificado.isCliente());
        assertTrue(identificado.isAdministrador());
    }
}
