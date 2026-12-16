package modelo.jbs;
import modelo.Articulo;
import modelo.dto.ArticuloReporteDTO;
import modelo.servicios.ReporteApartadosService;
import java.io.Serializable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.FacesException;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("oConsArticulos")
@RequestScoped
public class ConsultaArticulos implements Serializable{
    
    private Articulo[] arrArticulo = null;
    private final Map<String, String> cantidades = new HashMap<>();
    private final Map<String, Boolean> seleccionados = new HashMap<>();

    @Inject
    private ReporteApartadosService reporteApartadosService;

    @Inject
    private Identificado identificado;
    
    public Articulo[] getLista() {
        Articulo oArticulo = new Articulo();

        if(arrArticulo == null) {
            try{
                arrArticulo = (Articulo[])oArticulo.buscarTodos();
            } catch(Exception e){
                e.printStackTrace();
            }
        }
        return arrArticulo;
    }

    public Map<String, String> getCantidades() {
        return cantidades;
    }

    public Map<String, Boolean> getSeleccionados() {
        return seleccionados;
    }

    public String generarReporte() {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        if (identificado == null || !identificado.isCliente()) {
            facesContext.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR, "La sesión de cliente no está activa.", null));
            return null;
        }

        List<ArticuloReporteDTO> detalles = new ArrayList<>();
        try {
            for (Articulo articulo : getLista()) {
                if (!Boolean.TRUE.equals(seleccionados.get(articulo.getClave()))) {
                    continue;
                }
                String cantidadIngresada = cantidades.get(articulo.getClave());
                int cantidad = Integer.parseInt(cantidadIngresada == null ? "0" : cantidadIngresada.trim());
                if (cantidad <= 0) {
                    facesContext.addMessage(null, new FacesMessage(
                            FacesMessage.SEVERITY_ERROR,
                            "Indica una cantidad mayor que cero para cada artículo seleccionado.", null));
                    return null;
                }
                detalles.add(ArticuloReporteDTO.desde(articulo, cantidad));
            }
            if (detalles.isEmpty()) {
                facesContext.addMessage(null, new FacesMessage(
                        FacesMessage.SEVERITY_ERROR, "Selecciona al menos un artículo.", null));
                return null;
            }

            byte[] pdf = reporteApartadosService.generar(detalles);
            var externalContext = facesContext.getExternalContext();
            externalContext.responseReset();
            externalContext.setResponseContentType("application/pdf");
            externalContext.setResponseHeader("Content-Disposition",
                    "attachment; filename=\"articulos-apartados.pdf\"");
            externalContext.setResponseHeader("Content-Length", Integer.toString(pdf.length));
            try {
                externalContext.getResponseOutputStream().write(pdf);
            } catch (IOException e) {
                throw new FacesException("No se pudo enviar el reporte PDF.", e);
            }
            facesContext.responseComplete();
            return null;
        } catch (NumberFormatException e) {
            facesContext.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR, "La cantidad de un artículo seleccionado no es válida.", null));
            return null;
        } catch (Exception e) {
            throw new FacesException("No se pudo generar el reporte PDF.", e);
        }
    }
}
