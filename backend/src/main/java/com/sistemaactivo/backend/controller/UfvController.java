package com.sistemaactivo.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.Duration;
import java.time.format.DateTimeFormatter;

/** Reads the official daily UFV value from Banco Central de Bolivia. */
@RestController
@RequestMapping("/api/indices-ufv")
public class UfvController {
    private static final URI BCB_ENDPOINT = URI.create("https://indicadores.bcb.gob.bo/ServiciosBCB/indicadores");
    private static final DateTimeFormatter BCB_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    public record UfvValue(LocalDate fecha, BigDecimal valor, String fuente) {}

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public UfvValue obtener(@RequestParam(required = false) LocalDate fecha) {
        LocalDate consulta = fecha == null ? LocalDate.now() : fecha;
        try {
            String requestXml = """
                    <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ind="http://ws.bcb.gob.bo">
                      <soapenv:Header/>
                      <soapenv:Body>
                        <ind:obtenerIndicador>
                          <codIndicador>1</codIndicador>
                          <codMoneda>76</codMoneda>
                          <fecha>%s</fecha>
                        </ind:obtenerIndicador>
                      </soapenv:Body>
                    </soapenv:Envelope>
                    """.formatted(consulta.format(BCB_DATE));
            HttpRequest request = HttpRequest.newBuilder(BCB_ENDPOINT)
                    .timeout(Duration.ofSeconds(8))
                    .header("Content-Type", "text/xml; charset=utf-8")
                    .header("Accept", "text/xml, application/soap+xml")
                    .POST(HttpRequest.BodyPublishers.ofString(requestXml, StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300)
                throw new IllegalStateException("BCB respondió HTTP " + response.statusCode());
            BigDecimal value = leerValor(response.body());
            return new UfvValue(consulta, value, "Banco Central de Bolivia");
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo consultar la UFV oficial del BCB para " + consulta + ". Intenta nuevamente.", ex);
        }
    }

    private BigDecimal leerValor(String xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        Document document = factory.newDocumentBuilder().parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        NodeList rows = document.getElementsByTagNameNS("*", "return");
        String value = null;
        for (int i = 0; i < rows.getLength(); i++) {
            NodeList fields = rows.item(i).getChildNodes();
            String code = null;
            String data = null;
            for (int j = 0; j < fields.getLength(); j++) {
                if ("codDato".equals(fields.item(j).getLocalName())) code = fields.item(j).getTextContent().trim();
                if ("dato".equals(fields.item(j).getLocalName())) data = fields.item(j).getTextContent().trim();
            }
            if ("CodError".equalsIgnoreCase(code) && !"0".equals(data))
                throw new IllegalStateException("El BCB respondió código de error " + data + ".");
            if ("Valor".equalsIgnoreCase(code)) value = data;
        }
        if (value == null || value.isBlank()) throw new IllegalStateException("La respuesta del BCB no contiene valor UFV.");
        return new BigDecimal(value.replace(',', '.'));
    }
}
