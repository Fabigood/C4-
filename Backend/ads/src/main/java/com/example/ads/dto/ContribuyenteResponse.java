package com.example.ads.dto;

import lombok.Data;

@Data
public class ContribuyenteResponse {

    private String ruc; 
    private String razonSocial;
    private String estadoContribuyente;
    private String tipoContribuyente;
    private boolean obtenidoDeCache;
}