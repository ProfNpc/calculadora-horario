package br.com.calculadora;

import java.util.Scanner;

/**
 * Calculadora interativa de horários no formato (H)h(MM)[min].
 *
 * <p>Exemplos de uso:</p>
 * <pre>
 *   1h30+2h       → 3h30
 *   +1h40         → acumula sobre o último resultado (ex: 3h30 → 5h10)
 *   -30min        → subtrai do acumulado
 *   2h-45min      → calcula partindo do zero e subtrai
 *   q             → encerra o programa
 * </pre>
 */
public class CalculadoraHorario {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Calculadora calc = new Calculadora();

        System.out.println("===========================================");
        System.out.println("      CALCULADORA DE HORÁRIOS              ");
        System.out.println("===========================================");
        System.out.println("Formato: (H)h(MM)[min]  ex: 1h30, 2h, 45min");
        System.out.println("Operações: + e -        ex: 1h30+2h-15min");
        System.out.println("Início com operador usa o acumulado:  +1h");
        System.out.println("Digite 'q' para sair.");
        System.out.println("===========================================");

        while (true) {
            String acumuladoLabel = calc.temAcumulado()
                    ? " (acumulado: " + calc.getAcumuladoFormatado() + ")"
                    : "";
            System.out.print("\n> " + acumuladoLabel + "  ");

            String entrada = scanner.nextLine().trim();

            if (entrada.isBlank()) {
                continue;
            }

            if (entrada.equalsIgnoreCase("q")) {
                System.out.println("Encerrando. Até logo!");
                break;
            }

            if (entrada.equalsIgnoreCase("reset") || entrada.equalsIgnoreCase("r")) {
                calc.resetarAcumulado();
                System.out.println("Acumulado zerado.");
                continue;
            }

            try {
                int resultado = calc.calcular(entrada);
                String formatado = Horario.formatarMinutos(resultado);
                System.out.println("= " + formatado);
            } catch (IllegalArgumentException e) {
                System.out.println("Erro: " + e.getMessage());
                System.out.println("Exemplo válido: 1h30+2h  ou  +45min  ou  3h-1h30min");
            }
        }

        scanner.close();
    }
}
