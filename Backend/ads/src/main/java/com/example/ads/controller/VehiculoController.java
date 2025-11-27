package com.example.ads.controller;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.ads.dto.VehiculoResponse;
import com.example.ads.service.VehiculoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/vehiculo")
@RequiredArgsConstructor
@CrossOrigin("*")
public class VehiculoController {

    private final VehiculoService vehiculoService;
    private final CacheManager cacheManager;

    @GetMapping("/{placa}")
    public VehiculoResponse consultarVehiculo(@PathVariable String placa) {

        Cache cache = cacheManager.getCache("vehiculo");
        if (cache != null) {
            VehiculoResponse cached = cache.get(placa, VehiculoResponse.class);
            if (cached != null) {
                cached.setObtenidoDeCache(true);
                return cached;
            }
        }

        VehiculoResponse resp = vehiculoService.consultarVehiculo(placa);
        if (resp == null) {
            VehiculoResponse nf = new VehiculoResponse();
            nf.setNumeroPlaca(null);
            nf.setDescripcionMarca(null);
            nf.setDescripcionModelo(null);
            nf.setAnioAuto(null);
            nf.setUltimoAnioPagado(null);
            nf.setObtenidoDeCache(false);
            return nf;
        }
        resp.setObtenidoDeCache(false);
        return resp;
    }
}