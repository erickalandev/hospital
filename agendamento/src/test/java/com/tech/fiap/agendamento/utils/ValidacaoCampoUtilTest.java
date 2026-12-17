package com.tech.fiap.agendamento.utils;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidacaoCampoUtilTest {

    @Test
    void obrigatorioStringDeveRetornarValorSemEspacosNasExtremidades() {
        assertEquals("nome válido", ValidacaoCampoUtil.obrigatorio("  nome válido  ", "nome"));
    }

    @Test
    void obrigatorioStringDeveRejeitarValorNuloVazioOuEmBranco() {
        assertThrows(IllegalArgumentException.class, () -> ValidacaoCampoUtil.obrigatorio(null, "nome"));
        assertThrows(IllegalArgumentException.class, () -> ValidacaoCampoUtil.obrigatorio("", "nome"));
        assertThrows(IllegalArgumentException.class, () -> ValidacaoCampoUtil.obrigatorio("   ", "nome"));
    }

    @Test
    void obrigatorioGenericoDeveRetornarOMesmoObjeto() {
        Object valor = new Object();

        assertSame(valor, ValidacaoCampoUtil.obrigatorio(valor, "valor obrigatório"));
    }

    @Test
    void obrigatorioGenericoDeveRejeitarNuloComMensagemInformada() {
        Object valorNulo = null;
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ValidacaoCampoUtil.obrigatorio(valorNulo, "valor obrigatório")
        );

        assertEquals("valor obrigatório", exception.getMessage());
    }

    @Test
    void validarDataFuturaDeveAceitarDataFutura() {
        ValidacaoCampoUtil.validarDataFutura(LocalDateTime.now().plusDays(1));
    }

    @Test
    void validarDataFuturaDeveRejeitarDataPassada() {
        assertThrows(IllegalArgumentException.class,
                () -> ValidacaoCampoUtil.validarDataFutura(LocalDateTime.now().minusSeconds(1)));
    }

    @Test
    void parseDataHoraDeveConverterFormatoIsoValido() {
        LocalDateTime dataHora = LocalDateTime.of(2030, 5, 20, 14, 30);

        assertEquals(dataHora, ValidacaoCampoUtil.parseDataHora("2030-05-20T14:30:00"));
    }

    @Test
    void parseDataHoraDeveRejeitarFormatoInvalidoEManterCausa() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ValidacaoCampoUtil.parseDataHora("20/05/2030 14:30")
        );

        assertEquals("dataHoraMarcada deve estar no formato ISO, por exemplo 2030-05-20T14:30:00.", exception.getMessage());
        org.junit.jupiter.api.Assertions.assertInstanceOf(DateTimeParseException.class, exception.getCause());
    }
}


