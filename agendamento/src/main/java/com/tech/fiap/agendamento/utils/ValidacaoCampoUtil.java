package com.tech.fiap.agendamento.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class ValidacaoCampoUtil {

    public static String obrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " é obrigatório.");
        }
        return valor.trim();
    }

    public static  <T> T obrigatorio(T valor, String mensagem) {
        if (valor == null) {
            throw new IllegalArgumentException(mensagem);
        }
        return valor;
    }

    public static void validarDataFutura(LocalDateTime dataHora) {
        if (!dataHora.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("A consulta deve ser agendada para uma data futura.");
        }
    }

    public static LocalDateTime parseDataHora(String valor) {
        try {
            return LocalDateTime.parse(valor);
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("dataHoraMarcada deve estar no formato ISO, por exemplo 2030-05-20T14:30:00.", exception);
        }
    }
}
