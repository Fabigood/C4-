package com.example.ads.controller;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.ads.dto.LicenciaResponse;
import com.example.ads.service.LicenciaService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/licencia")
@RequiredArgsConstructor
@CrossOrigin("*")
public class LicenciaController {

    private final LicenciaService licenciaService;
    private final CacheManager cacheManager;

    @GetMapping("/{cedula}")
    public LicenciaResponse consultar(@PathVariable String cedula, @RequestParam(required=false) String placa) {

        Cache cache = cacheManager.getCache("licencia");
        if (cache != null) {
            LicenciaResponse cached = cache.get(cedula, LicenciaResponse.class);
            if (cached != null) {
                cached.setObtenidoDeCache(true);
                return cached;
            }
        }

        LicenciaResponse resp = licenciaService.consultarPuntos(cedula, placa);
        resp.setObtenidoDeCache(false);
        return resp;
    }
}