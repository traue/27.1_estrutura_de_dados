package ed.view;

import java.util.Scanner;

import ed.tad.BinarySearchTree;
import ed.tad.Element;
import ed.tad.Node;

public class Principal {

	// na ordem em que precisam entrar para formar a Figura 1 da apostila
	private static final int[] FIGURA_1 = { 45, 31, 67, 22, 33, 53, 78, 12, 32, 37, 49, 57, 80, 42, 47, 51, 64, 40 };

	private static final Scanner sc = new Scanner(System.in);

	public static void main(String[] args) {
		BinarySearchTree bst = new BinarySearchTree();
		int opc;
		do {
			System.out.println("""

					ÁRVORE BINÁRIA DE BUSCA (nós: %d, níveis: %d)
					[1] - Inserir nó
					[2] - Inserir nó, com recursão
					[3] - Buscar nó
					[4] - Remover nó
					[5] - Percursos recursivos
					[6] - Percursos iterativos
					[7] - Menor e maior valor
					[8] - Desenhar a árvore
					[9] - Começar com a árvore da Figura 1
					[0] - Encerrar""".formatted(bst.getQty(), bst.levels(bst.getRoot())));
			opc = leInteiro("Opção: ");

			switch (opc) {
			case 1 -> avisa(bst, bst.insert(criaNo()));
			case 2 -> avisa(bst, bst.insertRecursive(criaNo()));
			case 3 -> mostra("Encontrado", bst.findNodeById(leInteiro("Id: "))[1]);
			case 4 -> {
				mostra("Removido", bst.remove(leInteiro("Id: ")));
				TreePrinter.print(bst.getRoot());
			}
			case 5 -> {
				System.out.print("Pré-ordem: ");
				bst.preOrderRecursive(bst.getRoot());
				System.out.print("\nEm ordem:  ");
				bst.inOrderRecursive(bst.getRoot());
				System.out.print("\nPós-ordem: ");
				bst.postOrderRecursive(bst.getRoot());
				System.out.println();
			}
			case 6 -> {
				System.out.print("Pré-ordem: ");
				bst.preOrderIterative(bst.getRoot());
				System.out.print("\nEm ordem:  ");
				bst.inOrderIterative(bst.getRoot());
				System.out.print("\nPós-ordem: ");
				bst.postOrderIterative(bst.getRoot());
				System.out.println();
			}
			case 7 -> {
				if (bst.getRoot() == null) {
					System.out.println("A árvore está vazia.");
				} else {
					mostra("Menor", bst.smallerValue());
					mostra("Maior", bst.biggerValue());
				}
			}
			case 8 -> TreePrinter.print(bst.getRoot());
			case 9 -> {
				bst = new BinarySearchTree();
				for (int id : FIGURA_1) {
					bst.insert(new Node(id, new Element(id, "Elemento " + id)));
				}
				TreePrinter.print(bst.getRoot());
			}
			}
		} while (opc != 0);
	}

	private static Node criaNo() {
		int id = leInteiro("Id: ");
		System.out.print("Nome: ");
		return new Node(id, new Element(id, sc.next()));
	}

	private static void avisa(BinarySearchTree bst, boolean inseriu) {
		if (inseriu) {
			TreePrinter.print(bst.getRoot());
		} else {
			System.out.println("Já existe um nó com esse id.");
		}
	}

	private static void mostra(String acao, Node node) {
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
