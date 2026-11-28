/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package com.mycompany.proyectofinal;

import com.mycompany.proyectofinal.catalogo.CategoriaProducto;
import com.mycompany.proyectofinal.catalogo.Producto;
import com.mycompany.proyectofinal.catalogo.Proveedor;
import com.mycompany.proyectofinal.cobros.PorEvento;
import com.mycompany.proyectofinal.cobros.PorHora;
import com.mycompany.proyectofinal.cobros.PorInvitado;
import com.mycompany.proyectofinal.eventos.EstadoEvento;
import com.mycompany.proyectofinal.eventos.Evento;
import com.mycompany.proyectofinal.eventos.ProductoEvento;
import com.mycompany.proyectofinal.eventos.TipoEvento;
import com.mycompany.proyectofinal.gestores.GestorEventos;
import com.mycompany.proyectofinal.gestores.GestorProductos;
import com.mycompany.proyectofinal.gestores.GestorProveedores;
import java.time.LocalDateTime;
/**
 *
 * @author axelher67
 */
public class NewMain {

    /**
     * @param args the command line arguments
     */
 
    public static void main(String[] args) {
        GestorProveedores gestorProveedores = GestorProveedores.getInstancia();
        GestorProductos gestorProductos = GestorProductos.getInstancia();
        GestorEventos gestorEventos = GestorEventos.getInstancia();

        // 1. CREAR 4 PROVEEDORES (genera PRV-001 a PRV-004 y guarda automáticamente)
        gestorProveedores.agregarProveedor("Banquetes Lux", "22345678");
        gestorProveedores.agregarProveedor("Mobiliario HN", "99881122");
        gestorProveedores.agregarProveedor("AudioPro", "contacto@audiopro.hn");
        gestorProveedores.agregarProveedor("Foto Estudio", "88774433");

        Proveedor p1 = gestorProveedores.buscarProveedor("PRV-001");
        Proveedor p2 = gestorProveedores.buscarProveedor("PRV-002");
        Proveedor p3 = gestorProveedores.buscarProveedor("PRV-003");
        Proveedor p4 = gestorProveedores.buscarProveedor("PRV-004");

        // 2. CREAR PRODUCTOS/SERVICIOS EN EL CATÁLOGO (genera PRO-001 a PRO-007 y guarda automáticamente)
        Producto prodMenu = gestorProductos.agregarProducto("Menú de tres tiempos", CategoriaProducto.ALIMENTACION, 600.00, p1, new PorInvitado());
        Producto prodCoctel = gestorProductos.agregarProducto("Estación de bocadillos", CategoriaProducto.ALIMENTACION, 180.00, p1, new PorInvitado());
        Producto prodSillas = gestorProductos.agregarProducto("Alquiler de sillas Tiffany", CategoriaProducto.MOBILIARIO, 150.00, p2, new PorInvitado());
        Producto prodToldo = gestorProductos.agregarProducto("Toldo gigante 10x10m", CategoriaProducto.MOBILIARIO, 5000.00, p2, new PorEvento());
        Producto prodSonido = gestorProductos.agregarProducto("Sonido e iluminación", CategoriaProducto.SONIDO_Y_LUCES, 8500.00, p3, new PorEvento());
        Producto prodDj = gestorProductos.agregarProducto("DJ en vivo", CategoriaProducto.SONIDO_Y_LUCES, 1500.00, p3, new PorHora());
        Producto prodFoto = gestorProductos.agregarProducto("Fotografía y video", CategoriaProducto.FOTOGRAFIA, 1200.00, p4, new PorHora());

        // 3. CREAR 3 EVENTOS Y ASIGNARLES SERVICIOS
        // Evento 1 (Noviembre 2026) -> Total con ISV: L 121,555.00
        Evento e1 = gestorEventos.agregarEvento(
                "Boda Rodríguez-Milla",
                "María Rodríguez",
                "99887766",
                TipoEvento.BODA,
                LocalDateTime.of(2026, 11, 29, 18, 0),
                6,
                "Salón Las Palmas",
                120,
                EstadoEvento.CONFIRMADO
        );
        e1.agregarProductoEvento(new ProductoEvento(prodMenu, null));   // 120 invitados * 600 = 72,000
        e1.agregarProductoEvento(new ProductoEvento(prodSillas, null)); // 120 invitados * 150 = 18,000
        e1.agregarProductoEvento(new ProductoEvento(prodSonido, null)); // 1 evento * 8,500      =  8,500
        e1.agregarProductoEvento(new ProductoEvento(prodFoto, null));   // 6 horas * 1,200     =  7,200

        // Evento 2 (Noviembre 2026) -> Total con ISV: L 26,335.00
        Evento e2 = gestorEventos.agregarEvento(
                "Conferencia Tech UNAH",
                "Carlos Méndez",
                "carlos.mendez@correo.com",
                TipoEvento.CORPORATIVO,
                LocalDateTime.of(2026, 11, 30, 9, 0),
                4,
                "Centro de Convenciones",
                80,
                EstadoEvento.COTIZADO
        );
        e2.agregarProductoEvento(new ProductoEvento(prodCoctel, null)); // 80 invitados * 180 = 14,400
        e2.agregarProductoEvento(new ProductoEvento(prodSonido, null)); // 1 evento * 8,500   =  8,500

        // Evento 3 (Diciembre 2026) -> Total con ISV: L 117,875.00
        Evento e3 = gestorEventos.agregarEvento(
                "Graduación Ingeniería 2026",
                "Ana Sofía López",
                "88776655",
                TipoEvento.GRADUACION,
                LocalDateTime.of(2026, 12, 15, 19, 0),
                5,
                "Hotel Honduras Maya",
                150,
                EstadoEvento.CONFIRMADO
        );
        e3.agregarProductoEvento(new ProductoEvento(prodMenu, null));   // 150 invitados * 600 = 90,000
        e3.agregarProductoEvento(new ProductoEvento(prodToldo, null));  // 1 evento * 5,000    =  5,000
        e3.agregarProductoEvento(new ProductoEvento(prodDj, null));     // 5 horas * 1,500     =  7,500

        // 4. GUARDAR EVENTOS CON SUS SERVICIOS ASIGNADOS
        gestorEventos.guardarDatos();

        System.out.println("Precarga completada:");
        System.out.println("- Proveedores: " + gestorProveedores.listarProveedores().size());
        System.out.println("- Productos: " + gestorProductos.listarProductos().size());
        System.out.println("- Eventos: " + gestorEventos.listarEventos().size());
    }
    
}
