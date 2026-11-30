package vet_pokemon.vet_backend.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;

import vet_pokemon.vet_backend.model.*;
import vet_pokemon.vet_backend.repository.EstadoRepository;

@Service
public class CompraService {

    private final EntityManager em;
    private final EstadoRepository estadoRepository;

    public CompraService(
        EntityManager em,
        EstadoRepository estadoRepository
    ) {
        this.em = em;
        this.estadoRepository = estadoRepository;
    }

    public record Item(
        Integer idProducto,
        Integer cantidad
    ) {}

    public record Solicitud(
        Integer idUsuario,
        String pago,
        String entrega,
        String sucursal,
        Integer totalEsperado,
        List<Item> productos
    ) {}

    public record Resultado(
        Integer id,
        Integer total,
        String estado
    ) {}

    @Transactional
    public Resultado comprar(Solicitud solicitud) {

        if (solicitud.idUsuario() == null ||
            solicitud.productos() == null ||
            solicitud.productos().isEmpty()) {

            throw error("Datos de compra incompletos.");
        }

        Usuario usuario = em.find(
            Usuario.class,
            solicitud.idUsuario()
        );

        if (usuario == null) {
            throw error("El usuario no existe.");
        }

        String pago = switch (
            String.valueOf(solicitud.pago())
        ) {
            case "debito" -> "Débito";
            case "credito" -> "Crédito";
            case "transferencia" -> "Transferencia";
            default -> throw error("Método de pago inválido.");
        };

        boolean domicilio = "envio".equals(
            solicitud.entrega()
        );

        if (!domicilio &&
            !"retiro".equals(solicitud.entrega())) {

            throw error("Método de entrega inválido.");
        }

        String sucursal = domicilio
            ? "Despacho a domicilio"
            : solicitud.sucursal();

        if (!domicilio &&
            !List.of(
                "Sucursal Santiago",
                "Sucursal Maipú",
                "Sucursal Talagante"
            ).contains(sucursal == null ? "" : sucursal)) {

            throw error("Sucursal inválida.");
        }

        Estado estado = estadoRepository
            .findByDescripcion("Pendiente")
            .stream()
            .findFirst()
            .orElseThrow(() -> error(
                "No existe el estado Pendiente."
            ));

        Map<Integer, Integer> cantidades =
            new TreeMap<>();

        for (Item item : solicitud.productos()) {

            if (item == null ||
                item.idProducto() == null ||
                item.cantidad() == null ||
                item.cantidad() <= 0 ||
                item.cantidad() > 1000) {

                throw error("Cantidad de producto inválida.");
            }

            cantidades.merge(
                item.idProducto(),
                item.cantidad(),
                Integer::sum
            );

            if (cantidades.get(item.idProducto()) > 1000) {
                throw error("Cantidad máxima superada.");
            }
        }

        Venta venta = new Venta();

        venta.setFecha(LocalDateTime.now());
        venta.setUsuario(usuario);
        venta.setEstado(estado);

        long total = domicilio ? 3990 : 0;

        for (var entrada : cantidades.entrySet()) {

            Producto producto = em.find(
                Producto.class,
                entrada.getKey(),
                LockModeType.PESSIMISTIC_WRITE
            );

            int cantidad = entrada.getValue();

            if (producto == null) {
                throw error("Producto no encontrado.");
            }

            if (producto.getStock() < cantidad) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Stock insuficiente: " +
                    producto.getNombre()
                );
            }

            long subtotal =
                (long) producto.getPrecio() * cantidad;

            total += subtotal;

            if (total > Integer.MAX_VALUE) {
                throw error("Total inválido.");
            }

            DetalleVenta detalle = new DetalleVenta();

            detalle.setDescripcion(
                "ID " + producto.getId() + " - " +
                producto.getNombre() + " x " + cantidad +
                " ($" + producto.getPrecio() + " c/u)"
            );

            detalle.setFechaVenta(LocalDate.now());
            detalle.setTotalVenta((int) subtotal);
            detalle.setSucursal(sucursal);
            detalle.setVenta(venta);

            venta.getDetalles().add(detalle);

            producto.setStock(
                producto.getStock() - cantidad
            );
        }

        if (solicitud.totalEsperado() == null ||
            total != solicitud.totalEsperado().longValue()) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Los precios han cambiado. Actualiza el carrito."
            );
        }

        LocalDate hoy = LocalDate.now();

        MetodoPago metodoPago = new MetodoPago(
            null,
            "Pago simulado, pendiente de confirmación",
            pago,
            (int) total
        );

        MetodoEnvio metodoEnvio = new MetodoEnvio(
            null,
            hoy,
            domicilio ? hoy.plusDays(3) : hoy,
            domicilio ? "Envío a domicilio" : "Retiro en tienda",
            sucursal
        );

        em.persist(metodoPago);
        em.persist(metodoEnvio);

        venta.setMetodoPago(metodoPago);
        venta.setMetodoEnvio(metodoEnvio);
        venta.setTotal((int) total);

        em.persist(venta);
        em.flush();

        return new Resultado(
            venta.getId(),
            venta.getTotal(),
            "Pendiente"
        );
    }

    private ResponseStatusException error(String mensaje) {

        return new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            mensaje
        );
    }
}