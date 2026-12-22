package ed.view;

import java.util.Scanner;

import ed.tad.ListaLigada;
import ed.tad.No;

public class Principal {

	private static final Scanner sc = new Scanner(System.in);

	public static void main(String[] args) {
		ListaLigada lista = new ListaLigada();
		int opc;
		do {
			System.out.println("""

					LISTA LIGADA, primeira implementação
					[1] - Inserir elemento no início
					[2] - Remover elemento do início
					[3] - Imprimir a lista
					[0] - Encerrar""");
			opc = leInteiro("Opção: ");

			switch (opc) {
			case 1 -> {
				System.out.print("Nome: ");
				String nome = sc.next();
				lista.push(new No(nome, leInteiro("Valor: ")));
				lista.imprime();
			}
			case 2 -> {
				No e = lista.pop();
				System.out.println(e == null ? "A lista está vazia." : "Removido: " + e);
			}
			case 3 -> {
				if (lista.isEmpty()) {
					System.out.println("A lista está vazia.");
				}
				lista.imprime();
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
