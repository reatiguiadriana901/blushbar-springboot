package com.blushbar.blushbar.service;

import com.blushbar.blushbar.dto.ProductoRequest;
import com.blushbar.blushbar.dto.ProductoResponse;
import com.blushbar.blushbar.entity.Categoria;
import com.blushbar.blushbar.entity.Producto;
import com.blushbar.blushbar.exception.ProductoNoEncontradoException;
import com.blushbar.blushbar.repository.CategoriaRepository;
import com.blushbar.blushbar.repository.ProductoRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@Validated
@Transactional(readOnly = true)
public class ProductService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductService(ProductoRepository productoRepository,
                          CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional
    public ProductoResponse crear(@NotNull @Valid ProductoRequest request) {
        Categoria categoria = categoriaRepository.findById(request.categoriaId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe la categoria con el ID " + request.categoriaId()));

        BigDecimal precio = request.precio().setScale(2, RoundingMode.UNNECESSARY);

        Producto producto = new Producto(
                request.nombre().strip(),
                request.marca().strip(),
                precio,
                request.stock(),
                categoria
        );

        Producto guardado = productoRepository.save(producto);
        return toResponse(guardado);
    }

    public List<ProductoResponse> listar() {
        return productoRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ProductoResponse buscarPorId(@NotNull @Positive Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ProductoNoEncontradoException(id));
        return toResponse(producto);
    }

    public List<ProductoResponse> listarPorCategoria(@NotNull @Positive Long categoriaId) {
        return productoRepository.findByCategoria_Id(categoriaId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<ProductoResponse> buscarPorNombre(@NotBlank String texto) {
        return productoRepository.findByNombreContainingIgnoreCaseOrderByPrecioAsc(texto.strip())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ProductoResponse toResponse(Producto producto) {
        return new ProductoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getMarca(),
                producto.getPrecio(),
                producto.getStock(),
                producto.getCategoria().getId(),
                producto.getCategoria().getNombre()
        );
    }
}
