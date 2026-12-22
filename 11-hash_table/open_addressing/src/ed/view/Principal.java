package ed.view;

import java.util.Scanner;

import ed.tad.Element;
import ed.tad.HashTable;
import ed.tad.Probing;

public class Principal {

	private static final Scanner sc = new Scanner(System.in);

	public static void main(String[] args) {
		HashTable table = configura();
		int opc;
		do {
			System.out.println("""

					TABELA DE DISPERSÃO, endereçamento aberto
					Elementos: %d, posições: %d, fator de carga: %.3f
					[1] - Inserir elemento
					[2] - Buscar elemento
					[3] - Remover elemento
					[4] - Imprimir a tabela
					[5] - Rehashing para uma tabela maior
					[6] - Eliminar as marcas de REMOVIDO
					[7] - Inserir os valores da apostila (18, 27, 13, 26, 40, 48 e 55)
					[0] - Encerrar""".formatted(table.getQty(), table.getSize(), table.loadFactor()));
			opc = leInteiro("Opção: ");

			switch (opc) {
			case 1 -> {
				int value = leInteiro("Valor: ");
				System.out.print("Nome: ");
				insere(table, new Element(value, sc.next(), ""));
				imprime(table);
			}
			case 2 -> {
				int position = table.findElement(leInteiro("Valor: "));
				if (position == -1) {
					System.out.println("Esse elemento não está na tabela.");
				} else {
					System.out.println("Está na posição " + position + ": " + table.getElementFromPosition(position));
				}
			}
			case 3 -> {
				Element e = table.remove(leInteiro("Valor: "));
				System.out.println(e == null ? "Esse elemento não está na tabela." : "Removido: " + e);
				imprime(table);
			}
			case 4 -> imprime(table);
			case 5 -> {
				table.rehash();
				imprime(table);
			}
			case 6 -> {
				table.clearMarks();
				imprime(table);
			}
			case 7 -> {
				for (int value : new int[] { 18, 27, 13, 26, 40, 48, 55 }) {
					insere(table, new Element(value, "Elemento_" + value, ""));
				}
				imprime(table);
			}
			}
		} while (opc != 0);
	}

	private static HashTable configura() {
		int size = leInteiro("Tamanho da tabela: ");
		while (size < 2) {
			size = leInteiro("São necessárias pelo menos 2 posições: ");
		}
		Probing probing = switch (leInteiro("Sondagem [1] linear [2] quadrática [3] duplo hash: ")) {
			case 2 -> Probing.QUADRATIC;
			case 3 -> Probing.DOUBLE_HASH;
			default -> Probing.LINEAR;
		};
		if (leInteiro("Sem vaga [1] espera na fila auxiliar [2] a tabela cresce: ") != 2) {
			return new HashTable(size, probing);
		}
		return new HashTable(size, probing, probing == Probing.QUADRATIC ? 0.5 : 0.75);
	}

	private static void insere(HashTable table, Element e) {
		System.out.println(e.getValue() + ": " + switch (table.insert(e)) {
			case SUCCESS -> "inserido";
			case ELEMENT_REPEATED -> "já existe um elemento com esse valor";
			case TABLE_FULL -> "sem vaga, ficou na fila auxiliar";
		});
	}

	private static void imprime(HashTable table) {
		System.out.print(table.printTable());
		if (!table.getWaiting().isEmpty()) {
			System.out.println("Fila auxiliar: " + table.getWaiting());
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
