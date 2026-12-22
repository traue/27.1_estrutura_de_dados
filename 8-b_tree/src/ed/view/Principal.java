package ed.view;

import java.util.Scanner;

import ed.tad.BTree;
import ed.tad.Page;

public class Principal {

	// nesta sequência, uma árvore de ordem 5 fica igual à da Figura 7 da apostila
	private static final int[] FIGURA_7 = { 10, 20, 30, 35, 40, 60, 62, 65, 70, 72, 75, 80, 85, 90, 45, 50 };

	private static final Scanner sc = new Scanner(System.in);

	public static void main(String[] args) {
		int ordem = leInteiro("Ordem da árvore (máximo de filhos por página): ");
		while (ordem < 3) {
			ordem = leInteiro("A ordem mínima é 3: ");
		}
		BTree tree = new BTree(ordem);
		int opc;
		do {
			System.out.println("""

					ÁRVORE B DE ORDEM %d (chaves: %d, até %d por página)
					[1] - Inserir
					[2] - Remover
					[3] - Buscar
					[4] - Imprimir em ordem
					[5] - Imprimir por níveis
					[6] - Começar com os valores da Figura 7 (na ordem 5, experimente inserir 55)
					[0] - Encerrar""".formatted(ordem, tree.getQty(), ordem - 1));
			opc = leInteiro("Opção: ");

			switch (opc) {
			case 1 -> {
				if (!tree.insert(leInteiro("Chave: "))) {
					System.out.println("Essa chave já está na árvore.");
				}
				tree.printTree();
			}
			case 2 -> {
				if (!tree.remove(leInteiro("Chave: "))) {
					System.out.println("Essa chave não está na árvore.");
				}
				tree.printTree();
			}
			case 3 -> {
				Page page = tree.find(leInteiro("Chave: "));
				System.out.println(page == null ? "Essa chave não está na árvore." : "Está na página " + page);
			}
			case 4 -> {
				tree.inOrder(tree.getRoot());
				System.out.println();
			}
			case 5 -> tree.printTree();
			case 6 -> {
				tree = new BTree(ordem);
				for (int key : FIGURA_7) {
					tree.insert(key);
				}
				tree.printTree();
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
