package br.com.calculadora;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Representa e converte horários no formato (H)h(MM)[min].
 *
 * <p>Formatos aceitos (case-insensitive):</p>
 * <ul>
 *   <li>{@code 1h30}    → 1 hora e 30 minutos</li>
 *   <li>{@code 1h30min} → 1 hora e 30 minutos</li>
 *   <li>{@code 2h}      → 2 horas, 0 minutos</li>
 *   <li>{@code 45min}   → 0 horas, 45 minutos</li>
 *   <li>{@code 45}      → 45 minutos (apenas dígitos também aceitos)</li>
 * </ul>
 */
public class Horario {

    /**
     * Pattern que captura:
     *   grupo 1 → horas    (opcional, ex: "2" em "2h30")
     *   grupo 2 → minutos  (opcional, ex: "30" em "2h30" ou "45" em "45min")
     *
     * Variações cobertas:
     *   2h30min  |  2h30  |  2h  |  30min  |  30
     */
    private static final Pattern PATTERN_HORARIO = Pattern.compile(
            "^(\\d+)h(\\d+)(?:min)?$"   // NhMM[min]
            + "|^(\\d+)h$"               // Nh
            + "|^(\\d+)min$"             // MMmin
            + "|^(\\d+)$",               // MM (só número)
            Pattern.CASE_INSENSITIVE
    );

    /**
     * Converte uma string no formato de horário para total de minutos.
     *
     * @param token string a ser interpretada (ex: "1h30", "45min", "2h")
     * @return total em minutos
     * @throws IllegalArgumentException se o formato for inválido
     */
    public static int parsearParaMinutos(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Token de horário vazio ou nulo.");
        }

        String t = token.trim().toLowerCase();
        Matcher m = PATTERN_HORARIO.matcher(t);

        if (!m.matches()) {
            throw new IllegalArgumentException(
                    "Formato inválido: '" + token + "'. Use ex: 1h30, 2h, 45min."
            );
        }

        // NhMM[min]
        if (m.group(1) != null) {
            int horas   = Integer.parseInt(m.group(1));
            int minutos = Integer.parseInt(m.group(2));
            validarMinutos(minutos, token);
            return horas * 60 + minutos;
        }

        // Nh
        if (m.group(3) != null) {
            return Integer.parseInt(m.group(3)) * 60;
        }

        // MMmin
        if (m.group(4) != null) {
            int minutos = Integer.parseInt(m.group(4));
            validarMinutos(minutos, token);
            return minutos;
        }

        // Apenas número — interpreta como minutos
        if (m.group(5) != null) {
            int minutos = Integer.parseInt(m.group(5));
            validarMinutos(minutos, token);
            return minutos;
        }

        throw new IllegalArgumentException("Formato inválido: '" + token + "'.");
    }

    /**
     * Formata um total de minutos para o padrão NhMM.
     *
     * <p>Exemplos:</p>
     * <ul>
     *   <li>90  → "1h30"</li>
     *   <li>120 → "2h"</li>
     *   <li>-30 → "-30min"</li>
     *   <li>0   → "0min"</li>
     * </ul>
     *
     * @param totalMinutos valor a formatar (pode ser negativo)
     * @return string formatada
     */
    public static String formatarMinutos(int totalMinutos) {
        if (totalMinutos == 0) {
            return "0min";
        }

        boolean negativo = totalMinutos < 0;
        int absoluto = Math.abs(totalMinutos);

        int horas   = absoluto / 60;
        int minutos = absoluto % 60;

        StringBuilder sb = new StringBuilder();
        if (negativo) sb.append('-');

        if (horas > 0 && minutos > 0) {
            sb.append(horas).append('h').append(minutos);
        } else if (horas > 0) {
            sb.append(horas).append('h');
        } else {
            sb.append(minutos).append("min");
        }

        return sb.toString();
    }

    // -------------------------------------------------------------------------

    private static void validarMinutos(int minutos, String token) {
        if (minutos >= 60) {
            throw new IllegalArgumentException(
                    "Minutos inválidos (" + minutos + ") em '" + token
                    + "'. Use o formato correto, ex: 1h" + minutos + " em vez de " + minutos + "min."
            );
        }
    }
}
