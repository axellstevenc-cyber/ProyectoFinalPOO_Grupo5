package com.mycompany.proyectofinal;

import com.mycompany.proyectofinal.cobros.DatosCobro;
import com.mycompany.proyectofinal.eventos.EstadoEvento;
import com.mycompany.proyectofinal.eventos.Evento;
import com.mycompany.proyectofinal.eventos.GenerarCotizacion;
import com.mycompany.proyectofinal.eventos.ProductoEvento;
import com.mycompany.proyectofinal.gestores.GestorEventos;
import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;

public class EventoDetalleController implements PantallaConContexto {

    @FXML
    private Label lblNombre;
    @FXML
    private Label lblCliente;
    @FXML
    private Label lblDatos;
    @FXML
    private Label lblEstado;
    @FXML
    private Label lblSubtotal;
    @FXML
    private Label lblIsv;
    @FXML
    private Label lblTotal;
    @FXML
    private TableView<ProductoEvento> tablaLineas;
    @FXML
    private TableColumn<ProductoEvento, String> colServicio;
    @FXML
    private TableColumn<ProductoEvento, String> colProveedor;
    @FXML
    private TableColumn<ProductoEvento, String> colUnidad;
    @FXML
    private TableColumn<ProductoEvento, String> colCantidad;
    @FXML
    private TableColumn<ProductoEvento, String> colCosto;
    @FXML
    private TableColumn<ProductoEvento, String> colSubtotal;
    @FXML
    private Button btnConfirmar;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnRealizado;
    @FXML
    private Button btnEditar;
    private Evento eventoActual;
    private final GestorEventos gestorEventos = GestorEventos.getInstancia();
    private final DateTimeFormatter formatoFechaHora = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    private void initialize() {
        colServicio.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getDescripcion()));
        colProveedor.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getNombreProveedor()));
        colUnidad.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().unidadCobro()));
        colCantidad.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().cantidad(obtenerDatosCobro()))));
        colCosto.setCellValueFactory(celda -> new SimpleStringProperty(String.format("L %.2f", celda.getValue().getCostoUnitario())));
        colSubtotal.setCellValueFactory(celda -> new SimpleStringProperty(String.format("L %.2f", celda.getValue().calcularSubtotal(obtenerDatosCobro()))));
    }

    @Override
    public void recibirContexto(Object datoPantalla) {
        if (!(datoPantalla instanceof Evento)) {
            mostrarError("No se recibió un evento válido.");
            return;
        }
        eventoActual = (Evento) datoPantalla;
        refrescar();
    }

    private void refrescar() {
        lblNombre.setText(eventoActual.getNombreEvento() + " · " + eventoActual.getCodigoEvento());
        lblCliente.setText(eventoActual.getNombreCliente() + "  |  " + eventoActual.getContactoCliente());
        lblDatos.setText(String.format("%s  |  %s  |  %s  |  %d horas  |  %d invitados",
                eventoActual.getTipoEvento(), eventoActual.getFechaHora().format(formatoFechaHora), eventoActual.getLugar(),
                eventoActual.getDuracionHoras(), eventoActual.getCantidadInvitados()));
        lblEstado.setText("Estado: " + eventoActual.getEstadoEvento());
        tablaLineas.setItems(FXCollections.observableArrayList(eventoActual.getListaProductosDelEvento()));
        lblSubtotal.setText(String.format("Subtotal: L %.2f", eventoActual.calcularSubtotalEvento()));
        lblIsv.setText(String.format("ISV 15%%: L %.2f", eventoActual.calcularISV()));
        lblTotal.setText(String.format("Total: L %.2f", eventoActual.calcularTotal()));
        EstadoEvento estado = eventoActual.getEstadoEvento();
        boolean modificable = estado == EstadoEvento.COTIZADO || estado == EstadoEvento.CONFIRMADO;

        btnConfirmar.setDisable(estado != EstadoEvento.COTIZADO);
        btnCancelar.setDisable(!modificable);
        btnRealizado.setDisable(estado != EstadoEvento.CONFIRMADO);
        btnEditar.setDisable(!modificable);

    }

    private DatosCobro obtenerDatosCobro() {
        return eventoActual == null ? new DatosCobro(1, 1) : eventoActual.generarDatosCobro();
    }

    @FXML
    private void editar() {
        navegar("evento-formulario", eventoActual);
    }

    @FXML
    private void cotizar() {
        if (!eventoActual.tieneServicios()) {
            mostrarError("Agrega al menos un servicio antes de generar la cotización.");
            return;
        }
        FileChooser selectorArchivos = new FileChooser();
        selectorArchivos.setTitle("Guardar cotización");
        selectorArchivos.setInitialFileName("Cotizacion-" + eventoActual.getCodigoEvento() + ".txt");
        selectorArchivos.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivo de texto", "*.txt"));
        File archivoCotizacion = selectorArchivos.showSaveDialog(tablaLineas.getScene().getWindow());
        if (archivoCotizacion == null) {
            return;
        }
        if (!archivoCotizacion.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".txt")) {
            archivoCotizacion = new File(archivoCotizacion.getParentFile(), archivoCotizacion.getName() + ".txt");
        }
        try {
            GenerarCotizacion.generarCotizacion(eventoActual, archivoCotizacion);
            new Alert(Alert.AlertType.INFORMATION, "Cotización guardada en:\n" + archivoCotizacion.getAbsolutePath()).showAndWait();
        } catch (IOException | RuntimeException error) {
            mostrarError(error.getMessage() == null ? "No se pudo generar la cotización." : error.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        Alert dialogoConfirmacion = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar este evento?");
        dialogoConfirmacion.setHeaderText(eventoActual.getNombreEvento());
        if (dialogoConfirmacion.showAndWait().filter(respuesta -> respuesta == javafx.scene.control.ButtonType.OK).isPresent()) {
            try {
                gestorEventos.eliminarEvento(eventoActual.getCodigoEvento());
                inicio();
            } catch (RuntimeException error) {
                mostrarError(error.getMessage());
            }
        }
    }

    @FXML
    private void confirmar() {
        cambiarEstado(EstadoEvento.CONFIRMADO);
    }

    @FXML
    private void cancelar() {
        cambiarEstado(EstadoEvento.CANCELADO);
    }

    @FXML
    private void marcarRealizado() {
        cambiarEstado(EstadoEvento.REALIZADO);
    }

    private void cambiarEstado(EstadoEvento nuevoEstado) {
        try {
            if (nuevoEstado == EstadoEvento.CONFIRMADO) {
                gestorEventos.confirmarEvento(eventoActual.getCodigoEvento());
                refrescar();
                App.mostrarPantalla("primary", eventoActual);
            } else if (nuevoEstado == EstadoEvento.CANCELADO) {
                gestorEventos.cancelarEvento(eventoActual.getCodigoEvento());
                refrescar();
                App.mostrarPantalla("primary", eventoActual);
            } else {
                gestorEventos.marcarRealizado(eventoActual.getCodigoEvento());
                refrescar();
            }
        } catch (RuntimeException | IOException error) {
            mostrarError(error.getMessage());
        }
    }

    @FXML
    private void inicio() {
        navegar("primary", eventoActual);
    }

    private void navegar(String nombrePantalla, Object datoPantalla) {
        try {
            App.mostrarPantalla(nombrePantalla, datoPantalla);
        } catch (IOException error) {
            mostrarError("No se pudo abrir la pantalla: " + error.getMessage());
        }
    }

    private void mostrarError(String mensajeError) {
        new Alert(Alert.AlertType.ERROR, mensajeError).showAndWait();
    }
}
