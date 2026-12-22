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

					LISTA LIGADA, segunda implementação (fila)
					[1] - Inserir elemento no final
					[2] - Remover elemento do início
					[3] - Furar a fila (inserir em uma posição)
					[4] - Desistir da fila (remover de uma posição)
					[5] - Buscar por valor
					[6] - Imprimir a lista
					[0] - Encerrar""");
			opc = leInteiro("Opção: ");

			switch (opc) {
			case 1 -> {
				lista.enqueue(criaNo());
				lista.imprime();
			}
			case 2 -> mostra("Removido", lista.dequeue());
			case 3 -> {
				int posicao = leInteiro("Posição, a partir de 1: ");
				if (lista.inserePos(posicao, criaNo())) {
					lista.imprime();
				} else {
					System.out.println("Essa posição não existe.");
				}
			}
			case 4 -> mostra("Removido", lista.removePos(leInteiro("Posição, a partir de 1: ")));
			case 5 -> mostra("Encontrado", lista.getElem(leInteiro("Valor: ")));
			case 6 -> {
				if (lista.isEmpty()) {
					System.out.println("A lista está vazia.");
				}
				lista.imprime();
			}
			}
		} while (opc != 0);
	}

	private static No criaNo() {
		System.out.print("Nome: ");
		String nome = sc.next();
		return new No(nome, leInteiro("Valor: "));
	}

	private static void mostra(String acao, No e) {
		System.out.println(e == null ? "Não há esse elemento na lista." : acao + ": " + e);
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
