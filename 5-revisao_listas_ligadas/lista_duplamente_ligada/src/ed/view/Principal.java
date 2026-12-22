package ed.view;

import java.util.Scanner;

import ed.tad.ListaDuplamenteLigada;
import ed.tad.No;

public class Principal {

	private static final Scanner sc = new Scanner(System.in);
	private static final ListaDuplamenteLigada lista = new ListaDuplamenteLigada();

	public static void main(String[] args) {
		int opc;
		do {
			System.out.println("""

					LISTA DUPLAMENTE LIGADA (elementos: %d)
					 [1] - Inserir no início
					 [2] - Inserir no final
					 [3] - Remover do início
					 [4] - Remover do final
					 [5] - Imprimir do início para o fim
					 [6] - Imprimir do fim para o início
					 [7] - Ler uma posição, do início para o fim
					 [8] - Ler uma posição, do fim para o início
					 [9] - Buscar um valor, do início para o fim
					[10] - Buscar um valor, do fim para o início
					[11] - Inserir em uma posição, do início para o fim
					[12] - Inserir em uma posição, do fim para o início
					[13] - Remover de uma posição, do início para o fim
					[14] - Remover de uma posição, do fim para o início
					[98] - Carregar alguns elementos
					[99] - Apagar a lista
					 [0] - Encerrar""".formatted(lista.getQtd()));
			opc = leInteiro("Opção: ");

			switch (opc) {
			case 1 -> {
				lista.insereInicio(criaNo());
				imprime(true);
			}
			case 2 -> {
				lista.insereUltimo(criaNo());
				imprime(true);
			}
			case 3 -> mostra("Removido", lista.removeInicio());
			case 4 -> mostra("Removido", lista.removeUltimo());
			case 5 -> imprime(true);
			case 6 -> imprime(false);
			case 7 -> mostra("Elemento", lista.getPosDoInicio(lePosicao()));
			case 8 -> mostra("Elemento", lista.getPosDoFim(lePosicao()));
			case 9 -> mostra("Elemento", lista.getElemDoInicio(leInteiro("Valor: ")));
			case 10 -> mostra("Elemento", lista.getElemDoFim(leInteiro("Valor: ")));
			case 11 -> avisa(lista.inserePosParaFim(lePosicao(), criaNo()));
			case 12 -> avisa(lista.inserePosParaInicio(lePosicao(), criaNo()));
			case 13 -> mostra("Removido", lista.removePosParaFim(lePosicao()));
			case 14 -> mostra("Removido", lista.removePosParaInicio(lePosicao()));
			case 98 -> {
				for (int v = 10; v <= 50; v += 10) {
					lista.insereUltimo(new No("Elemento_" + v, v));
				}
				imprime(true);
			}
			case 99 -> {
				lista.destroi();
				System.out.println("A lista foi apagada.");
			}
			}
		} while (opc != 0);
	}

	private static No criaNo() {
		System.out.print("Nome: ");
		String nome = sc.next();
		return new No(nome, leInteiro("Valor: "));
	}

	private static int lePosicao() {
		return leInteiro("Posição, a partir de 1: ");
	}

	private static void imprime(boolean paraFim) {
		if (lista.isEmpty()) {
			System.out.println("A lista está vazia.");
		} else if (paraFim) {
			lista.imprimeParaFim();
		} else {
			lista.imprimeParaInicio();
		}
	}

	private static void mostra(String acao, No e) {
		System.out.println(e == null ? "Não há esse elemento na lista." : acao + ": " + e);
	}

	private static void avisa(boolean inseriu) {
		if (inseriu) {
			lista.imprimeParaFim();
		} else {
			System.out.println("Essa posição não existe.");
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
