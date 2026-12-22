package ed.view;

import java.util.Scanner;

import ed.tad.GenericTree;
import ed.tad.Node;

public class Principal {

	// cada filho entra antes dos irmãos: por isso o exemplo está de trás para a frente
	private static final String[][] EXEMPLO = {
			{ "Raiz", "3" }, { "3", "3.2" }, { "3", "3.1" }, { "Raiz", "2" }, { "2", "2.1" },
			{ "Raiz", "1" }, { "1", "1.2" }, { "1", "1.1" } };

	private static final Scanner sc = new Scanner(System.in);

	public static void main(String[] args) {
		System.out.println("A árvore começa pela raiz.");
		GenericTree tree = new GenericTree(criaNo());
		String opc;
		do {
			System.out.println("""

					ÁRVORE GENÉRICA em lista encadeada (nós: %d)
					[1] - Inserir nó
					[2] - Remover um nó e os que estão abaixo dele
					[3] - Mover um nó para outro pai
					[4] - Informações de um nó
					[5] - Imprimir a árvore
					[6] - Imprimir uma subárvore
					[7] - Começar com a árvore da apostila
					[0] - Encerrar""".formatted(tree.getQty()));
			opc = le("Opção: ");

			switch (opc) {
			case "1" -> avisa(tree, tree.insert(le("Id do pai: "), criaNo()),
					"O pai precisa existir, e o id não pode ser repetido.");
			case "2" -> avisa(tree, tree.remove(le("Id: ")), "Esse nó não está na árvore ou é a raiz.");
			case "3" -> avisa(tree, tree.move(le("Id: "), le("Id do novo pai: ")),
					"Os dois nós precisam existir, e o novo pai não pode estar abaixo do nó movido.");
			case "4" -> informa(tree, tree.findNode(le("Id: ")));
			case "5" -> tree.print();
			case "6" -> {
				Node node = tree.findNode(le("Id: "));
				if (node == null) {
					System.out.println("Esse nó não está na árvore.");
				} else {
					tree.print(node);
				}
			}
			case "7" -> {
				tree = new GenericTree(new Node("Raiz", "Raiz"));
				for (String[] linha : EXEMPLO) {
					tree.insert(linha[0], new Node(linha[1], "Filho " + linha[1]));
				}
				tree.print();
			}
			}
		} while (!opc.equals("0"));
	}

	private static Node criaNo() {
		return new Node(le("Id do nó: "), le("Nome do nó: "));
	}

	private static void informa(GenericTree tree, Node node) {
		if (node == null) {
			System.out.println("Esse nó não está na árvore.");
			return;
		}
		Node parent = tree.parent(node);
		System.out.println(node);
		System.out.println("Pai: " + (parent == null ? "nenhum" : parent.getNodeId()));
		System.out.print("Filhos: ");
		for (Node child : tree.children(node)) {
			System.out.print(child.getNodeId() + " ");
		}
		System.out.println("\nNíveis até a raiz: " + node.getLevel());
		System.out.println("Níveis abaixo dele: " + tree.subtreeDepth(node));
	}

	private static void avisa(GenericTree tree, boolean fez, String motivo) {
		if (fez) {
			tree.print();
		} else {
			System.out.println("Operação recusada. " + motivo);
		}
	}

	private static String le(String pergunta) {
		System.out.print(pergunta);
		return sc.nextLine().trim();
	}
}
