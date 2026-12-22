package ed.view;

import java.util.Scanner;

import ed.tad.Pilha;

public class Principal {

	private static final Scanner sc = new Scanner(System.in);

	public static void main(String[] args) {
		int capacidade = leInteiro("Tamanho da pilha: ");
		while (capacidade <= 0) {
			capacidade = leInteiro("O tamanho precisa ser maior que zero: ");
		}
		Pilha pilha = new Pilha(capacidade);
		int opc;
		do {
			System.out.println("""

					PILHA ESTÁTICA
					[1] - Adicionar
					[2] - Remover
					[3] - Exibir a pilha
					[4] - Conferir os parênteses de uma expressão
					[0] - Sair""");
			opc = leInteiro("Opção: ");

			switch (opc) {
			case 1 -> {
				if (pilha.estaCheia()) {
					System.out.println("A pilha está cheia!");
				} else {
					pilha.push(leInteiro("Elemento: "));
					pilha.imprimirPilha();
				}
			}
			case 2 -> {
				if (pilha.estaVazia()) {
					System.out.println("A pilha está vazia!");
				} else {
					System.out.println("Elemento removido: " + pilha.pop());
				}
			}
			case 3 -> pilha.imprimirPilha();
			case 4 -> {
				System.out.print("Expressão: ");
				sc.nextLine();
				boolean certa = Delimitadores.confere(sc.nextLine());
				System.out.println(certa ? "Tudo fecha na ordem certa." : "Há algo aberto ou fechado fora de ordem.");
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
