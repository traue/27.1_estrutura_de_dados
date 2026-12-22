package ed.view;

import java.util.Scanner;

import ed.tad.Matrix;

public class Principal {

	private static final String[][] EXEMPLO = {
			{ "Raiz", "Filho 1" }, { "Raiz", "Filho 2" }, { "Raiz", "Filho 3" },
			{ "Filho 1", "Filho 1.1" }, { "Filho 1", "Filho 1.2" }, { "Filho 2", "Filho 2.1" },
			{ "Filho 3", "Filho 3.1" }, { "Filho 3", "Filho 3.2" } };

	private static final Scanner sc = new Scanner(System.in);

	public static void main(String[] args) {
		Matrix tree = new Matrix();
		String opc;
		do {
			System.out.println("""

					ÁRVORE GENÉRICA em vetor bidimensional
					[1] - Inserir (pai, filho)
					[2] - Remover um nó e os que estão abaixo dele
					[3] - Mover um nó para outro pai
					[4] - Informações de um nó
					[5] - Imprimir a árvore
					[6] - Imprimir uma subárvore
					[7] - Imprimir a tabela
					[8] - Começar com a tabela da apostila
					[0] - Encerrar""");
			opc = le("Opção: ");

			switch (opc) {
			case "1" -> avisa(tree, tree.insert(le("Pai: "), le("Filho: ")),
					"O pai precisa existir, e o filho não pode estar na árvore.");
			case "2" -> avisa(tree, tree.remove(le("Nó: ")), "Esse nó não está na árvore ou é a raiz.");
			case "3" -> avisa(tree, tree.move(le("Nó: "), le("Novo pai: ")),
					"Os dois nós precisam existir, e o novo pai não pode estar abaixo do nó movido.");
			case "4" -> informa(tree, le("Nó: "));
			case "5" -> tree.print();
			case "6" -> {
				String node = le("Nó: ");
				if (tree.contains(node)) {
					tree.print(node);
				} else {
					System.out.println("Esse nó não está na árvore.");
				}
			}
			case "7" -> tree.printTable();
			case "8" -> {
				tree = new Matrix();
				for (String[] linha : EXEMPLO) {
					tree.insert(linha[0], linha[1]);
				}
				tree.print();
			}
			}
		} while (!opc.equals("0"));
	}

	private static void informa(Matrix tree, String node) {
		if (!tree.contains(node)) {
			System.out.println("Esse nó não está na árvore.");
			return;
		}
		System.out.println("Raiz da árvore: " + tree.findRoot());
		System.out.println("Pai: " + (tree.parentOf(node) == null ? "nenhum" : tree.parentOf(node)));
		System.out.println("Filhos: " + tree.childrenOf(node));
		System.out.println("Níveis até a raiz: " + tree.depth(node));
		System.out.println("Níveis abaixo dele: " + tree.subtreeDepth(node));
	}

	private static void avisa(Matrix tree, boolean fez, String motivo) {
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
