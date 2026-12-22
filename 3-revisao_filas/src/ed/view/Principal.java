package ed.view;

import java.util.Scanner;

import ed.tad.Fila;

public class Principal {

	private static final Scanner sc = new Scanner(System.in);

	public static void main(String[] args) {
		int tamanho = leInteiro("Tamanho máximo da fila: ");
		while (tamanho <= 0) {
			tamanho = leInteiro("O tamanho precisa ser maior que zero: ");
		}
		Fila fila = new Fila(tamanho);
		int opc;
		do {
			System.out.println("""

					FILA CIRCULAR
					[1] - Inserir elemento
					[2] - Remover elemento
					[3] - Imprimir a fila
					[4] - Informações da fila
					[0] - Encerrar""");
			opc = leInteiro("Opção: ");

			switch (opc) {
			case 1 -> System.out.println(fila.enqueue(leInteiro("Elemento a inserir: ")));
			case 2 -> {
				Integer elem = fila.dequeue();
				System.out.println(elem == null ? "A fila está vazia." : "Elemento removido: " + elem);
			}
			case 3 -> System.out.println(fila.print());
			case 4 -> {
				System.out.println("Capacidade: " + fila.getTamanho());
				System.out.println("Quantidade: " + fila.size());
				System.out.println("Primeiro elemento: " + (fila.isEmpty() ? "nenhum" : fila.peek()));
				System.out.println("Ponteiro início: " + fila.getInicio());
				System.out.println("Ponteiro fim: " + fila.getFim());
				System.out.println("Última operação: " + fila.getOperacao());
			}
			}
		} while (opc != 0);
	}

	private static int leInteiro(String pergunta) {
		System.out.print(pergunta);
		while (!sc.hasNextInt()) {
			sc.next();
			System.out.print("Digite um número inteiro: ");
		}
		return sc.nextInt();
	}
}
