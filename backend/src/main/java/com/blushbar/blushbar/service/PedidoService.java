package com.blushbar.blushbar.service;

import com.blushbar.blushbar.dto.DetallePedidoRequest;
import com.blushbar.blushbar.dto.DetallePedidoResponse;
import com.blushbar.blushbar.dto.PedidoRequest;
import com.blushbar.blushbar.dto.PedidoResponse;
import com.blushbar.blushbar.entity.DetallePedido;
import com.blushbar.blushbar.entity.Pedido;
import com.blushbar.blushbar.entity.Producto;
import com.blushbar.blushbar.entity.Usuario;
import com.blushbar.blushbar.repository.PedidoRepository;
import com.blushbar.blushbar.repository.ProductoRepository;
import com.blushbar.blushbar.repository.UsuarioRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Validated
@Transactional(readOnly = true)
public class PedidoService {

    private static final BigDecimal TASA_DESCUENTO_VIP = new BigDecimal("0.10");

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                         ProductoRepository productoRepository,
                         UsuarioRepository usuarioRepository) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN')")
    public PedidoResponse crear(@NotNull @Valid PedidoRequest request) {
        Usuario usuario = usuarioActual();
        Pedido pedido = new Pedido(usuario);

        Set<Long> productosIncluidos = new HashSet<>();

        for (DetallePedidoRequest detalle : request.detalles()) {
            if (!productosIncluidos.add(detalle.productoId())) {
                throw new IllegalArgumentException(
                        "El producto está repetido: " + detalle.productoId());
            }

            Producto producto = productoRepository.findById(detalle.productoId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No existe el producto con ID " + detalle.productoId()));

            pedido.agregarDetalle(producto, detalle.cantidad());
        }

        BigDecimal tasa = usuario.isVip() ? TASA_DESCUENTO_VIP : BigDecimal.ZERO;
        pedido.calcularTotales(tasa);

        Pedido guardado = pedidoRepository.save(pedido);
        return toResponse(guardado);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<PedidoResponse> listar() {
        return pedidoRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN')")
    public Optional<PedidoResponse> buscarPorId(@NotNull @Positive Long id) {
        Usuario usuario = usuarioActual();

        if (esAdmin()) {
            return pedidoRepository.findById(id).map(this::toResponse);
        }

        return pedidoRepository.findByIdAndUsuario_Id(id, usuario.getId())
                .map(this::toResponse);
    }

    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN')")
    public List<PedidoResponse> listarMios() {
        Usuario usuario = usuarioActual();
        return pedidoRepository.findByUsuario_Id(usuario.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private PedidoResponse toResponse(Pedido pedido) {
        List<DetallePedidoResponse> detalles = pedido.getDetalles()
                .stream()
                .map(this::toDetalleResponse)
                .toList();

        return new PedidoResponse(
                pedido.getId(),
                pedido.getCliente(),
                pedido.getSubtotal(),
                pedido.getDescuento(),
                pedido.getTotal(),
                detalles
        );
    }

    private DetallePedidoResponse toDetalleResponse(DetallePedido detalle) {
        return new DetallePedidoResponse(
                detalle.getId(),
                detalle.getProducto().getId(),
                detalle.getProducto().getNombre(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario(),
                detalle.calcularImporte()
        );
    }

    // Saca el usuario que hizo login a partir del token (el "sub" es su id)
    private Usuario usuarioActual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new BadCredentialsException("Autenticación requerida");
        }

        Long usuarioId;
        try {
            usuarioId = Long.valueOf(authentication.getName());
        } catch (NumberFormatException exception) {
            throw new BadCredentialsException("Identidad inválida");
        }

        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new BadCredentialsException("Usuario no disponible"));
    }

    private boolean esAdmin() {
        return SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}
