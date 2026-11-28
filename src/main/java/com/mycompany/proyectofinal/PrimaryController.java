package com.mycompany.proyectofinal;

import com.mycompany.proyectofinal.eventos.EstadoEvento;
import com.mycompany.proyectofinal.eventos.Evento;
import com.mycompany.proyectofinal.eventos.TipoEvento;
import com.mycompany.proyectofinal.gestores.GestorEventos;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Formatter;
import java.util.List;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

public class PrimaryController {

    ObservableList<Evento> listaEventoMes;
    @FXML
    private Label lblPeriodo;
    @FXML
    private Label lblCantidadEventos;
    @FXML
    private Label lblCostosMes;
    @FXML
    private TableView<Evento> tablaEventos;
    @FXML
    private TableColumn<Evento, String> colNombre;
    @FXML
    private TableColumn<Evento, String> colFecha;
    @FXML
    private TableColumn<Evento, String> colTipo;
    @FXML
    private TableColumn<Evento, String> colLugar;
    @FXML
    private TableColumn<Evento, Integer> colInvitados;
    @FXML
    private TableColumn<Evento, Double> colCosto;
    @FXML
    private Button aumentarYearMonth;
    @FXML
    private Button disminuirYearMonth;
    private YearMonth periodoActual;
    private final DateTimeFormatter formatoMes = DateTimeFormatter.ofPattern("MMMM yyyy");
    private GestorEventos gestor;
    private DateTimeFormatter formatoFechaHora = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    public void initialize() {
        periodoActual = YearMonth.now();
        gestor = GestorEventos.getInstancia();
        listaEventoMes = FXCollections.observableArrayList();
        colNombre.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getNombreEvento()));
        colFecha.setCellValueFactory(celda
                -> new SimpleStringProperty(celda.getValue().getFechaHora().format(formatoFechaHora)));
        colTipo.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getTipoEvento().toString())); // Si tipo ya es String, quita .toString()
        colLugar.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getLugar()));
        colInvitados.setCellValueFactory(celda -> new SimpleObjectProperty<>(celda.getValue().getCantidadInvitados()));
        colCosto.setCellValueFactory(celda -> new SimpleObjectProperty<>(celda.getValue().calcularTotal()));
        tablaEventos.setItems(listaEventoMes);
        actualizarPantalla();

    }

    public void actualizarPantalla() {
        listaEventoMes.setAll(gestor.listarPorMesaYAnio(periodoActual));
        String textPeriodoActual = periodoActual.format(formatoMes);
        textPeriodoActual = textPeriodoActual.substring(0, 1).toUpperCase() + textPeriodoActual.substring(1);
        lblPeriodo.setText(textPeriodoActual);
        lblCantidadEventos.setText(String.format("Eventos en el mes: %d", listaEventoMes.size()));
        lblCostosMes.setText(String.format("Costos del mes : L %.2f", gestor.calcularTotalMes(periodoActual)));
    }

    @FXML
    public void aumentarMes() {
        periodoActual = periodoActual.plusMonths(1);
        actualizarPantalla();
    }

    @FXML
    public void disminuirMes() {
        periodoActual = periodoActual.minusMonths(1);;
        actualizarPantalla();
    }
}
