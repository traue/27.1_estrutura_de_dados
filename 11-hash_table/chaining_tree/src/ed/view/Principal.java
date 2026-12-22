package ed.view;

import java.util.Scanner;

import ed.tad.Element;
import ed.tad.HashOperation;
import ed.tad.HashTable;

public class Principal {

	private static final Scanner sc = new Scanner(System.in);

	public static void main(String[] args) {
		int size = leInteiro("Tamanho da tabela: ");
		while (size < 1) {
			size = leInteiro("O tamanho precisa ser maior que zero: ");
		}
		boolean cresce = leInteiro("A tabela cresce quando o fator de carga passa de 1? [1] sim [0] não: ") == 1;
		HashTable table = cresce ? new HashTable(size, 1) : new HashTable(size);
		int opc;
		do {
			System.out.println("""

					TABELA DE DISPERSÃO, encadeamento com árvore de busca
					Elementos: %d, posições: %d, fator de carga: %.3f
					[1] - Inserir elemento
					[2] - Buscar elemento
					[3] - Remover elemento
					[4] - Imprimir a tabela
					[5] - Rehashing para uma tabela maior
					[6] - Inserir alguns valores (34, 18, 50, 26, 42, 27 e 13)
					[0] - Encerrar""".formatted(table.getQty(), table.getSize(), table.loadFactor()));
			opc = leInteiro("Opção: ");

			switch (opc) {
			case 1 -> {
				int value = leInteiro("Valor: ");
				System.out.print("Nome: ");
				if (table.insert(new Element(value, sc.next(), "")) == HashOperation.ELEMENT_REPEATED) {
					System.out.println("Já existe um elemento com esse valor.");
				}
				System.out.print(table.printTable());
			}
			case 2 -> mostra("Encontrado", table.findElement(leInteiro("Valor: ")));
			case 3 -> {
				mostra("Removido", table.remove(leInteiro("Valor: ")));
				System.out.print(table.printTable());
			}
			case 4 -> System.out.print(table.printTable());
			case 5 -> {
				table.rehash();
				System.out.print(table.printTable());
			}
			case 6 -> {
				for (int value : new int[] { 34, 18, 50, 26, 42, 27, 13 }) {
					table.insert(new Element(value, "Elemento_" + value, ""));
				}
				System.out.print(table.printTable());
			}
			}
		} while (opc != 0);
	}

	private static void mostra(String acao, Element e) {
		System.out.println(e == null ? "Esse elemento não está na tabela." : acao + ": " + e);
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
