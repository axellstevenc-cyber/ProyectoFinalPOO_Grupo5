package com.mycompany.proyectofinal;

import com.mycompany.proyectofinal.catalogo.CategoriaProducto;
import com.mycompany.proyectofinal.catalogo.Producto;
import com.mycompany.proyectofinal.catalogo.Proveedor;
import com.mycompany.proyectofinal.cobros.PorEvento;
import com.mycompany.proyectofinal.cobros.PorHora;
import com.mycompany.proyectofinal.cobros.PorInvitado;
import com.mycompany.proyectofinal.cobros.TipoCobro;
import com.mycompany.proyectofinal.gestores.GestorProductos;
import com.mycompany.proyectofinal.gestores.GestorProveedores;
import java.io.IOException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class ProveedoresController {

    @FXML
    private TableView<Proveedor> tablaProveedores;
    @FXML
    private TableColumn<Proveedor, String> colProvCodigo;
    @FXML
    private TableColumn<Proveedor, String> colProvNombre;
    @FXML
    private TableColumn<Proveedor, String> colProvContacto;
    @FXML
    private TableColumn<Proveedor, String> colProvEstado;
    @FXML
    private Label lblCodigoProveedor;
    @FXML
    private TextField txtNombreProveedor;
    @FXML
    private TextField txtContactoProveedor;
    @FXML
    private TableView<Producto> tablaProductos;
    @FXML
    private TableColumn<Producto, String> colProdCodigo;
    @FXML
    private TableColumn<Producto, String> colProdDescripcion;
    @FXML
    private TableColumn<Producto, String> colProdCategoria;
    @FXML
    private TableColumn<Producto, String> colProdCosto;
    @FXML
    private TableColumn<Producto, String> colProdCobro;
    @FXML
    private TableColumn<Producto, String> colProdEstado;
    @FXML
    private Label lblCodigoProducto;
    @FXML
    private TextField txtDescripcion;
    @FXML
    private ComboBox<CategoriaProducto> cmbCategoria;
    @FXML
    private TextField txtCosto;
    @FXML
    private ComboBox<Proveedor> cmbProveedor;
    @FXML
    private ComboBox<String> cmbTipoCobro;

    private final GestorProveedores gestorProveedores = GestorProveedores.getInstancia();
    private final GestorProductos gestorProductos = GestorProductos.getInstancia();

    @FXML
    private void initialize() {
        colProvCodigo.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getCodigoProveedor()));
        colProvNombre.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getNombre()));
        colProvContacto.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getContacto()));
        colProvEstado.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().isActivo() ? "Activo" : "Inactivo"));
        colProdCodigo.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getCodigoProducto()));
        colProdDescripcion.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getDescripcion()));
        colProdCategoria.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getCategoria().toString()));
        colProdCosto.setCellValueFactory(celda -> new SimpleStringProperty(String.format("L %.2f", celda.getValue().getCostoUnitario())));
        colProdCobro.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getTipoCobro().getUnidad()));
        colProdEstado.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().estaDisponible() ? "Disponible" : "Inactivo"));
        cmbCategoria.setItems(FXCollections.observableArrayList(CategoriaProducto.values()));
        cmbTipoCobro.setItems(FXCollections.observableArrayList("Por invitado", "Por evento", "Por hora"));
        tablaProveedores.getSelectionModel().selectedItemProperty()
                .addListener((observable, proveedorAnterior, proveedorSeleccionado)
                        -> seleccionarProveedor(proveedorSeleccionado));
        tablaProductos.getSelectionModel().selectedItemProperty()
                .addListener((observable, productoAnterior, productoSeleccionado)
                        -> seleccionarProducto(productoSeleccionado));
        actualizarListas();
    }

    @FXML
    private void guardarProveedor() {
        try {
            if (lblCodigoProveedor.getText().isBlank()) {
                gestorProveedores.agregarProveedor(txtNombreProveedor.getText(), txtContactoProveedor.getText());
            } else {
                gestorProveedores.modificarProveedor(lblCodigoProveedor.getText(), txtNombreProveedor.getText(), txtContactoProveedor.getText());
            }
            limpiarProveedor();
            actualizarListas();
        } catch (RuntimeException error) {
            mostrarError(error.getMessage());
        }
    }

    @FXML
    private void alternarProveedor() {
        Proveedor proveedor = tablaProveedores.getSelectionModel().getSelectedItem();
        if (proveedor == null) {
            mostrarError("Selecciona un proveedor.");
            return;
        }
        try {
            if (proveedor.isActivo()) {
                gestorProveedores.darDeBajaProveedor(proveedor.getCodigoProveedor());
            } else {
                gestorProveedores.reactivarProveedor(proveedor.getCodigoProveedor());
            }
            actualizarListas();
            tablaProveedores.getSelectionModel().select(proveedor);
            tablaProveedores.refresh();
            tablaProductos.refresh();
        } catch (RuntimeException error) {
            mostrarError(error.getMessage());
        }
    }

    @FXML
    private void limpiarProveedor() {
        lblCodigoProveedor.setText("");
        txtNombreProveedor.clear();
        txtContactoProveedor.clear();
        tablaProveedores.getSelectionModel().clearSelection();
        tablaProductos.setItems(FXCollections.observableArrayList(gestorProductos.listarProductos()));
    }

    @FXML
    private void guardarProducto() {
        try {
            Proveedor proveedor = cmbProveedor.getValue();
            if (proveedor == null) {
                throw new IllegalArgumentException("Selecciona el proveedor del servicio.");
            }
            CategoriaProducto categoriaSeleccionada = cmbCategoria.getValue();
            if (categoriaSeleccionada == null) {
                throw new IllegalArgumentException("Selecciona la categoría.");
            }
            TipoCobro formaCobroSeleccionada = crearTipoCobro(cmbTipoCobro.getValue());
            double costoUnitario = Double.parseDouble(txtCosto.getText().trim().replace(',', '.'));
            if (lblCodigoProducto.getText().isBlank()) {
                gestorProductos.agregarProducto(txtDescripcion.getText(), categoriaSeleccionada,
                        costoUnitario, proveedor, formaCobroSeleccionada);
            } else {
                gestorProductos.modificarProducto(lblCodigoProducto.getText(), txtDescripcion.getText(),
                        categoriaSeleccionada, costoUnitario, proveedor, formaCobroSeleccionada);
            }
            limpiarProducto();
            actualizarListas();
        } catch (RuntimeException error) {
            mostrarError(error.getMessage() == null ? "Revisa los datos del servicio." : error.getMessage());
        }
    }

    @FXML
    private void alternarProducto() {
        Producto producto = tablaProductos.getSelectionModel().getSelectedItem();
        if (producto == null) {
            mostrarError("Selecciona un servicio.");
            return;
        }
        try {
            if (producto.isActivo()) {
                gestorProductos.darDeBajaProducto(producto.getCodigoProducto());
            } else {
                gestorProductos.reactivarProducto(producto.getCodigoProducto());
            }
            actualizarListas();
            tablaProductos.getSelectionModel().select(producto);
            tablaProveedores.refresh();
            tablaProductos.refresh();
        } catch (RuntimeException error) {
            mostrarError(error.getMessage());
        }
    }

    @FXML
    private void limpiarProducto() {
        lblCodigoProducto.setText("");
        txtDescripcion.clear();
        txtCosto.clear();
        cmbCategoria.getSelectionModel().clearSelection();
        cmbTipoCobro.getSelectionModel().clearSelection();
        cmbProveedor.getSelectionModel().clearSelection();
        tablaProductos.getSelectionModel().clearSelection();
    }

    @FXML
    private void inicio() {
        try {
            App.mostrarPantalla("primary", null);
        } catch (IOException error) {
            mostrarError("No se pudo volver al inicio: " + error.getMessage());
        }
    }

    private void seleccionarProveedor(Proveedor proveedor) {
        if (proveedor == null) {
            return;
        }
        lblCodigoProveedor.setText(proveedor.getCodigoProveedor());
        txtNombreProveedor.setText(proveedor.getNombre());
        txtContactoProveedor.setText(proveedor.getContacto());
        tablaProductos.setItems(FXCollections.observableArrayList(gestorProductos.listarPorProveedor(proveedor)));
    }

    private void seleccionarProducto(Producto producto) {
        if (producto == null) {
            return;
        }
        lblCodigoProducto.setText(producto.getCodigoProducto());
        txtDescripcion.setText(producto.getDescripcion());
        cmbCategoria.setValue(producto.getCategoria());
        txtCosto.setText(String.valueOf(producto.getCostoUnitario()));
        cmbProveedor.setValue(gestorProveedores.buscarProveedor(producto.getProveedor().getCodigoProveedor()));
        cmbTipoCobro.setValue(nombreTipoCobro(producto.getTipoCobro()));
    }

    private void actualizarListas() {
        tablaProveedores.setItems(FXCollections.observableArrayList(gestorProveedores.listarProveedores()));
        cmbProveedor.setItems(FXCollections.observableArrayList(gestorProveedores.listarProveedores()));
        Proveedor proveedorSeleccionado = tablaProveedores.getSelectionModel().getSelectedItem();
        if (proveedorSeleccionado != null) {
            tablaProductos.setItems(FXCollections.observableArrayList(gestorProductos.listarPorProveedor(proveedorSeleccionado)));
        } else {
            tablaProductos.setItems(FXCollections.observableArrayList(gestorProductos.listarProductos()));
        }
    }

    private TipoCobro crearTipoCobro(String formaCobro) {
        if ("Por invitado".equals(formaCobro)) {
            return new PorInvitado();
        }
        if ("Por evento".equals(formaCobro)) {
            return new PorEvento();
        }
        if ("Por hora".equals(formaCobro)) {
            return new PorHora();
        }
        throw new IllegalArgumentException("Selecciona la forma de cobro.");
    }

    private String nombreTipoCobro(TipoCobro formaCobro) {
        if (formaCobro instanceof PorInvitado) {
            return "Por invitado";
        }
        if (formaCobro instanceof PorHora) {
            return "Por hora";
        }
        return "Por evento";
    }

    private void mostrarError(String mensajeError) {
        new Alert(Alert.AlertType.ERROR, mensajeError).showAndWait();
    }
}
