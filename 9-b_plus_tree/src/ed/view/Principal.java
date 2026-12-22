package ed.view;

import java.util.List;
import java.util.Scanner;

import ed.tad.BPlusTree;
import ed.tad.Element;

public class Principal {

	// com estes valores e sem o 95, uma árvore de ordem 5 fica igual à da Figura 2 da apostila
	private static final int[] FIGURA_2 = { 10, 20, 30, 35, 45, 50, 60, 62, 70, 75, 80, 90, 95, 40, 55 };

	private static final Scanner sc = new Scanner(System.in);

	public static void main(String[] args) {
		int ordem = leInteiro("Ordem da árvore (máximo de filhos por página): ");
		while (ordem < 3) {
			ordem = leInteiro("A ordem mínima é 3: ");
		}
		BPlusTree tree = new BPlusTree(ordem);
		int opc;
		do {
			System.out.println("""

					ÁRVORE B+ DE ORDEM %d (elementos: %d, até %d por página)
					[1] - Inserir
					[2] - Remover
					[3] - Buscar
					[4] - Listar um intervalo, pelas folhas
					[5] - Imprimir por níveis
					[6] - Começar com os valores da Figura 2 (na ordem 5, experimente remover 45)
					[0] - Encerrar""".formatted(ordem, tree.getQty(), ordem - 1));
			opc = leInteiro("Opção: ");

			switch (opc) {
			case 1 -> {
				int value = leInteiro("Chave: ");
				System.out.print("Nome: ");
				if (!tree.insert(new Element(value, sc.next()))) {
					System.out.println("Essa chave já está na árvore.");
				}
				tree.printTree();
			}
			case 2 -> {
				mostra("Removido", tree.remove(leInteiro("Chave: ")));
				tree.printTree();
			}
			case 3 -> mostra("Encontrado", tree.find(leInteiro("Chave: ")));
			case 4 -> {
				int from = leInteiro("De: ");
				List<Element> found = tree.range(from, leInteiro("Até: "));
				if (found.isEmpty()) {
					System.out.println("Nenhum elemento nesse intervalo.");
				}
				for (Element e : found) {
					System.out.println(e);
				}
			}
			case 5 -> tree.printTree();
			case 6 -> {
				tree = new BPlusTree(ordem);
				for (int value : FIGURA_2) {
					tree.insert(new Element(value, "Elemento_" + value));
				}
				tree.remove(95); // só serviu para provocar a última divisão
				tree.printTree();
			}
			}
		} while (opc != 0);
	}

	private static void mostra(String acao, Element e) {
		System.out.println(e == null ? "Essa chave não está na árvore." : acao + ": " + e);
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
