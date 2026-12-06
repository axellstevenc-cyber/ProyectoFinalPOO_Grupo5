package com.mycompany.proyectofinal.eventos;

import com.mycompany.proyectofinal.cobros.DatosCobro;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 *
 * @author axelher67
 */
public class GenerarCotizacion {

    private static final String NOMBRE_EMPRESA = "EVENTOS +";
    private static final int DIAS_VIGENCIA = 15;
    private static final int PORCENTAJE_ANTICIPO = 50;
    private static final int ANCHO = 82;

    public static void generarCotizacion(Evento e, File archivo) throws IOException {
        if (e == null) {
            throw new IllegalArgumentException("El evento es obligatorio.");
        }
        if (archivo == null) {
            throw new IllegalArgumentException("El archivo de destino es obligatorio.");
        }
        if (!e.tieneServicios()) {
            throw new IllegalStateException("No se puede cotizar un evento sin servicios.");
        }

        DateTimeFormatter fmtFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter fmtFechaHora = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        String numero = e.getCodigoEvento().replace("EVE-", "");
        String codigoCotizacion = "COT-" + LocalDate.now().getYear() + "-" + numero;
        DatosCobro datos = e.generarDatosCobro();
        ArrayList<ProductoEvento> listaProductos = e.getListaProductosDelEvento();

        try (PrintWriter pw = new PrintWriter(archivo, StandardCharsets.UTF_8)) {
            pw.println("=".repeat(ANCHO));
            pw.println(centrar(NOMBRE_EMPRESA, ANCHO));
            pw.println(centrar("Cotización No. " + codigoCotizacion, ANCHO));
            pw.println(centrar("Fecha de emisión: " + LocalDate.now().format(fmtFecha), ANCHO));
            pw.println("=".repeat(ANCHO));

            pw.printf("Cliente : %-32s Contacto : %s%n",
                    recortar(e.getNombreCliente(), 32), e.getContactoCliente());
            pw.printf("Evento  : %-32s Tipo     : %s%n",
                    recortar(e.getNombreEvento(), 32), e.getTipoEvento());
            pw.printf("Fecha   : %-32s Duración : %d horas%n",
                    e.getFechaHora().format(fmtFechaHora), e.getDuracionHoras());
            pw.printf("Lugar   : %-32s Invitados: %d%n",
                    recortar(e.getLugar(), 32), e.getCantidadInvitados());

            pw.println("=".repeat(ANCHO));
            pw.printf("%-24s %-16s %-9s %10s %6s %12s%n",
                    "DESCRIPCION", "PROVEEDOR", "UNIDAD", "C/U", "CANT", "SUBTOTAL");
            pw.println("-".repeat(ANCHO));

            for (ProductoEvento lp : listaProductos) {
                pw.printf("%-24s %-16s %-9s %10.2f %6d %12.2f%n",
                        recortar(lp.getDescripcion(), 24),
                        recortar(lp.getNombreProveedor(), 16),
                        recortar(lp.unidadCobro(), 9),
                        lp.getCostoUnitario(),
                        lp.cantidad(datos),
                        lp.calcularSubtotal(datos));
            }

            pw.println("=".repeat(ANCHO));
            pw.printf("%-58s %-10s L %10.2f%n", "", "SUBTOTAL", e.calcularSubtotalEvento());
            pw.printf("%-58s %-10s L %10.2f%n", "", "ISV 15%", e.calcularISV());
            pw.printf("%-58s %-10s L %10.2f%n", "", "TOTAL", e.calcularTotal());
            pw.println("=".repeat(ANCHO));

            pw.printf("Cotización válida por %d días. Se requiere %d%% de anticipo para confirmar.%n",
                    DIAS_VIGENCIA, PORCENTAJE_ANTICIPO);
            if (pw.checkError()) {
                throw new IOException("No se pudo escribir completamente el archivo de cotización.");
            }
        }
    }

    private static String centrar(String texto, int ancho) {
        int espacios = (ancho - texto.length()) / 2;
        if (espacios <= 0) {
            return texto;
        }
        return " ".repeat(espacios) + texto;
    }

    private static String recortar(String texto, int max) {
        if (texto == null) {
            return "";
        }
        if (texto.length() <= max) {
            return texto;
        }
        return texto.substring(0, max - 3) + "...";
    }
}