package com.techstore.api.service.audit;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuditEvent {
    private String accion;
    private Long productoId;
    private String nombre;
    private String usuario;
    private String fecha;
}
