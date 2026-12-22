package ed.view;

import java.util.Scanner;

import ed.tad.ListaDuplamenteLigadaCircular;
import ed.tad.No;

public class Principal {

	private static final Scanner sc = new Scanner(System.in);
	private static final ListaDuplamenteLigadaCircular lista = new ListaDuplamenteLigadaCircular();

	public static void main(String[] args) {
		int opc;
		do {
			System.out.println("""

					LISTA DUPLAMENTE LIGADA CIRCULAR (elementos: %d)
					 [1] - Inserir no início
					 [2] - Inserir no final
					 [3] - Inserir em uma posição, no sentido horário
					 [4] - Inserir em uma posição, no sentido anti-horário
					 [5] - Remover do início
					 [6] - Remover do final
					 [7] - Remover de uma posição, no sentido horário
					 [8] - Remover de uma posição, no sentido anti-horário
					 [9] - Imprimir no sentido horário
					[10] - Imprimir no sentido anti-horário
					[11] - Dar duas voltas na lista
					 [0] - Encerrar""".formatted(lista.getQtd()));
			opc = leInteiro("Opção: ");

			switch (opc) {
			case 1 -> {
				lista.insereInicio(new No(leInteiro("Id: ")));
				lista.imprimeHorario();
			}
			case 2 -> {
				lista.insereUltimo(new No(leInteiro("Id: ")));
				lista.imprimeHorario();
			}
			case 3 -> {
				No atual = lista.getPosHorario(lista.getInicio(), leInteiro("Posição, a partir de 1: "));
				avisa(lista.insereHorario(new No(leInteiro("Id: ")), atual));
			}
			case 4 -> {
				No atual = lista.getPosAntiHorario(lista.getInicio(), leInteiro("Posição, a partir de 1: "));
				avisa(lista.insereAntihorario(new No(leInteiro("Id: ")), atual));
			}
			case 5 -> mostra(lista.removeInicio());
			case 6 -> mostra(lista.removeFim());
			case 7 -> remove(lista.getPosHorario(lista.getInicio(), leInteiro("Posição, a partir de 1: ")));
			case 8 -> remove(lista.getPosAntiHorario(lista.getInicio(), leInteiro("Posição, a partir de 1: ")));
			case 9 -> lista.imprimeHorario();
			case 10 -> lista.imprimeAntiHorario();
			case 11 -> {
				No e = lista.getInicio();
				for (int i = 0; i < 2 * lista.getQtd(); i++) {
					System.out.print(e.getId() + " ");
					e = e.getProximo();
				}
				System.out.println();
			}
			}
		} while (opc != 0);
	}

	private static void remove(No e) {
		lista.removeElemento(e);
		mostra(e);
	}

	private static void mostra(No e) {
		System.out.println(e == null ? "Não há elemento nessa posição." : "Removido: " + e.getId());
	}

	private static void avisa(boolean inseriu) {
		if (inseriu) {
			lista.imprimeHorario();
		} else {
			System.out.println("Não há elemento nessa posição. Para entrar depois do último, use a opção 2.");
		}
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
