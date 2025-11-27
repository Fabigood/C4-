package com.example.ads.controller;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.ads.dto.ContribuyenteResponse;
import com.example.ads.service.SriService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin("*")
public class ConsultaController {

    private final SriService sriService;
    private final CacheManager cacheManager;

    @GetMapping("/contribuyente/{ruc}")
    public ContribuyenteResponse consultarContribuyente(@PathVariable String ruc) {

        // Existencia con SRI
        boolean existe = sriService.existePorNumeroRuc(ruc);
        if (!existe) {
            ContribuyenteResponse nf = new ContribuyenteResponse();
            nf.setRuc(ruc);
            nf.setRazonSocial("");
            nf.setEstadoContribuyente("NO_EXISTE");
            nf.setTipoContribuyente("");
            nf.setObtenidoDeCache(false);
            return nf;
        }

        // Revisar cache 
        Cache cache = cacheManager.getCache("contribuyente");
        if (cache != null) {
            ContribuyenteResponse cached = cache.get(ruc, ContribuyenteResponse.class);
            if (cached != null) {
                cached.setObtenidoDeCache(true);
                return cached;
            }
        }

        ContribuyenteResponse dto = sriService.obtenerPorNumerosRuc(ruc);
        dto.setObtenidoDeCache(false);
        return dto;
    }
}