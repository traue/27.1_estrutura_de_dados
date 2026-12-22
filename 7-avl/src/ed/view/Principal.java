package ed.view;

import java.util.Scanner;

import ed.tad.AvlNode;
import ed.tad.AvlTree;
import ed.tad.Element;

public class Principal {

	private static final int[] FIGURA_1 = { 10, 12, 16, 7, 19, 5, 22, 8, 20 };
	private static final int[] ESTUDO_DE_CASO = { 44, 17, 78, 50, 88 };

	private static final Scanner sc = new Scanner(System.in);
	private static final AvlTree avl = new AvlTree();

	public static void main(String[] args) {
		int opc;
		do {
			System.out.println("""

					ÁRVORE AVL (nós: %d, níveis: %d)
					[1] - Inserir nó
					[2] - Buscar nó
					[3] - Remover nó
					[4] - Percursos
					[5] - Desenhar a árvore
					[6] - Começar com os valores da Figura 1
					[7] - Começar com o estudo de caso (experimente inserir 62 ou 92)
					[8] - Esvaziar a árvore
					[0] - Encerrar""".formatted(avl.getQty(), avl.levels()));
			opc = leInteiro("Opção: ");

			switch (opc) {
			case 1 -> {
				int id = leInteiro("Id: ");
				System.out.print("Nome: ");
				if (avl.insert(new AvlNode(id, new Element(id, sc.next())))) {
					desenha();
				} else {
					System.out.println("Já existe um nó com esse id.");
				}
			}
			case 2 -> mostra("Encontrado", avl.findNodeById(leInteiro("Id: "))[1]);
			case 3 -> {
				mostra("Removido", avl.deleteNodeById(leInteiro("Id: ")));
				desenha();
			}
			case 4 -> {
				System.out.print("Pré-ordem: ");
				avl.preOrderRecursive(avl.getRoot());
				System.out.print("\nEm ordem:  ");
				avl.inOrderRecursive(avl.getRoot());
				System.out.print("\nPós-ordem: ");
				avl.postOrderRecursive(avl.getRoot());
				System.out.println();
			}
			case 5 -> TreePrinter.print(avl.getRoot());
			case 6 -> carrega(FIGURA_1);
			case 7 -> carrega(ESTUDO_DE_CASO);
			case 8 -> avl.emptyTree();
			}
		} while (opc != 0);
	}

	private static void carrega(int[] ids) {
		avl.emptyTree();
		for (int id : ids) {
			avl.insert(new AvlNode(id, new Element(id, "Elemento " + id)));
			if (!avl.getRotations().isEmpty()) {
				System.out.println("Ao inserir o " + id + ": " + String.join(", ", avl.getRotations()));
			}
		}
		TreePrinter.print(avl.getRoot());
	}

	private static void desenha() {
		for (String rotation : avl.getRotations()) {
			System.out.println("Foi preciso fazer uma " + rotation + ".");
		}
		TreePrinter.print(avl.getRoot());
	}

	private static void mostra(String acao, AvlNode node) {
		System.out.println(node == null ? "Não há esse nó na árvore." : acao + ": " + node.getData());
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
