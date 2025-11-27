package com.example.ads.dto;

import lombok.Data;


@Data
public class LicenciaResponse {
    private String cedula;
    private String numeroLicencia;     
    private String claseLicencia;      
    private String fechaEmision;       
    private String fechaCaducidad;     
    private String restricciones;      
    private String nombre;             
    private int puntos;                
    private boolean obtenidoDeCache;
}