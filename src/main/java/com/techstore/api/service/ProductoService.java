package com.techstore.api.service;

import com.techstore.api.dto.ProductoDTO;
import com.techstore.api.model.Producto;
import com.techstore.api.repository.ProductoRepository;
import com.techstore.api.service.audit.AuditEvent;
import com.techstore.api.service.audit.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final AuditService auditService;

    public ProductoDTO saveProducto(ProductoDTO productoDTO) {
        Producto producto = new Producto();
        producto.setNombre(productoDTO.getNombre());
        producto.setDescripcion(productoDTO.getDescripcion());
        producto.setPrecio(productoDTO.getPrecio());
        producto.setStock(productoDTO.getStock());
        producto.setCategoria(productoDTO.getCategoria());
        producto.setActivo(productoDTO.getActivo() != null ? productoDTO.getActivo() : true);

        Producto productoGuardado = productoRepository.save(producto);
        enviarAuditoria("CREAR", productoGuardado);

        return convertirADTO(productoGuardado);
    }

    public List<ProductoDTO> getAllProductos() {
        return productoRepository.findAll()
                .stream()
                .map(this::convertirADTO)
                .toList();
    }

    public ProductoDTO getProductoById(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        return convertirADTO(producto);
    }

    public void eliminar(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        producto.setActivo(false);
        Producto productoEliminado = productoRepository.save(producto);
        enviarAuditoria("ELIMINAR", productoEliminado);
    }

    public ProductoDTO updateProducto(Long id, ProductoDTO productoDTO) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        producto.setNombre(productoDTO.getNombre());
        producto.setDescripcion(productoDTO.getDescripcion());
        producto.setPrecio(productoDTO.getPrecio());
        producto.setStock(productoDTO.getStock());
        producto.setCategoria(productoDTO.getCategoria());

        if (productoDTO.getActivo() != null) {
            producto.setActivo(productoDTO.getActivo());
        }

        Producto productoActualizado = productoRepository.save(producto);
        enviarAuditoria("MODIFICAR", productoActualizado);

        return convertirADTO(productoActualizado);
    }

    private void enviarAuditoria(String accion, Producto producto) {
        AuditEvent evento = new AuditEvent(
                accion,
                producto.getId(),
                producto.getNombre(),
                obtenerUsuarioAutenticado(),
                Instant.now().toString()
        );
        auditService.enviarEvento(evento);
    }

    private String obtenerUsuarioAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            return "usuario-no-identificado";
        }
        return authentication.getName();
    }

    private ProductoDTO convertirADTO(Producto producto) {
        ProductoDTO dto = new ProductoDTO();
        dto.setId(producto.getId());
        dto.setNombre(producto.getNombre());
        dto.setDescripcion(producto.getDescripcion());
        dto.setPrecio(producto.getPrecio());
        dto.setStock(producto.getStock());
        dto.setCategoria(producto.getCategoria());
        dto.setActivo(producto.getActivo());
        return dto;
    }
}
