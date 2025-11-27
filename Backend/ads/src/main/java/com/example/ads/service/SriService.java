package com.example.ads.service;

import java.util.List;
import java.util.Map;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.ads.dto.ContribuyenteResponse;
import com.example.ads.dto.VehiculoResponse;

@Service
public class SriService {

    private final RestTemplate rest = new RestTemplate();

    private static final String EXISTE_RUC_URL =
        "https://srienlinea.sri.gob.ec/sri-catastro-sujeto-servicio-internet/rest/ConsolidadoContribuyente/existePorNumeroRuc?numeroRuc=";

    private static final String OBTENER_RUC_URL =
        "https://srienlinea.sri.gob.ec/sri-catastro-sujeto-servicio-internet/rest/ConsolidadoContribuyente/obtenerPorNumerosRuc?&ruc=";

    private static final String VEHICULO_URL_BASE =
        "https://srienlinea.sri.gob.ec/sri-matriculacion-vehicular-recaudacion-servicio-internet/rest/BaseVehiculo/obtenerPorNumeroPlacaOPorNumeroCampvOPorNumeroCpn?numeroPlacaCampvCpn=";


    public boolean existePorNumeroRuc(String ruc) {
        try {
            Boolean b = rest.getForObject(EXISTE_RUC_URL + ruc, Boolean.class);
            return Boolean.TRUE.equals(b);
        } catch (Exception ex) {
            System.err.println("Error consultando existePorNumeroRuc: " + ex.getMessage());
            return false;
        }
    }

//RUC

    @Cacheable(value = "contribuyente", key = "#root.args[0]")
public ContribuyenteResponse obtenerPorNumerosRuc(String ruc) {
    try {
        Object resp = rest.getForObject(OBTENER_RUC_URL + ruc, Object.class);

        if (resp instanceof List) {
            List<?> list = (List<?>) resp;

            if (!list.isEmpty() && list.get(0) instanceof Map) {
                Map m = (Map) list.get(0);

                ContribuyenteResponse dto = new ContribuyenteResponse();
                dto.setRuc((String) m.getOrDefault("numeroRuc", ruc));
                dto.setRazonSocial((String) m.getOrDefault("razonSocial", ""));
                dto.setEstadoContribuyente((String) m.getOrDefault("estadoContribuyenteRuc", ""));
                dto.setTipoContribuyente((String) m.getOrDefault("tipoContribuyente", ""));
                dto.setObtenidoDeCache(false);
                return dto;
            }
        }

        ContribuyenteResponse fallback = new ContribuyenteResponse();
        fallback.setRuc(ruc);
        fallback.setRazonSocial("N/A");
        fallback.setEstadoContribuyente("N/A");
        fallback.setTipoContribuyente("N/A");
        fallback.setObtenidoDeCache(false);
        return fallback;

    } catch (Exception ex) {
        System.err.println("Error obtenerPorNumerosRuc: " + ex.getMessage());
        ContribuyenteResponse err = new ContribuyenteResponse();
        err.setRuc(ruc);
        err.setObtenidoDeCache(false);
        return err;
    }
}


//Vehiculo

    @Cacheable(value = "vehiculo", key = "#placaRaw")
    public VehiculoResponse obtenerVehiculoPorPlaca(String placaRaw) {
        try {
            String placa = placaRaw.replaceAll("[^A-Za-z0-9]", "").toUpperCase();

            Map resp = rest.getForObject(VEHICULO_URL_BASE + placa, Map.class);

            if (resp == null) return null;

            VehiculoResponse v = new VehiculoResponse();
            v.setNumeroPlaca((String) resp.get("numeroPlaca"));
            v.setDescripcionMarca((String) resp.get("descripcionMarca"));
            v.setDescripcionModelo((String) resp.get("descripcionModelo"));

            Object anio = resp.get("anioAuto");
            if (anio instanceof Number)
                v.setAnioAuto(((Number) anio).intValue());
            else if (anio != null)
                try { v.setAnioAuto(Integer.parseInt(anio.toString())); } catch (Exception ignore) {}

            Object ultimoAnio = resp.get("ultimoAnioPagado");
            if (ultimoAnio instanceof Number)
                v.setUltimoAnioPagado(((Number) ultimoAnio).intValue());
            else if (ultimoAnio != null)
                try { v.setUltimoAnioPagado(Integer.parseInt(ultimoAnio.toString())); } catch (Exception ignore) {}

            v.setObtenidoDeCache(false);
            return v;

        } catch (Exception ex) {
            System.err.println("Error obtenerVehiculoPorPlaca: " + ex.getMessage());
            return null;
        }
    }
}