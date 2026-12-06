package com.mycompany.proyectofinal;

import com.mycompany.proyectofinal.catalogo.Producto;
import com.mycompany.proyectofinal.cobros.DatosCobro;
import com.mycompany.proyectofinal.eventos.Evento;
import com.mycompany.proyectofinal.eventos.ProductoEvento;
import com.mycompany.proyectofinal.eventos.TipoEvento;
import com.mycompany.proyectofinal.gestores.GestorEventos;
import com.mycompany.proyectofinal.gestores.GestorProductos;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.converter.LocalDateStringConverter;

public class EventoFormularioController implements PantallaConContexto {
    @FXML private Label lblTitulo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCliente;
    @FXML private TextField txtContacto;
    @FXML private ComboBox<TipoEvento> cmbTipo;
    @FXML private DatePicker dpFecha;
    @FXML private TextField txtHora;
    @FXML private TextField txtDuracion;
    @FXML private TextField txtLugar;
    @FXML private TextField txtInvitados;
    @FXML private ComboBox<Producto> cmbProducto;
    @FXML private TableView<ProductoEvento> tablaLineas;
    @FXML private TableColumn<ProductoEvento, String> colServicio;
    @FXML private TableColumn<ProductoEvento, String> colProveedor;
    @FXML private TableColumn<ProductoEvento, String> colUnidad;
    @FXML private TableColumn<ProductoEvento, String> colCantidad;
    @FXML private TableColumn<ProductoEvento, String> colSubtotal;
    @FXML private Label lblSubtotal;
    @FXML private Label lblIsv;
    @FXML private Label lblTotal;

    private final GestorEventos gestorEventos = GestorEventos.getInstancia();
    private final GestorProductos gestorProductos = GestorProductos.getInstancia();
    private final ObservableList<ProductoEvento> serviciosDelEvento = FXCollections.observableArrayList();
    private Evento eventoOriginal;
    private final DateTimeFormatter formatoHora = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TipoEvento.values()));
        cmbProducto.setItems(FXCollections.observableArrayList(gestorProductos.listarDisponibles()));
        DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/uuuu");
        dpFecha.setConverter(new LocalDateStringConverter(formatoFecha, formatoFecha));
        dpFecha.setPromptText("dd/MM/aaaa");
        dpFecha.setValue(LocalDate.now().plusDays(1));
        txtHora.setText("18:00");
        txtDuracion.setText("1");
        txtInvitados.setText("1");
        colServicio.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getDescripcion()));
        colProveedor.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getNombreProveedor()));
        colUnidad.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().unidadCobro()));
        colCantidad.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(celda.getValue().cantidad(datosCobro()))));
        colSubtotal.setCellValueFactory(celda -> new SimpleStringProperty(String.format("L %.2f", celda.getValue().calcularSubtotal(datosCobro()))));
        tablaLineas.setItems(serviciosDelEvento);
        txtDuracion.textProperty().addListener((observable, valorAnterior, valorActual) -> actualizarTotales());
        txtInvitados.textProperty().addListener((observable, valorAnterior, valorActual) -> actualizarTotales());
    }

    @Override
    public void recibirContexto(Object datoPantalla) {
        if (datoPantalla instanceof Evento) {
            eventoOriginal = (Evento) datoPantalla;
            lblTitulo.setText("Editar evento · " + eventoOriginal.getCodigoEvento());
            txtNombre.setText(eventoOriginal.getNombreEvento());
            txtCliente.setText(eventoOriginal.getNombreCliente());
            txtContacto.setText(eventoOriginal.getContactoCliente());
            cmbTipo.setValue(eventoOriginal.getTipoEvento());
            dpFecha.setValue(eventoOriginal.getFechaHora().toLocalDate());
            txtHora.setText(eventoOriginal.getFechaHora().toLocalTime().format(formatoHora));
            txtDuracion.setText(String.valueOf(eventoOriginal.getDuracionHoras()));
            txtLugar.setText(eventoOriginal.getLugar());
            txtInvitados.setText(String.valueOf(eventoOriginal.getCantidadInvitados()));
            eventoOriginal.getListaProductosDelEvento().forEach(servicioExistente
                    -> serviciosDelEvento.add(new ProductoEvento(servicioExistente)));
        } else {
            lblTitulo.setText("Registrar evento");
        }
        actualizarTotales();
    }

    @FXML
    private void agregarServicio() {
        Producto producto = cmbProducto.getValue();
        if (producto == null) {
            mostrarError("Selecciona un servicio del catálogo.");
            return;
        }
        if (serviciosDelEvento.stream().anyMatch(servicioExistente
                -> servicioExistente.getCodigoProducto().equalsIgnoreCase(producto.getCodigoProducto()))) {
            mostrarError("Ese servicio ya está en el evento. Para cambiar su cantidad, "
                    + "actualiza los invitados o la duración según su forma de cobro.");
            return;
        }
        serviciosDelEvento.add(new ProductoEvento(producto, null));
        actualizarTotales();
    }

    @FXML
    private void quitarServicio() {
        ProductoEvento seleccionado = tablaLineas.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona una línea para quitar.");
            return;
        }
        serviciosDelEvento.remove(seleccionado);
        actualizarTotales();
    }

    @FXML
    private void guardarEvento() {
        Evento eventoGuardado;
        try {
            if (dpFecha.getValue() == null) {
                throw new IllegalArgumentException("Selecciona la fecha del evento.");
            }
            LocalTime horaInicio = LocalTime.parse(txtHora.getText().trim());
            LocalDateTime fechaHora = LocalDateTime.of(dpFecha.getValue(), horaInicio);
            int duracionHoras = Integer.parseInt(txtDuracion.getText().trim());
            int cantidadInvitados = Integer.parseInt(txtInvitados.getText().trim());
            ArrayList<ProductoEvento> servicios = new ArrayList<>(serviciosDelEvento);
            if (eventoOriginal == null) {
                eventoGuardado = gestorEventos.agregarEvento(txtNombre.getText(), txtCliente.getText(), txtContacto.getText(),
                        cmbTipo.getValue(), fechaHora, duracionHoras, txtLugar.getText(), cantidadInvitados, servicios);
            } else {
                gestorEventos.modificarEvento(eventoOriginal.getCodigoEvento(), txtNombre.getText(), txtCliente.getText(),
                        txtContacto.getText(), cmbTipo.getValue(), fechaHora, duracionHoras, txtLugar.getText(), cantidadInvitados, servicios);
                eventoGuardado = eventoOriginal;
            }
        } catch (NumberFormatException error) {
            mostrarError("La duración y la cantidad de invitados deben ser números enteros.");
            return;
        } catch (DateTimeParseException error) {
            mostrarError("Ingresa la hora con el formato HH:mm, por ejemplo 18:00.");
            return;
        } catch (IllegalArgumentException | IllegalStateException error) {
            mostrarError(error.getMessage() == null ? "No se pudo guardar el evento." : error.getMessage());
            return;
        }
        try {
            App.mostrarPantalla("primary", eventoGuardado);
        } catch (IOException error) {
            mostrarError("El evento se guardó, pero no se pudo abrir el listado: " + error.getMessage());
        }
    }

    @FXML private void volver() { navegarInicio(); }

    private DatosCobro datosCobro() {
        return new DatosCobro(valorEntero(txtDuracion.getText(), 1), valorEntero(txtInvitados.getText(), 1));
    }

    private int valorEntero(String valor, int valorPorDefecto) {
        try { return Integer.parseInt(valor.trim()); } catch (RuntimeException error) { return valorPorDefecto; }
    }

    private void actualizarTotales() {
        if (tablaLineas != null) tablaLineas.refresh();
        double subtotalEvento = 0;
        DatosCobro datosCobroEvento = datosCobro();
        for (ProductoEvento lineaServicio : serviciosDelEvento) {
            subtotalEvento += lineaServicio.calcularSubtotal(datosCobroEvento);
        }
        if (lblSubtotal != null) {
            lblSubtotal.setText(String.format("Subtotal: L %.2f", subtotalEvento));
            lblIsv.setText(String.format("ISV 15%%: L %.2f", subtotalEvento * 0.15));
            lblTotal.setText(String.format("Total: L %.2f", subtotalEvento * 1.15));
        }
    }

    private void navegarInicio() {
        try { App.mostrarPantalla("primary", eventoOriginal); }
        catch (IOException error) { mostrarError("No se pudo volver al inicio: " + error.getMessage()); }
    }

    private void mostrarError(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }
}
