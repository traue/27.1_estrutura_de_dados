package ed.view;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ed.tad.AvlNode;

/**
 * Desenha a árvore no console, um nível por linha, com o fator de balanço de cada
 * nó entre parênteses. A coluna de um nó é a posição dele no percurso em ordem.
 */
public class TreePrinter {

	public static void print(AvlNode root) {
		if (root == null) {
			System.out.println("(árvore vazia)");
			return;
		}
		Map<AvlNode, Integer> column = new HashMap<>();
		number(root, column, width(root));

		List<AvlNode> level = List.of(root);
		while (!level.isEmpty()) {
			StringBuilder line = new StringBuilder();
			List<AvlNode> next = new ArrayList<>();
			for (AvlNode node : level) {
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

	private static String label(AvlNode node) {
		int balance = node.getBalance();
		return node.getNodeId() + (balance == 0 ? "(0)" : String.format("(%+d)", balance));
	}

	// largura de cada coluna: o maior texto e mais dois espaços
	private static int width(AvlNode node) {
		if (node == null) {
			return 0;
		}
		int children = Math.max(width(node.getLeft()), width(node.getRight()));
		return Math.max(children, label(node).length() + 2);
	}

	private static void number(AvlNode node, Map<AvlNode, Integer> column, int width) {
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
