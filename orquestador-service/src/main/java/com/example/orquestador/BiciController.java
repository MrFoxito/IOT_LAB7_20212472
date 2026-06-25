package com.example.orquestador;

import com.example.orquestador.dto.RespuestaAprobada;
import com.example.orquestador.dto.RespuestaError;
import com.example.orquestador.dto.SolicitudDesbloqueo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.UUID;

@RestController
public class BiciController {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ValidadorFeignClient validadorFeignClient;

    @PostMapping("/bici/solicitar-desbloqueo")
    public ResponseEntity<?> solicitarDesbloqueo(@RequestBody SolicitudDesbloqueo solicitud) {
        System.out.println("\n[ORQUESTADOR] -> Recibiendo petición de desbloqueo...");
        System.out.println("  |> Código: " + solicitud.getCodigo());
        System.out.println("  |> PIN: " + solicitud.getPin());

        if (solicitud.getCodigo() == null || solicitud.getPin() == null) {
            System.out.println("[ORQUESTADOR] <- ERROR: Faltan campos obligatorios.");
            return ResponseEntity.badRequest().body(new RespuestaError("Faltan campos obligatorios."));
        }

        Boolean esAlumnoValido = false;
        try {
            System.out.println("[ORQUESTADOR] -> Consultando pucp-validador-service (RestTemplate) para validar alumno...");
            esAlumnoValido = restTemplate.getForObject("http://pucp-validador-service/validar/alumno/" + solicitud.getCodigo(), Boolean.class);
            System.out.println("  |> Respuesta Alumno: " + esAlumnoValido);
        } catch (Exception e) {
            System.out.println("[ORQUESTADOR] <- ERROR: Falló conexión RestTemplate.");
            e.printStackTrace();
            return ResponseEntity.badRequest().body(new RespuestaError("Error de conexión al validar alumno."));
        }

        if (esAlumnoValido == null || !esAlumnoValido) {
            System.out.println("[ORQUESTADOR] <- RECHAZADO: Código inválido.");
            return ResponseEntity.badRequest().body(new RespuestaError("El código de alumno no es válido según los criterios."));
        }

        Boolean esCandadoValido = false;
        try {
            System.out.println("[ORQUESTADOR] -> Consultando pucp-validador-service (FeignClient) para validar PIN...");
            esCandadoValido = validadorFeignClient.validarCandado(solicitud.getPin());
            System.out.println("  |> Respuesta PIN: " + esCandadoValido);
        } catch (Exception e) {
            System.out.println("[ORQUESTADOR] <- ERROR: Falló conexión FeignClient.");
            e.printStackTrace();
            return ResponseEntity.badRequest().body(new RespuestaError("Error de conexión al validar candado."));
        }

        if (esCandadoValido == null || !esCandadoValido) {
            System.out.println("[ORQUESTADOR] <- RECHAZADO: PIN inválido.");
            return ResponseEntity.badRequest().body(new RespuestaError("El PIN del candado IoT no es válido."));
        }

        System.out.println("[ORQUESTADOR] <- APROBADO: Generando token y retornando HTTP 200 OK.");
        RespuestaAprobada respuesta = new RespuestaAprobada();
        respuesta.setStatus("APROBADO");
        respuesta.setIot_auth_token("PUCP-BIKE-" + UUID.randomUUID().toString().substring(0, 8));
        respuesta.setDesbloqueo_expira_en(120);
        
        String timestampStr = java.time.LocalDateTime.now().withNano(0).format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        respuesta.setTimestamp_aprobacion(timestampStr);

        return ResponseEntity.ok(respuesta);
    }
}
