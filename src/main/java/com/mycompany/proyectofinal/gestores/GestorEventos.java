package com.mycompany.proyectofinal.gestores;

import com.mycompany.proyectofinal.eventos.EstadoEvento;
import com.mycompany.proyectofinal.eventos.Evento;
import com.mycompany.proyectofinal.eventos.ProductoEvento;
import com.mycompany.proyectofinal.eventos.TipoEvento;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;

/**
 *
 * @author axelher67
 */
public class GestorEventos implements Serializable {

    private static final String ARCHIVO = "Archivos/gestorEventos.txt";
    private static GestorEventos instancia;
    private ArrayList<Evento> eventos;
    private int siguienteCodigo = 1;

    private GestorEventos() {
        eventos = new ArrayList<>();
        cargarDatos();
    }

    public static GestorEventos getInstancia() {
        if (instancia == null) {
            instancia = new GestorEventos();
        }
        return instancia;
    }

    public Evento agregarEvento(String nombreEvento, String nombreCliente, String contactoCliente,
            TipoEvento tipoEvento, LocalDateTime fechaHora, int duracionHoras, String lugar,
            int cantidadInvitados) {
        return agregarEvento(nombreEvento, nombreCliente, contactoCliente, tipoEvento, fechaHora,
                duracionHoras, lugar, cantidadInvitados, new ArrayList<>());
    }

    public Evento agregarEvento(String nombreEvento, String nombreCliente, String contactoCliente,
            TipoEvento tipoEvento, LocalDateTime fechaHora, int duracionHoras, String lugar,
            int cantidadInvitados, ArrayList<ProductoEvento> servicios) {
        validarFechaNueva(fechaHora);
        String codigo = String.format("EVE-%03d", siguienteCodigo);
        Evento e = new Evento(codigo, nombreEvento, nombreCliente, contactoCliente, tipoEvento,
                fechaHora, duracionHoras, lugar, cantidadInvitados);
        e.reemplazarProductosEvento(servicios);
        eventos.add(e);
        siguienteCodigo++;
        guardarDatos();
        return e;
    }

    public Evento buscarEvento(String codigo) {
        for (Evento e : eventos) {
            if (e.getCodigoEvento().equalsIgnoreCase(codigo)) {
                return e;
            }
        }
        return null;
    }

    public void modificarEvento(String codigo, String nombreEvento, String nombreCliente,
            String contactoCliente, TipoEvento tipoEvento, LocalDateTime fechaHora,
            int duracionHoras, String lugar, int cantidadInvitados) {
        modificarEvento(codigo, nombreEvento, nombreCliente, contactoCliente, tipoEvento, fechaHora,
                duracionHoras, lugar, cantidadInvitados, obtenerEvento(codigo).getListaProductosDelEvento());
    }

    public void modificarEvento(String codigo, String nombreEvento, String nombreCliente,
            String contactoCliente, TipoEvento tipoEvento, LocalDateTime fechaHora,
            int duracionHoras, String lugar, int cantidadInvitados, ArrayList<ProductoEvento> servicios) {
        Evento eventoActual = obtenerEvento(codigo);
        if (fechaHora == null) {
            throw new IllegalArgumentException("La fecha y hora son obligatorias.");
        }

        if (!fechaHora.toLocalDate().equals(eventoActual.getFechaHora().toLocalDate())) {
            validarFechaNueva(fechaHora);
        }

        Evento eventoValidado = new Evento(eventoActual.getCodigoEvento(), nombreEvento, nombreCliente,
                contactoCliente, tipoEvento, fechaHora, duracionHoras, lugar, cantidadInvitados);
        eventoValidado.reemplazarProductosEvento(servicios);

        eventoActual.setNombreEvento(eventoValidado.getNombreEvento());
        eventoActual.setNombreCliente(eventoValidado.getNombreCliente());
        eventoActual.setContactoCliente(eventoValidado.getContactoCliente());
        eventoActual.setTipoEvento(eventoValidado.getTipoEvento());
        eventoActual.setFechaHora(eventoValidado.getFechaHora());
        eventoActual.setDuracionHoras(eventoValidado.getDuracionHoras());
        eventoActual.setLugar(eventoValidado.getLugar());
        eventoActual.setCantidadInvitados(eventoValidado.getCantidadInvitados());
        eventoActual.reemplazarProductosEvento(eventoValidado.getListaProductosDelEvento());
        guardarDatos();
    }

    public void eliminarEvento(String codigo) {
        eventos.remove(obtenerEvento(codigo));
        guardarDatos();
    }

    public ArrayList<Evento> listarEventos() {
        return new ArrayList<>(eventos);
    }

    public ArrayList<Evento> listarPorMesYAnio(YearMonth mes) {
        ArrayList<Evento> resultados = new ArrayList<>();
        for (Evento e : eventos) {
            if (YearMonth.from(e.getFechaHora()).equals(mes)) {
                resultados.add(e);
            }
        }
        return resultados;
    }

    public double calcularTotalMes(YearMonth mes) {
        double totalMes = 0;
        for (Evento e : eventos) {
            if (YearMonth.from(e.getFechaHora()).equals(mes) && e.getEstadoEvento() != EstadoEvento.CANCELADO) {
                totalMes += e.calcularTotal();
            }
        }
        return totalMes;
    }

    public ArrayList<Evento> listarParaReporte(LocalDate inicio, LocalDate fin) {
        if (inicio == null || fin == null || fin.isBefore(inicio)) {
            throw new IllegalArgumentException("El rango de fechas no es valido");
        }
        ArrayList<Evento> resultados = new ArrayList<>();
        for (Evento e : eventos) {
            LocalDate fecha = e.getFechaHora().toLocalDate();
            if (!fecha.isBefore(inicio) && !fecha.isAfter(fin)
                    && e.getEstadoEvento() != EstadoEvento.CANCELADO) {
                resultados.add(e);
            }
        }
        return resultados;
    }

    public ArrayList<Evento> busquedaPorNombre(String busqueda) {
        busqueda = busqueda.trim().toLowerCase();
        ArrayList<Evento> resultados = new ArrayList<>();
        for (Evento e : eventos) {
            if (e.getNombreEvento().toLowerCase().contains(busqueda)) {
                resultados.add(e);
            }
        }
        return resultados;
    }

    public ArrayList<Evento> busquedaPorCliente(String busqueda) {
        busqueda = busqueda.trim().toLowerCase();
        ArrayList<Evento> resultados = new ArrayList<>();
        for (Evento e : eventos) {
            if (e.getNombreCliente().toLowerCase().contains(busqueda)) {
                resultados.add(e);
            }
        }
        return resultados;
    }

    public ArrayList<Evento> busquedaPorFecha(LocalDate fecha) {
        ArrayList<Evento> resultados = new ArrayList<>();
        for (Evento e : eventos) {
            if (e.getFechaHora().toLocalDate().equals(fecha)) {
                resultados.add(e);
            }
        }
        return resultados;
    }

    private Evento obtenerEvento(String codigo) {
        Evento e = buscarEvento(codigo);
        if (e == null) {
            throw new IllegalArgumentException("El evento con ese codigo no existe");
        }
        return e;
    }

    private void validarFechaNueva(LocalDateTime fechaHora) {
        if (fechaHora == null || fechaHora.toLocalDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha no puede ser anterior a hoy");
        }
    }

    public void confirmarEvento(String codigo) {
        obtenerEvento(codigo).confirmarEvento();
        guardarDatos();
    }

    public void cancelarEvento(String codigo) {
        obtenerEvento(codigo).cancelarEvento();
        guardarDatos();
    }

    public void marcarRealizado(String codigo) {
        obtenerEvento(codigo).marcarRealizado();
        guardarDatos();
    }

    public void guardarDatos() {
        File archivo = new File(ARCHIVO);
        if (archivo.getParentFile() != null) {
            archivo.getParentFile().mkdirs();
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(archivo))) {
            oos.writeObject(eventos);
            oos.writeInt(siguienteCodigo);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudieron guardar los eventos.", e);
        }
    }

    @SuppressWarnings("unchecked")
    private void cargarDatos() {
        if (!new File(ARCHIVO).exists()) {
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ARCHIVO))) {
            eventos = (ArrayList<Evento>) ois.readObject();
            siguienteCodigo = ois.readInt();
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("No se pudieron cargar los eventos guardados. No se modificarán los datos.", e);
        }
    }
}
