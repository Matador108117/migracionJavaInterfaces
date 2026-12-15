package modelo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class AccesoDatosIT {
    @Test
    void conectaYConsultaArticulosEnEntornoAutorizado() throws Exception {
        AccesoDatos accesoDatos = new AccesoDatos();
        accesoDatos.conectar();
        assertDoesNotThrow(() -> accesoDatos.ejecutarConsulta("SELECT count(*) FROM articulo"));
        accesoDatos.desconectar();
    }
}
