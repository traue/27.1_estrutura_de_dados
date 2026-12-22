package ed.tad;

import java.util.Stack;

/**
 * Árvore binária de busca: ids menores à esquerda, maiores à direita, sem
 * repetição.
 */
public class BinarySearchTree {

	private Node root;
	private int qty;

	public Node getRoot() {
		return root;
	}

	public int getQty() {
		return qty;
	}

	// ---- inserção ----

	/** Inserção não recursiva. Devolve false se o id já existe. */
	public boolean insert(Node node) {
		if (root == null) {
			root = node;
			qty++;
			return true;
		}
		Node cursor = root;
		while (true) {
			if (node.getId() == cursor.getId()) {
				return false; // já existe
			}
			if (node.getId() < cursor.getId()) {
				if (cursor.getLeft() == null) {
					cursor.setLeft(node);
					qty++;
					return true;
				}
				cursor = cursor.getLeft();
			} else {
				if (cursor.getRight() == null) {
					cursor.setRight(node);
					qty++;
					return true;
				}
				cursor = cursor.getRight();
			}
		}
	}

	/** A mesma inserção, com recursão. */
	public boolean insertRecursive(Node node) {
		if (root == null) {
			root = node;
			qty++;
			return true;
		}
		return insert(root, node);
	}

	private boolean insert(Node branch, Node node) {
		if (node.getId() == branch.getId()) {
			return false;
		}
		if (node.getId() < branch.getId()) {
			if (branch.getLeft() != null) {
				return insert(branch.getLeft(), node);
			}
			branch.setLeft(node);
		} else {
			if (branch.getRight() != null) {
				return insert(branch.getRight(), node);
			}
			branch.setRight(node);
		}
		qty++;
		return true;
	}

	// ---- busca ----

	/**
	 * Devolve o pai em [0] e o nó em [1]. O nó é null se o id não está na árvore, e
	 * o pai é null se o nó é a raiz.
	 */
	public Node[] findNodeById(int id) {
		Node[] node = new Node[2];
		node[1] = root;
		while (true) {
			if (node[1] == null || node[1].getId() == id) {
				return node;
			}
			node[0] = node[1]; // o nó analisado passa à condição de pai
			if (id < node[0].getId()) {
				node[1] = node[0].getLeft();
			} else {
				node[1] = node[0].getRight();
			}
		}
	}

	public Node smallerValue() {
		Node cursor = root;
		while (cursor != null && cursor.getLeft() != null) {
			cursor = cursor.getLeft();
		}
		return cursor;
	}

	public Node biggerValue() {
		Node cursor = root;
		while (cursor != null && cursor.getRight() != null) {
			cursor = cursor.getRight();
		}
		return cursor;
	}

	/** Quantidade de níveis a partir de um nó. Na raiz, é o pior caso de uma busca. */
	public int levels(Node node) {
		if (node == null) {
			return 0;
		}
		return 1 + Math.max(levels(node.getLeft()), levels(node.getRight()));
	}

	// ---- remoção ----

	/**
	 * Remove e devolve o nó, ou null se o id não está na árvore. Os nomes seguem a
	 * apostila: E é o nó excluído, pE é o pai dele, S é o substituto (sucessor ou
	 * predecessor) e pS é o pai do substituto.
	 */
	public Node remove(int id) {
		Node[] search = findNodeById(id);
		Node pE = search[0];
		Node e = search[1];
		if (e == null) {
			return null;
		}
		Node left = e.getLeft();
		Node right = e.getRight();

		if (left == null || right == null) {
			// casos 1 e 2: o único filho, ou null, fica no lugar de E
			relink(pE, e, left != null ? left : right);

		} else if (pE != null && e == pE.getLeft()) {
			// caso 3, E é filho esquerdo: S é o menor da subárvore direita
			Node pS = e;
			Node s = right;
			while (s.getLeft() != null) {
				pS = s;
				s = s.getLeft();
			}
			pE.setLeft(s);
			s.setLeft(left);
			if (pS != e) {
				pS.setLeft(s.getRight()); // S pode ter um filho direito
				s.setRight(right);
			}

		} else {
			// caso 3, E é filho direito, e caso 4, E é a raiz: S é o maior da esquerda
			Node pS = e;
			Node s = left;
			while (s.getRight() != null) {
				pS = s;
				s = s.getRight();
			}
			relink(pE, e, s);
			s.setRight(right);
			if (pS != e) {
				pS.setRight(s.getLeft()); // S pode ter um filho esquerdo
				s.setLeft(left);
			}
		}

		// o nó removido sai sem apontar para a árvore
		e.setLeft(null);
		e.setRight(null);
		qty--;
		return e;
	}

	// o pai passa a apontar para child no lugar de node; sem pai, node era a raiz
	private void relink(Node parent, Node node, Node child) {
		if (parent == null) {
			root = child;
		} else if (node == parent.getLeft()) {
			parent.setLeft(child);
		} else {
			parent.setRight(child);
		}
	}

	// ---- percursos recursivos ----

	/** Raiz, esquerda, direita. */
	public void preOrderRecursive(Node node) {
		if (node != null) {
			visit(node);
			preOrderRecursive(node.getLeft());
			preOrderRecursive(node.getRight());
		}
	}

	/** Esquerda, raiz, direita: os ids saem em ordem crescente. */
	public void inOrderRecursive(Node node) {
		if (node != null) {
			inOrderRecursive(node.getLeft());
			visit(node);
			inOrderRecursive(node.getRight());
		}
	}

	/** Esquerda, direita, raiz. */
	public void postOrderRecursive(Node node) {
		if (node != null) {
			postOrderRecursive(node.getLeft());
			postOrderRecursive(node.getRight());
			visit(node);
		}
	}

	// ---- percursos iterativos: uma pilha faz o papel da recursão ----

	public void preOrderIterative(Node node) {
		Stack<Node> stack = new Stack<>();
		if (node != null) {
			stack.push(node);
		}
		while (!stack.empty()) {
			Node cursor = stack.pop();
			visit(cursor);
			// o direito entra antes, para o esquerdo sair primeiro
			if (cursor.getRight() != null) {
				stack.push(cursor.getRight());
			}
			if (cursor.getLeft() != null) {
				stack.push(cursor.getLeft());
			}
		}
	}

	public void inOrderIterative(Node node) {
		Stack<Node> stack = new Stack<>();
		Node cursor = node;
		while (cursor != null || !stack.empty()) {
			// desce pela esquerda, guardando o caminho
			while (cursor != null) {
				stack.push(cursor);
				cursor = cursor.getLeft();
			}
			cursor = stack.pop();
			visit(cursor);
			cursor = cursor.getRight();
		}
	}

	public void postOrderIterative(Node node) {
		Stack<Node> stack = new Stack<>();
		Node cursor = node;
		Node last = null; // último visitado
		while (cursor != null || !stack.empty()) {
			while (cursor != null) {
				stack.push(cursor);
				cursor = cursor.getLeft();
			}
			Node top = stack.peek();
			if (top.getRight() != null && top.getRight() != last) {
				cursor = top.getRight(); // antes da raiz, falta o ramo direito
			} else {
				visit(top);
				last = stack.pop();
			}
		}
	}

	private void visit(Node node) {
		System.out.print(node.getId() + " ");
	}
}
