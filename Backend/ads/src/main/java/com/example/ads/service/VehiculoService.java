package com.example.ads.service;

import org.springframework.stereotype.Service;

import com.example.ads.dto.VehiculoResponse;


@Service
public class VehiculoService {

    private final SriService sriService;

    public VehiculoService(SriService sriService) {
        this.sriService = sriService;
    }

    public VehiculoResponse consultarVehiculo(String placa) {
        return sriService.obtenerVehiculoPorPlaca(placa);
    }
}