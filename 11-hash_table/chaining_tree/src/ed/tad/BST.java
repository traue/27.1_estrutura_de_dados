package ed.tad;

import java.util.ArrayList;
import java.util.List;

/** Árvore binária de busca de uma posição da tabela. */
class BST {

	private static class Node {
		Element element;
		Node left;
		Node right;

		Node(Element element) {
			this.element = element;
		}
	}

	private Node root;

	boolean isEmpty() {
		return root == null;
	}

	/** Devolve false se já existe um elemento com o mesmo valor. */
	boolean insert(Element e) {
		if (root == null) {
			root = new Node(e);
			return true;
		}
		Node cursor = root;
		while (true) {
			if (e.getValue() == cursor.element.getValue()) {
				return false;
			}
			if (e.getValue() < cursor.element.getValue()) {
				if (cursor.left == null) {
					cursor.left = new Node(e);
					return true;
				}
				cursor = cursor.left;
			} else {
				if (cursor.right == null) {
					cursor.right = new Node(e);
					return true;
				}
				cursor = cursor.right;
			}
		}
	}

	Element find(int value) {
		Node cursor = root;
		while (cursor != null && cursor.element.getValue() != value) {
			cursor = value < cursor.element.getValue() ? cursor.left : cursor.right;
		}
		return cursor == null ? null : cursor.element;
	}

	/** Remove e devolve o elemento, ou null se ele não está na árvore. */
	Element remove(int value) {
		Node parent = null;
		Node node = root;
		while (node != null && node.element.getValue() != value) {
			parent = node;
			node = value < node.element.getValue() ? node.left : node.right;
		}
		if (node == null) {
			return null;
		}
		Element removed = node.element;
		if (node.left != null && node.right != null) {
			// dois filhos: copia o maior da esquerda para cá e remove o nó em que ele estava
			Node bigger = node.left;
			parent = node;
			while (bigger.right != null) {
				parent = bigger;
				bigger = bigger.right;
			}
			node.element = bigger.element;
			node = bigger;
		}
		// agora o nó tem no máximo um filho, que fica no lugar dele
		Node child = node.left != null ? node.left : node.right;
		if (parent == null) {
			root = child;
		} else if (node == parent.left) {
			parent.left = child;
		} else {
			parent.right = child;
		}
		return removed;
	}

	/** Elementos em pré-ordem: inseridos nessa ordem, formariam a mesma árvore. */
	List<Element> elements() {
		List<Element> list = new ArrayList<>();
		preOrder(root, list);
		return list;
	}

	private void preOrder(Node node, List<Element> list) {
		if (node != null) {
			list.add(node.element);
			preOrder(node.left, list);
			preOrder(node.right, list);
		}
	}

	/** Escreve a árvore como 26 (18, 34), com um traço no lugar do filho que falta. */
	@Override
	public String toString() {
		return text(root);
	}

	private String text(Node node) {
		if (node == null) {
			return "-";
		}
		String s = String.valueOf(node.element.getValue());
		if (node.left == null && node.right == null) {
			return s;
		}
		return s + " (" + text(node.left) + ", " + text(node.right) + ")";
	}
}
