package com.example.ads.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class VehiculoResponse {

    @JsonProperty("numeroPlaca")
    private String numeroPlaca;

    @JsonProperty("descripcionMarca")
    private String descripcionMarca;

    @JsonProperty("descripcionModelo")
    private String descripcionModelo;

    @JsonProperty("anioAuto")
    private Integer anioAuto;

    @JsonProperty("ultimoAnioPagado")
    private Integer ultimoAnioPagado;

    private boolean obtenidoDeCache;
}