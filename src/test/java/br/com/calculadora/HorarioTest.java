package br.com.calculadora;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class HorarioTest {

    // -------------------------------------------------------------------------
    // parsearParaMinutos
    // -------------------------------------------------------------------------

    @ParameterizedTest(name = "''{0}'' → {1} min")
    @CsvSource({
            "1h30,    90",
            "1h30min, 90",
            "1H30MIN, 90",
            "2h,      120",
            "2H,      120",
            "45min,   45",
            "45MIN,   45",
            "0h,      0",
            "0min,    0",
            "10h,     600",
            "10h59,   659",
            "10h59min,659"
    })
    void parsear_formatosValidos(String token, int esperado) {
        assertEquals(esperado, Horario.parsearParaMinutos(token));
    }

    @ParameterizedTest(name = "''{0}'' deve lançar exceção")
    @CsvSource({
            "abc",
            "1h60",    // 60 minutos é inválido
            "h30",
            "1h30h",
            ""
    })
    void parsear_formatosInvalidos(String token) {
        assertThrows(IllegalArgumentException.class,
                () -> Horario.parsearParaMinutos(token));
    }

    // -------------------------------------------------------------------------
    // formatarMinutos
    // -------------------------------------------------------------------------

    @ParameterizedTest(name = "{0} min → ''{1}''")
    @CsvSource({
            "0,    0min",
            "30,   30min",
            "60,   1h",
            "90,   1h30",
            "120,  2h",
            "659,  10h59",
            "-30,  -30min",
            "-90,  -1h30"
    })
    void formatar_casosVariados(int minutos, String esperado) {
        assertEquals(esperado, Horario.formatarMinutos(minutos));
    }

    // -------------------------------------------------------------------------
    // Round-trip
    // -------------------------------------------------------------------------

    @Test
    void roundTrip_parsearEFormatar() {
        String[] tokens = {"1h30", "2h", "45min", "10h59"};
        for (String t : tokens) {
            int min = Horario.parsearParaMinutos(t);
            assertEquals(t, Horario.formatarMinutos(min),
                    "Round-trip falhou para: " + t);
        }
    }
}
