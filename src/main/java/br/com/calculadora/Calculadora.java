package br.com.calculadora;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Processa expressões de horário com soma e subtração,
 * mantendo o último resultado calculado como acumulado.
 *
 * <p>Formatos de expressão:</p>
 * <ul>
 *   <li>{@code 1h30+2h}      → calcula do zero: 1h30 + 2h = 3h30</li>
 *   <li>{@code +1h40}        → acrescenta ao acumulado: acum + 1h40</li>
 *   <li>{@code -30min}       → subtrai do acumulado: acum - 30min</li>
 *   <li>{@code 1h+2h-30min}  → encadeamento de operações</li>
 * </ul>
 */
public class Calculadora {

    /**
     * Divide a expressão nos tokens de horário, preservando o sinal à frente de cada um.
     * Ex: "1h30+2h-15min" → ["+1h30", "+2h", "-15min"]
     */
    private static final Pattern PATTERN_TOKENS = Pattern.compile(
            "([+-]?)([\\d]+(?:h(?:[\\d]+(?:min)?)?|min))",
            Pattern.CASE_INSENSITIVE
    );

    /** Último resultado calculado, em minutos. {@code null} quando não há acumulado. */
    private Integer acumuladoMinutos = null;

    // -------------------------------------------------------------------------

    /**
     * Calcula a expressão fornecida.
     *
     * <p>Se a expressão começa com {@code +} ou {@code -} (sem um valor inicial),
     * o acumulado atual é usado como ponto de partida.</p>
     *
     * @param expressao string digitada pelo usuário
     * @return resultado total em minutos
     * @throws IllegalArgumentException se a expressão for inválida ou ilegível
     */
    public int calcular(String expressao) {
        String expr = expressao.trim().replaceAll("\\s+", "");

        if (expr.isEmpty()) {
            throw new IllegalArgumentException("Expressão vazia.");
        }

        List<Operacao> operacoes = parsearOperacoes(expr);

        if (operacoes.isEmpty()) {
            throw new IllegalArgumentException(
                    "Nenhum horário reconhecido na expressão: '" + expressao + "'."
            );
        }

        int total;
        boolean primeiroEhRelativo = operacoes.get(0).relativo();

        if (primeiroEhRelativo) {
            // Expressão começa com + ou - → usa o acumulado como base
            if (acumuladoMinutos == null) {
                throw new IllegalArgumentException(
                        "Nenhum valor acumulado. Digite um horário completo primeiro, ex: 1h30."
                );
            }
            total = acumuladoMinutos;
        } else {
            // Expressão começa com um valor absoluto → ignora o acumulado
            Operacao primeira = operacoes.remove(0);
            total = primeira.minutos();
        }

        for (Operacao op : operacoes) {
            if (op.soma()) {
                total += op.minutos();
            } else {
                total -= op.minutos();
            }
        }

        acumuladoMinutos = total;
        return total;
    }

    /** Retorna {@code true} se há um valor acumulado de operações anteriores. */
    public boolean temAcumulado() {
        return acumuladoMinutos != null;
    }

    /** Retorna o acumulado formatado como string de horário. */
    public String getAcumuladoFormatado() {
        if (acumuladoMinutos == null) return "0min";
        return Horario.formatarMinutos(acumuladoMinutos);
    }

    /** Zera o valor acumulado. */
    public void resetarAcumulado() {
        acumuladoMinutos = null;
    }

    // -------------------------------------------------------------------------

    /**
     * Extrai a lista de operações (sinal + token de horário) da expressão.
     *
     * @param expr expressão sem espaços
     * @return lista de operações na ordem em que aparecem
     */
    private List<Operacao> parsearOperacoes(String expr) {
        List<Operacao> lista = new ArrayList<>();
        Matcher m = PATTERN_TOKENS.matcher(expr);

        int ultimoFim = 0;

        while (m.find()) {
            // Verifica se há caracteres não reconhecidos entre os tokens
            String entre = expr.substring(ultimoFim, m.start());
            if (!entre.isEmpty()) {
                throw new IllegalArgumentException(
                        "Trecho inválido na expressão: '" + entre + "'."
                );
            }
            ultimoFim = m.end();

            String sinal = m.group(1); // "" | "+" | "-"
            String token = m.group(2);

            int minutos = Horario.parsearParaMinutos(token);

            boolean soma     = !"-".equals(sinal);    // vazio ou "+" → soma
            boolean relativo = !sinal.isEmpty();       // tem sinal explícito → relativo ao acumulado

            lista.add(new Operacao(minutos, soma, relativo));
        }

        // Verifica sobras após o último token
        if (ultimoFim < expr.length()) {
            String sobra = expr.substring(ultimoFim);
            throw new IllegalArgumentException(
                    "Trecho inválido ao final da expressão: '" + sobra + "'."
            );
        }

        return lista;
    }

    // -------------------------------------------------------------------------

    /**
     * Representa uma única operação extraída da expressão.
     *
     * @param minutos  valor absoluto em minutos
     * @param soma     {@code true} para adição, {@code false} para subtração
     * @param relativo {@code true} se o sinal foi explicitado (usa acumulado como base)
     */
    private record Operacao(int minutos, boolean soma, boolean relativo) {}
}
