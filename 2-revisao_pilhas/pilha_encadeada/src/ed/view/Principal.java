package ed.view;

import java.util.Scanner;

import ed.tad.Pilha;

public class Principal {

	private static final Scanner sc = new Scanner(System.in);

	public static void main(String[] args) {
		Pilha pilha = new Pilha();
		int opc;
		do {
			System.out.println("""

					PILHA ENCADEADA
					[1] - Adicionar
					[2] - Remover
					[3] - Exibir a pilha
					[0] - Sair""");
			opc = leInteiro("Opção: ");

			switch (opc) {
			case 1 -> {
				pilha.push(leInteiro("Elemento: "));
				pilha.imprimirPilha();
			}
			case 2 -> {
				if (pilha.estaVazia()) {
					System.out.println("A pilha está vazia!");
				} else {
					System.out.println("Elemento removido: " + pilha.pop());
				}
			}
			case 3 -> pilha.imprimirPilha();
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
