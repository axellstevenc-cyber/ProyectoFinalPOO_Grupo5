package com.mycompany.proyectofinal;

import com.mycompany.proyectofinal.eventos.Evento;
import com.mycompany.proyectofinal.eventos.TipoEvento;
import com.mycompany.proyectofinal.gestores.GestorEventos;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.Map;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.util.converter.LocalDateStringConverter;

public class ReportesController {
    @FXML private DatePicker dpInicio;
    @FXML private DatePicker dpFin;
    @FXML private TableView<Evento> tablaFechas;
    @FXML private TableColumn<Evento, String> colFechaEvento;
    @FXML private TableColumn<Evento, String> colNombreEvento;
    @FXML private TableColumn<Evento, String> colTipoEvento;
    @FXML private TableColumn<Evento, String> colCostoEvento;
    @FXML private TableView<ResumenTipo> tablaTipos;
    @FXML private TableColumn<ResumenTipo, String> colTipo;
    @FXML private TableColumn<ResumenTipo, String> colCantidad;
    @FXML private TableColumn<ResumenTipo, String> colTotal;
    @FXML private TableColumn<ResumenTipo, String> colPromedio;
    @FXML private Label lblResumenFechas;
    @FXML private Label lblResumenTipos;
    @FXML private Label lblPeriodoFechas;
    @FXML private Label lblPeriodoTipos;

    private final GestorEventos gestorEventos = GestorEventos.getInstancia();
    private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    private void initialize() {
        DateTimeFormatter formatoEntrada = DateTimeFormatter.ofPattern("dd/MM/uuuu");
        dpInicio.setConverter(new LocalDateStringConverter(formatoEntrada, formatoEntrada));
        dpFin.setConverter(new LocalDateStringConverter(formatoEntrada, formatoEntrada));
        dpInicio.setPromptText("dd/MM/aaaa");
        dpFin.setPromptText("dd/MM/aaaa");
        dpInicio.setValue(LocalDate.now().withDayOfMonth(1));
        dpFin.setValue(LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth()));
        colFechaEvento.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getFechaHora().format(formatoFecha)));
        colNombreEvento.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getNombreEvento()));
        colTipoEvento.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getTipoEvento().toString()));
        colCostoEvento.setCellValueFactory(celda -> new SimpleStringProperty(String.format("L %.2f", celda.getValue().calcularTotal())));
        colTipo.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().tipoEvento.toString()));
        colCantidad.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().cantidadEventos)));
        colTotal.setCellValueFactory(celda -> new SimpleStringProperty(String.format("L %.2f", celda.getValue().montoTotal)));
        colPromedio.setCellValueFactory(celda -> new SimpleStringProperty(String.format("L %.2f", celda.getValue().costoPromedio)));
        lblPeriodoFechas.setText("Selecciona un rango y genera el reporte.");
        lblPeriodoTipos.setText("Selecciona un rango y genera el reporte.");
    }

    @FXML
    private void generarPorFechas() {
        try {
            LocalDate fechaInicio = obtenerInicio();
            LocalDate fechaFin = obtenerFin();
            java.util.List<Evento> eventosEnPeriodo = gestorEventos.listarParaReporte(fechaInicio, fechaFin);
            tablaFechas.setItems(FXCollections.observableArrayList(eventosEnPeriodo));
            double totalFacturado = eventosEnPeriodo.stream().mapToDouble(Evento::calcularTotal).sum();
            lblResumenFechas.setText(String.format("Eventos: %d    Total facturado: L %.2f",
                    eventosEnPeriodo.size(), totalFacturado));
            actualizarPeriodo(lblPeriodoFechas, fechaInicio, fechaFin);
            if (eventosEnPeriodo.isEmpty()) new Alert(Alert.AlertType.INFORMATION, "No hay eventos no cancelados en el rango seleccionado.").showAndWait();
        } catch (RuntimeException error) { mostrarError(error.getMessage()); }
    }

    @FXML
    private void generarPorTipo() {
        try {
            LocalDate fechaInicio = dpInicio.getValue();
            LocalDate fechaFin = dpFin.getValue();
            boolean todosLosEventos = fechaInicio == null && fechaFin == null;
            if (todosLosEventos) {
                fechaInicio = LocalDate.MIN;
                fechaFin = LocalDate.MAX;
            } else if (fechaInicio == null || fechaFin == null) {
                throw new IllegalArgumentException("Indica ambas fechas o deja las dos vacías para consultar todos los eventos.");
            }
            java.util.List<Evento> eventosEnPeriodo = gestorEventos.listarParaReporte(fechaInicio, fechaFin);
            Map<TipoEvento, ResumenTipo> resumenPorTipo = new EnumMap<>(TipoEvento.class);
            for (Evento evento : eventosEnPeriodo) {
                ResumenTipo resumenDelTipo = resumenPorTipo.computeIfAbsent(evento.getTipoEvento(), ResumenTipo::new);
                resumenDelTipo.cantidadEventos++;
                resumenDelTipo.montoTotal += evento.calcularTotal();
            }
            resumenPorTipo.values().forEach(resumenDelTipo
                    -> resumenDelTipo.costoPromedio = resumenDelTipo.montoTotal / resumenDelTipo.cantidadEventos);
            tablaTipos.setItems(FXCollections.observableArrayList(resumenPorTipo.values()));
            lblResumenTipos.setText(String.format("Tipos de evento: %d    Eventos: %d",
                    resumenPorTipo.size(), eventosEnPeriodo.size()));
            if (todosLosEventos) {
                lblPeriodoTipos.setText("Período consultado: todos los eventos");
            } else {
                actualizarPeriodo(lblPeriodoTipos, fechaInicio, fechaFin);
            }
            if (eventosEnPeriodo.isEmpty()) new Alert(Alert.AlertType.INFORMATION, "No hay eventos no cancelados en el rango seleccionado.").showAndWait();
        } catch (RuntimeException error) { mostrarError(error.getMessage()); }
    }

    @FXML
    private void inicio() {
        try { App.mostrarPantalla("primary", null); }
        catch (IOException error) { mostrarError("No se pudo volver al inicio: " + error.getMessage()); }
    }

    private LocalDate obtenerInicio() {
        if (dpInicio.getValue() == null) throw new IllegalArgumentException("Indica la fecha de inicio.");
        return dpInicio.getValue();
    }

    private LocalDate obtenerFin() {
        if (dpFin.getValue() == null) throw new IllegalArgumentException("Indica la fecha de fin.");
        return dpFin.getValue();
    }

    private void actualizarPeriodo(Label etiquetaPeriodo, LocalDate fechaInicio, LocalDate fechaFin) {
        etiquetaPeriodo.setText("Período consultado: " + fechaInicio.format(formatoFecha)
                + " al " + fechaFin.format(formatoFecha));
    }

    private void mostrarError(String mensajeError) { new Alert(Alert.AlertType.ERROR, mensajeError).showAndWait(); }

    public static final class ResumenTipo {
        private final TipoEvento tipoEvento;
        private int cantidadEventos;
        private double montoTotal;
        private double costoPromedio;
        private ResumenTipo(TipoEvento tipoEvento) { this.tipoEvento = tipoEvento; }
    }
}
