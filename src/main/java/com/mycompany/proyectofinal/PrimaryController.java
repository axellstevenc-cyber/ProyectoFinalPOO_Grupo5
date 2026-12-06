package com.mycompany.proyectofinal;

import com.mycompany.proyectofinal.eventos.EstadoEvento;
import com.mycompany.proyectofinal.eventos.Evento;
import com.mycompany.proyectofinal.gestores.GestorEventos;
import java.io.IOException;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.LocalDate;
import java.util.Locale;
import java.util.List;
import java.util.stream.Collectors;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class PrimaryController implements PantallaConContexto {

    @FXML private Label lblPeriodo;
    @FXML private Label lblCantidadEventos;
    @FXML private Label lblCostosMes;
    @FXML private TextField txtBusqueda;
    @FXML private TableView<Evento> tablaEventos;
    @FXML private TableColumn<Evento, String> colNombre;
    @FXML private TableColumn<Evento, String> colFecha;
    @FXML private TableColumn<Evento, String> colTipo;
    @FXML private TableColumn<Evento, String> colLugar;
    @FXML private TableColumn<Evento, Integer> colInvitados;
    @FXML private TableColumn<Evento, String> colEstado;
    @FXML private TableColumn<Evento, String> colCosto;

    private final GestorEventos gestorEventos = GestorEventos.getInstancia();
    private final ObservableList<Evento> eventosDelMes = FXCollections.observableArrayList();
    private YearMonth periodoActual = YearMonth.now();
    private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final DateTimeFormatter formatoMes = DateTimeFormatter.ofPattern("MMMM yyyy", new Locale("es", "HN"));

    @FXML
    private void initialize() {
        colNombre.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getNombreEvento()));
        colFecha.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getFechaHora().format(formatoFecha)));
        colTipo.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getTipoEvento().toString()));
        colLugar.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getLugar()));
        colInvitados.setCellValueFactory(celda -> new SimpleObjectProperty<>(celda.getValue().getCantidadInvitados()));
        colEstado.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getEstadoEvento().toString()));
        colCosto.setCellValueFactory(celda -> new SimpleStringProperty(String.format("L %.2f", celda.getValue().calcularTotal())));
        tablaEventos.setItems(eventosDelMes);
        txtBusqueda.textProperty().addListener((observable, anterior, actual) -> actualizarPantalla());
        tablaEventos.setRowFactory(tabla -> {
            TableRow<Evento> filaEvento = new TableRow<>();
            filaEvento.itemProperty().addListener((observable, valorAnterior, eventoActual) -> {
                filaEvento.getStyleClass().remove("fila-cancelada");
                if (eventoActual != null && eventoActual.getEstadoEvento() == EstadoEvento.CANCELADO) {
                    filaEvento.getStyleClass().add("fila-cancelada");
                }
            });
            return filaEvento;
        });
        tablaEventos.setOnMouseClicked(eventoMouse -> {
            if (eventoMouse.getClickCount() == 2 && tablaEventos.getSelectionModel().getSelectedItem() != null) {
                abrirDetalle();
            }
        });
        actualizarPantalla();
    }

    private void actualizarPantalla() {
        String busqueda = txtBusqueda.getText().trim().toLowerCase(Locale.ROOT);
        if (busqueda.isEmpty()) {
            eventosDelMes.setAll(gestorEventos.listarPorMesYAnio(periodoActual));
            String periodoFormateado = periodoActual.format(formatoMes);
            lblPeriodo.setText(periodoFormateado.substring(0, 1).toUpperCase(new Locale("es", "HN"))
                    + periodoFormateado.substring(1));
            lblCantidadEventos.setText("Eventos del mes: " + eventosDelMes.size());
            lblCostosMes.setText(String.format("Total no cancelado: L %.2f", gestorEventos.calcularTotalMes(periodoActual)));
        } else {
            List<Evento> coincidencias = gestorEventos.listarEventos().stream()
                    .filter(evento -> coincideBusqueda(evento, busqueda)).collect(Collectors.toList());
            eventosDelMes.setAll(coincidencias);
            lblPeriodo.setText("Resultados");
            lblCantidadEventos.setText("Eventos encontrados: " + coincidencias.size());
            double total = coincidencias.stream().filter(evento -> evento.getEstadoEvento() != EstadoEvento.CANCELADO)
                    .mapToDouble(Evento::calcularTotal).sum();
            lblCostosMes.setText(String.format("Total no cancelado: L %.2f", total));
        }
    }

    private boolean coincideBusqueda(Evento evento, String busqueda) {
        if (evento.getNombreEvento().toLowerCase(Locale.ROOT).contains(busqueda)
                || evento.getNombreCliente().toLowerCase(Locale.ROOT).contains(busqueda)) {
            return true;
        }
        try {
            return evento.getFechaHora().toLocalDate()
                    .equals(LocalDate.parse(busqueda, DateTimeFormatter.ofPattern("dd/MM/uuuu")));
        } catch (DateTimeParseException error) {
            return false;
        }
    }

    @Override
    public void recibirContexto(Object datoPantalla) {
        if (datoPantalla instanceof Evento) {
            Evento eventoDeReferencia = (Evento) datoPantalla;
            periodoActual = YearMonth.from(eventoDeReferencia.getFechaHora());
            actualizarPantalla();
        }
    }

    @FXML private void mesAnterior() { periodoActual = periodoActual.minusMonths(1); txtBusqueda.clear(); actualizarPantalla(); }
    @FXML private void mesSiguiente() { periodoActual = periodoActual.plusMonths(1); txtBusqueda.clear(); actualizarPantalla(); }
    @FXML private void nuevoEvento() { navegar("evento-formulario", null); }
    @FXML private void abrirProveedores() { navegar("proveedores", null); }
    @FXML private void abrirReportes() { navegar("reportes", null); }

    @FXML
    private void abrirDetalle() {
        Evento eventoSeleccionado = tablaEventos.getSelectionModel().getSelectedItem();
        if (eventoSeleccionado == null) {
            new Alert(Alert.AlertType.INFORMATION, "Selecciona un evento de la tabla.").showAndWait();
            return;
        }
        navegar("evento-detalle", eventoSeleccionado);
    }

    private void navegar(String nombrePantalla, Object datoPantalla) {
        try {
            App.mostrarPantalla(nombrePantalla, datoPantalla);
        } catch (IOException error) {
            new Alert(Alert.AlertType.ERROR, "No se pudo abrir la pantalla: " + error.getMessage()).showAndWait();
        }
    }
}
