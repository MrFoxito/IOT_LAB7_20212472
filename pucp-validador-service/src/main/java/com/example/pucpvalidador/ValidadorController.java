package com.example.pucpvalidador;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ValidadorController {

    @GetMapping("/validar/alumno/{codigo}")
    public boolean validarAlumno(@PathVariable("codigo") String codigo) {
        if (codigo == null || codigo.length() != 8) {
            return false;
        }
        if (!codigo.startsWith("20") && !codigo.startsWith("19")) {
            return false;
        }
        for (int i = 0; i < codigo.length(); i++) {
            if (!Character.isDigit(codigo.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    @GetMapping("/validar/candado/{pin}")
    public boolean validarCandado(@PathVariable("pin") String pin) {
        if (pin == null || pin.length() != 4) {
            return false;
        }
        for (int i = 0; i < pin.length(); i++) {
            if (!Character.isDigit(pin.charAt(i))) {
                return false;
            }
        }
        for (int i = 0; i < pin.length() - 1; i++) {
            if (pin.charAt(i) == pin.charAt(i + 1)) {
                return false;
            }
        }
        return true;
    }
}
