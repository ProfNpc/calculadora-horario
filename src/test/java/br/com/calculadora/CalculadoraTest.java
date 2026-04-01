package br.com.calculadora;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CalculadoraTest {

    private Calculadora calc;

    @BeforeEach
    void setUp() {
        calc = new Calculadora();
    }

    // -------------------------------------------------------------------------
    // Operações simples sem acumulado
    // -------------------------------------------------------------------------

    @Test
    void calcular_somaSimples() {
        // 1h30 + 2h = 3h30 = 210 min
        assertEquals(210, calc.calcular("1h30+2h"));
    }

    @Test
    void calcular_subtracao() {
        // 3h - 30min = 2h30 = 150 min
        assertEquals(150, calc.calcular("3h-30min"));
    }

    @Test
    void calcular_multiplasSomas() {
        // 1h + 1h + 1h = 3h
        assertEquals(180, calc.calcular("1h+1h+1h"));
    }

    @Test
    void calcular_somaESubtracao() {
        // 2h30 + 1h - 45min = 2h45 = 165 min
        assertEquals(165, calc.calcular("2h30+1h-45min"));
    }

    @Test
    void calcular_horarioUnico() {
        assertEquals(90, calc.calcular("1h30"));
    }

    @Test
    void calcular_resultadoNegativo() {
        // 30min - 1h = -30min
        assertEquals(-30, calc.calcular("30min-1h"));
    }

    // -------------------------------------------------------------------------
    // Acumulado
    // -------------------------------------------------------------------------

    @Test
    void acumulado_somarAoResultadoAnterior() {
        // 1h30 + 2h = 3h30
        calc.calcular("1h30+2h");
        // +1h40 → 3h30 + 1h40 = 5h10 = 310 min
        assertEquals(310, calc.calcular("+1h40"));
    }

    @Test
    void acumulado_subtrairDoResultadoAnterior() {
        calc.calcular("3h30"); // acumula 210
        // -1h → 3h30 - 1h = 2h30 = 150
        assertEquals(150, calc.calcular("-1h"));
    }

    @Test
    void acumulado_multiplosPassos() {
        calc.calcular("1h");          // acum = 60
        calc.calcular("+30min");      // acum = 90
        calc.calcular("+1h");         // acum = 150
        assertEquals(90, calc.calcular("-1h")); // 150 - 60 = 90
    }

    @Test
    void acumulado_novaSomaSemSinalResetaBase() {
        calc.calcular("5h");          // acum = 300
        // expressão sem sinal inicial → ignora acumulado
        assertEquals(120, calc.calcular("2h"));
        // acumulado agora é 120
        assertEquals(180, calc.calcular("+1h"));
    }

    @Test
    void acumulado_semAcumuladoLancaExcecao() {
        assertThrows(IllegalArgumentException.class,
                () -> calc.calcular("+1h"));
    }

    // -------------------------------------------------------------------------
    // Getters e reset
    // -------------------------------------------------------------------------

    @Test
    void temAcumulado_falseNoInicio() {
        assertFalse(calc.temAcumulado());
    }

    @Test
    void temAcumulado_trueAposCalculo() {
        calc.calcular("1h");
        assertTrue(calc.temAcumulado());
    }

    @Test
    void resetarAcumulado_removeSaldo() {
        calc.calcular("1h");
        calc.resetarAcumulado();
        assertFalse(calc.temAcumulado());
    }

    @Test
    void getAcumuladoFormatado_retornaFormatado() {
        calc.calcular("1h30+2h"); // 210 min = 3h30
        assertEquals("3h30", calc.getAcumuladoFormatado());
    }

    // -------------------------------------------------------------------------
    // Cenário descrito no enunciado
    // -------------------------------------------------------------------------

    @Test
    void cenarioEnunciado_1h30mais2h_resultadoE3h30() {
        int resultado = calc.calcular("1h30+2h");
        assertEquals("3h30", Horario.formatarMinutos(resultado));
    }

    @Test
    void cenarioEnunciado_acumulado3h30_mais1h40_resultadoE5h10() {
        calc.calcular("1h30+2h");            // → 3h30
        int resultado = calc.calcular("+1h40"); // → 5h10
        assertEquals("5h10", Horario.formatarMinutos(resultado));
    }
}
