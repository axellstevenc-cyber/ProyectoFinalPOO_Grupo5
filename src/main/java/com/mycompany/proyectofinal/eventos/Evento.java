/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofinal.eventos;

import com.mycompany.proyectofinal.cobros.DatosCobro;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 *
 * @author axelher67
 */
public class Evento implements Serializable {

    private static final long serialVersionUID = 4167307604196440778L;
    private static final double PORCENTAJE_ISV = 0.15;
    private final String codigoEvento;
    private String nombreEvento;
    private String nombreCliente;
    private String contactoCliente;
    private TipoEvento tipoEvento;
    private LocalDateTime fechaHora;
    private int duracionHoras;
    private String lugar;
    private int cantidadInvitados;
    private EstadoEvento estadoEvento;
    private ArrayList<ProductoEvento> listaProductosDelEvento;

    public Evento(String codigoEvento, String nombreEvento, String nombreCliente, String contactoCliente, TipoEvento tipoEvento, LocalDateTime fechaHora, int duracionHoras,
            String lugar, int cantidadInvitados) {
        if (codigoEvento == null || codigoEvento.isBlank()) {
            throw new IllegalArgumentException("El codigo es obligatorio.");
        }
        this.codigoEvento = codigoEvento;
        setNombreEvento(nombreEvento);
        setNombreCliente(nombreCliente);
        setContactoCliente(contactoCliente);
        setTipoEvento(tipoEvento);
        setFechaHora(fechaHora);
        setDuracionHoras(duracionHoras);
        setLugar(lugar);
        setCantidadInvitados(cantidadInvitados);
        this.estadoEvento = EstadoEvento.COTIZADO;
        listaProductosDelEvento = new ArrayList<>();
    }

    public String getCodigoEvento() {
        return codigoEvento;
    }

    public String getNombreEvento() {
        return nombreEvento;
    }

    public void setNombreEvento(String nombreEvento) {
        if (nombreEvento == null || nombreEvento.isBlank()) {
            throw new IllegalArgumentException("El nombre del evento es obligatorio.");
        }
        this.nombreEvento = nombreEvento.trim();
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        if (nombreCliente == null || nombreCliente.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio.");
        }
        this.nombreCliente = nombreCliente.trim();
    }

    public String getContactoCliente() {
        return contactoCliente;
    }

    public void setContactoCliente(String contactoCliente) {
        if (contactoCliente == null || contactoCliente.isBlank()) {
            throw new IllegalArgumentException("El teléfono o correo de contacto es obligatorio.");
        }
        contactoCliente = contactoCliente.trim();
        if (contactoCliente.contains("@")) {
            int arroba = contactoCliente.indexOf('@');
            int punto = contactoCliente.lastIndexOf('.');
            if (arroba < 1 || punto < arroba + 2 || punto == contactoCliente.length() - 1 || contactoCliente.contains(" ")) {
                throw new IllegalArgumentException("El correo no tiene un formato válido.");
            }
        } else {
            if (contactoCliente.length() != 8) {
                throw new IllegalArgumentException("El teléfono debe tener 8 dígitos.");
            }
            for (int i = 0; i < contactoCliente.length(); i++) {
                if (!Character.isDigit(contactoCliente.charAt(i))) {
                    throw new IllegalArgumentException("El teléfono solo puede contener números.");
                }
            }
        }
        this.contactoCliente = contactoCliente;
    }

    public TipoEvento getTipoEvento() {
        return tipoEvento;
    }

    public void setTipoEvento(TipoEvento tipoEvento) {
        if (tipoEvento == null) {
            throw new IllegalArgumentException("El tipo del evento es obligatorio.");
        }
        this.tipoEvento = tipoEvento;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        if (fechaHora == null) {
            throw new IllegalArgumentException("La fecha y hora son obligatorias");
        }
        this.fechaHora = fechaHora;
    }

    public int getDuracionHoras() {
        return duracionHoras;
    }

    public void setDuracionHoras(int duracionHoras) {
        if (duracionHoras < 1) {
            throw new IllegalArgumentException("La duración debe ser de al menos 1 hora.");
        }
        this.duracionHoras = duracionHoras;
    }

    public String getLugar() {
        return lugar;
    }

    public void setLugar(String lugar) {
        if (lugar == null || lugar.isBlank()) {
            throw new IllegalArgumentException("El lugar del evento es obligatorio.");
        }
        this.lugar = lugar.trim();
    }

    public int getCantidadInvitados() {
        return cantidadInvitados;
    }

    public void setCantidadInvitados(int cantidadInvitados) {
        if (cantidadInvitados < 1) {
            throw new IllegalArgumentException("Los invitados deben ser mayores a 0.");
        }
        this.cantidadInvitados = cantidadInvitados;
    }

    public EstadoEvento getEstadoEvento() {
        return estadoEvento;
    }

    public ArrayList<ProductoEvento> getListaProductosDelEvento() {
        return new ArrayList<>(listaProductosDelEvento);
    }

    public ProductoEvento buscarProductoEvento(String codigo) {
        for (ProductoEvento pe : listaProductosDelEvento) {
            if (pe.getCodigoProducto().equalsIgnoreCase(codigo)) {
                return pe;
            }
        }
        return null;
    }

    public void agregarProductoEvento(ProductoEvento pe) {
        if (pe == null) {
            throw new IllegalArgumentException("El producto del evento es obligatorio.");
        }
        if (buscarProductoEvento(pe.getCodigoProducto()) != null) {
            throw new IllegalArgumentException("Este producto ya está en el evento");
        }
        listaProductosDelEvento.add(pe);
    }

    public void quitarProductoEvento(String codigo) {
        ProductoEvento pe = buscarProductoEvento(codigo);

        if (pe == null) {
            throw new IllegalArgumentException("Ese producto no está en el evento.");
        }

        listaProductosDelEvento.remove(pe);

    }

    public void reemplazarProductosEvento(ArrayList<ProductoEvento> productos) {
        if (productos == null) {
            throw new IllegalArgumentException("La lista de productos es obligatoria.");
        }
        ArrayList<ProductoEvento> copia = new ArrayList<>();
        for (ProductoEvento producto : productos) {
            if (producto == null || copia.stream().anyMatch(productoExistente
                    -> productoExistente.getCodigoProducto().equalsIgnoreCase(producto.getCodigoProducto()))) {
                throw new IllegalArgumentException("La lista contiene productos inválidos o repetidos.");
            }
            copia.add(new ProductoEvento(producto));
        }
        listaProductosDelEvento = copia;
    }

    public void modificarCantidad(String codigo, Integer cantidad) {
        ProductoEvento pe = buscarProductoEvento(codigo);
        if (pe == null) {
            throw new IllegalArgumentException("Ese producto no está en el evento.");
        }

        pe.setCantidadManual(cantidad);

    }

    public boolean tieneServicios() {
        return !listaProductosDelEvento.isEmpty();
    }

    public double calcularSubtotalEvento() {
        DatosCobro datosEvento = generarDatosCobro();
        double subtotalEvento = 0;
        for (ProductoEvento pe : listaProductosDelEvento) {
            subtotalEvento += pe.calcularSubtotal(datosEvento);
        }
        return subtotalEvento;
    }

    public double calcularISV() {
        return calcularSubtotalEvento() * PORCENTAJE_ISV;
    }

    public double calcularTotal() {
        double subtotal = calcularSubtotalEvento();
        return subtotal + subtotal * PORCENTAJE_ISV;
    }

    public DatosCobro generarDatosCobro() {
        DatosCobro datosEvento = new DatosCobro(duracionHoras, cantidadInvitados);
        return datosEvento;
    }

    public void confirmarEvento() {
        if (estadoEvento != EstadoEvento.COTIZADO) {
            throw new IllegalStateException("Solo se puede confirmar un evento cotizado. Estado actual: " + estadoEvento);
        }
        estadoEvento = EstadoEvento.CONFIRMADO;
    }

    public void cancelarEvento() {
        if (estadoEvento != EstadoEvento.COTIZADO && estadoEvento != EstadoEvento.CONFIRMADO) {
            throw new IllegalStateException("Solo se puede cancelar un evento cotizado o confirmado. Estado actual: " + estadoEvento);
        }
        estadoEvento = EstadoEvento.CANCELADO;
    }

    public void marcarRealizado() {
        if (estadoEvento != EstadoEvento.CONFIRMADO) {
            throw new IllegalStateException("Solo se puede marcar como realizado un evento confirmado. Estado actual: " + estadoEvento);
        }
        estadoEvento = EstadoEvento.REALIZADO;
    }

    @Override
    public String toString() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return codigoEvento + " - " + nombreEvento + " | Cliente: " + nombreCliente + " | Tipo: " + tipoEvento + " | Fecha: " + fechaHora.format(formato)
                + " | Lugar: " + lugar + " | Invitados: " + cantidadInvitados + " | Estado: " + estadoEvento + " | Servicios: " + listaProductosDelEvento.size();
    }

}
