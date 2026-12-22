package ed.view;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ed.tad.Node;

/**
 * Desenha a árvore no console, um nível por linha. A coluna de um nó é a posição
 * dele no percurso em ordem, por isso os ids crescem da esquerda para a direita.
 */
public class TreePrinter {

	public static void print(Node root) {
		if (root == null) {
			System.out.println("(árvore vazia)");
			return;
		}
		Map<Node, Integer> column = new HashMap<>();
		number(root, column, width(root));

		List<Node> level = List.of(root);
		while (!level.isEmpty()) {
			StringBuilder line = new StringBuilder();
			List<Node> next = new ArrayList<>();
			for (Node node : level) {
				if (node.getLeft() != null) {
					fill(line, ' ', column.get(node.getLeft()) + 1);
					line.append('.');
					fill(line, '-', column.get(node));
					next.add(node.getLeft());
				}
				fill(line, ' ', column.get(node));
				line.append(label(node));
				if (node.getRight() != null) {
					fill(line, '-', column.get(node.getRight()));
					line.append('.');
					next.add(node.getRight());
				}
			}
			System.out.println(line);
			level = next;
		}
	}

	private static String label(Node node) {
		return String.valueOf(node.getId());
	}

	// largura de cada coluna: o maior texto e mais dois espaços
	private static int width(Node node) {
		if (node == null) {
			return 0;
		}
		int children = Math.max(width(node.getLeft()), width(node.getRight()));
		return Math.max(children, label(node).length() + 2);
	}

	private static void number(Node node, Map<Node, Integer> column, int width) {
		if (node != null) {
			number(node.getLeft(), column, width);
			column.put(node, column.size() * width);
			number(node.getRight(), column, width);
		}
	}

	private static void fill(StringBuilder line, char c, int until) {
		while (line.length() < until) {
			line.append(c);
		}
	}
}
