package com.example.ads.service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.example.ads.dto.LicenciaResponse;


@Service
public class LicenciaService {

    private static final Pattern PATRON_LICENCIA_VALIDEZ =
            Pattern.compile("LICENCIA\\s+TIPO\\s*:\\s*([A-Za-z0-9]+)\\s*(?:/|\\-|,)\\s*VALIDEZ\\s*[:\\-]?\\s*([0-9]{2}[-/][0-9]{2}[-/][0-9]{4})\\s*[-–—]\\s*([0-9]{2}[-/][0-9]{2}[-/][0-9]{4})",
                    Pattern.CASE_INSENSITIVE);

    private static final Pattern PATRON_PUNTOS = Pattern.compile("Puntos\\s*[:]?\\s*(\\d{1,3})", Pattern.CASE_INSENSITIVE);
    private static final Pattern PATRON_NUMERO_LICENCIA = Pattern.compile("LICENCIA\\s*NUMERO\\s*[:]?\\s*([A-Z0-9\\-]+)", Pattern.CASE_INSENSITIVE);


    @Cacheable(value = "licencia", key = "#root.args[0]")
    public LicenciaResponse consultarPuntos(String cedula, String placa) {
        LicenciaResponse r = new LicenciaResponse();
        r.setCedula(cedula);
        r.setNumeroLicencia("N/A");
        r.setClaseLicencia("N/A");
        r.setFechaEmision("N/A");
        r.setFechaCaducidad("N/A");
        r.setRestricciones("N/A");
        r.setNombre("N/A");
        r.setPuntos(0);
        r.setObtenidoDeCache(false);

        try {
            String url = "https://consultaweb.ant.gob.ec/PortalWEB/paginas/clientes/clp_grid_citaciones.jsp"
                    + "?ps_tipo_identificacion=CED&ps_identificacion=" + cedula
                    + "&ps_placa=" + (placa == null ? "" : placa);

            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (compatible; consulta-bot/1.0)")
                    .timeout(10_000)
                    .get();

            String bodyText = doc.text();

            // 1) Nombre probable 
            Elements elsTexto = doc.select("body *");
            for (Element e : elsTexto) {
                String t = e.ownText().trim();
                if (t.length() > 10 && t.matches("[A-ZÑÁÉÍÓÚ ]{6,}")) {
                    // tomamos la primera coincidencia razonable
                    r.setNombre(t);
                    break;
                }
            }

            // 2) Buscar patrón LICENCIA 
            Matcher mValidez = PATRON_LICENCIA_VALIDEZ.matcher(bodyText);
            if (mValidez.find()) {
                String tipo = mValidez.group(1).trim();
                String fechaInicio = mValidez.group(2).trim();
                String fechaFin = mValidez.group(3).trim();

                r.setClaseLicencia(tipo);
                r.setFechaEmision(fechaInicio);
                r.setFechaCaducidad(fechaFin);
            } else {
                Elements nodes = doc.getElementsContainingOwnText("LICENCIA TIPO");
                if (!nodes.isEmpty()) {
                    String frag = nodes.get(0).ownText();
                    Matcher mSimple = Pattern.compile("LICENCIA\\s*TIPO\\s*[:]?\\s*([A-Za-z0-9])", Pattern.CASE_INSENSITIVE).matcher(frag);
                    if (mSimple.find()) r.setClaseLicencia(mSimple.group(1));
                }
                // buscar VALIDEZ a su alrededor
                Elements nodesVal = doc.getElementsContainingOwnText("VALIDEZ");
                if (!nodesVal.isEmpty()) {
                    String frag = nodesVal.get(0).ownText();
                    Matcher mDates = Pattern.compile("([0-9]{2}[-/][0-9]{2}[-/][0-9]{4})").matcher(frag);
                    if (mDates.find()) r.setFechaEmision(mDates.group(1));
                    if (mDates.find()) r.setFechaCaducidad(mDates.group(1)); // segundo match (si existe)
                }
            }

            // 3) Numero de licencia (si aparece explícito)
            Matcher mNum = PATRON_NUMERO_LICENCIA.matcher(bodyText);
            if (mNum.find()) {
                r.setNumeroLicencia(mNum.group(1).trim());
            }

            // 4) Puntos
            Matcher mPuntos = PATRON_PUNTOS.matcher(bodyText);
            if (mPuntos.find()) {
                try {
                    r.setPuntos(Integer.parseInt(mPuntos.group(1)));
                } catch (Exception ignore) {}
            } else {
                if (bodyText.toLowerCase().contains("sin registros")) {
                    r.setPuntos(30);
                }
            }

            // 5) Restricciones 
            if (bodyText.toLowerCase().contains("restric")) {
                for (Element e : elsTexto) {
                    String t = e.ownText().trim();
                    if (t.toLowerCase().contains("restric")) {
                        r.setRestricciones(t);
                        break;
                    }
                }
            }

            if ("N/A".equals(r.getNombre())) {
                Element strong = doc.selectFirst("strong, b");
                if (strong != null) {
                    String t = strong.text().trim();
                    if (t.length() > 6 && t.matches(".*[A-Z].*")) r.setNombre(t);
                }
            }

            r.setObtenidoDeCache(false);
            return r;

        } catch (Exception ex) {
            // valores por defecto conservadores
            System.err.println("Error scraping ANT (licencia): " + ex.getMessage());
            r.setNumeroLicencia("N/A");
            r.setClaseLicencia("N/A");
            r.setFechaEmision("N/A");
            r.setFechaCaducidad("N/A");
            r.setRestricciones("N/A");
            r.setNombre("N/A");
            r.setPuntos(30); 
            r.setObtenidoDeCache(false);
            return r;
        }
    }
}