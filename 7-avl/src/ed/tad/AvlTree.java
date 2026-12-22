package ed.tad;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * Árvore binária de busca que se mantém balanceada. Depois de cada inserção ou
 * remoção, o caminho até a raiz é conferido e os nós com fator de balanço 2 ou -2
 * são corrigidos com rotações.
 */
public class AvlTree {

	private AvlNode root;
	private int qty;
	private final List<String> rotations = new ArrayList<>();

	public AvlNode getRoot() {
		return root;
	}

	public int getQty() {
		return qty;
	}

	/** Rotações feitas na última inserção ou remoção. */
	public List<String> getRotations() {
		return rotations;
	}

	public void emptyTree() {
		root = null;
		qty = 0;
	}

	// ---- inserção ----

	/** Devolve false se o id já existe. */
	public boolean insert(AvlNode node) {
		rotations.clear();
		if (root == null) {
			root = node;
			qty++;
			return true;
		}
		Stack<AvlNode> stack = new Stack<>(); // caminho da raiz até o pai do novo nó
		AvlNode cursor = root;
		while (true) {
			stack.push(cursor);
			if (node.getNodeId() == cursor.getNodeId()) {
				return false; // já existe
			}
			if (node.getNodeId() < cursor.getNodeId()) {
				if (cursor.getLeft() == null) {
					cursor.setLeft(node);
					break;
				}
				cursor = cursor.getLeft();
			} else {
				if (cursor.getRight() == null) {
					cursor.setRight(node);
					break;
				}
				cursor = cursor.getRight();
			}
		}
		qty++;
		checkBalance(stack);
		return true;
	}

	// ---- remoção ----

	/**
	 * Remove e devolve o nó, ou null se o id não está na árvore. Os nomes são os da
	 * árvore binária de busca: E é o nó excluído, S é o substituto, pE e pS são os
	 * pais deles.
	 */
	public AvlNode deleteNodeById(int id) {
		rotations.clear();
		Stack<AvlNode> stack = getStackPath(id);
		AvlNode e = stack.pop();
		if (e == null) {
			return null;
		}
		AvlNode pE = stack.empty() ? null : stack.peek();
		AvlNode left = e.getLeft();
		AvlNode right = e.getRight();

		if (left == null || right == null) {
			// nenhum filho ou um só, que fica no lugar de E
			relink(pE, e, left != null ? left : right);
			checkBalance(stack);
		} else {
			AvlNode pS = e;
			AvlNode s;
			if (pE != null && e == pE.getLeft()) {
				// E é filho esquerdo: S é o menor da subárvore direita
				s = right;
				while (s.getLeft() != null) {
					pS = s;
					s = s.getLeft();
				}
				pE.setLeft(s);
				s.setLeft(left);
				if (pS != e) {
					pS.setLeft(s.getRight());
					s.setRight(right);
				}
			} else {
				// E é filho direito ou a raiz: S é o maior da subárvore esquerda
				s = left;
				while (s.getRight() != null) {
					pS = s;
					s = s.getRight();
				}
				relink(pE, e, s);
				s.setRight(right);
				if (pS != e) {
					pS.setRight(s.getLeft());
					s.setLeft(left);
				}
			}
			// as profundidades mudaram a partir do lugar de onde S saiu
			AvlNode deepest = (pS == e) ? s : pS;
			checkBalance(getStackPath(deepest.getNodeId()));
		}

		// o nó removido sai sem apontar para a árvore
		e.setLeft(null);
		e.setRight(null);
		e.setLeftDepth(0);
		e.setRightDepth(0);
		qty--;
		return e;
	}

	// ---- balanceamento ----

	/**
	 * Desempilha o caminho até a raiz. Em cada nó, recalcula as profundidades e, se o
	 * balanço passou de 1 ou de -1, faz a rotação. Na inserção, a primeira rotação já
	 * resolve tudo. Na remoção pode ser preciso corrigir mais de um nó.
	 */
	private void checkBalance(Stack<AvlNode> stack) {
		while (!stack.empty()) {
			AvlNode node = stack.pop();
			AvlNode parent = stack.empty() ? null : stack.peek();
			node.setLeftDepth(depth(node.getLeft()));
			node.setRightDepth(depth(node.getRight()));

			if (node.getBalance() > 1) {
				String type = "simples";
				if (node.getRight().getBalance() < 0) {
					// sinais opostos: há um "joelho" e a rotação é dupla
					type = "dupla";
					rightSimpleRotation(node, node.getRight());
				}
				leftSimpleRotation(parent, node);
				rotations.add("rotação " + type + " à esquerda no nó " + node.getNodeId());
			} else if (node.getBalance() < -1) {
				String type = "simples";
				if (node.getLeft().getBalance() > 0) {
					type = "dupla";
					leftSimpleRotation(node, node.getLeft());
				}
				rightSimpleRotation(parent, node);
				rotations.add("rotação " + type + " à direita no nó " + node.getNodeId());
			}
		}
	}

	// o filho da direita sobe e o nó passa a ser o filho esquerdo dele
	private void leftSimpleRotation(AvlNode parent, AvlNode node) {
		AvlNode child = node.getRight();
		node.setRight(child.getLeft());
		child.setLeft(node);
		relink(parent, node, child);
		node.setRightDepth(depth(node.getRight()));
		child.setLeftDepth(depth(node));
	}

	// o filho da esquerda sobe e o nó passa a ser o filho direito dele
	private void rightSimpleRotation(AvlNode parent, AvlNode node) {
		AvlNode child = node.getLeft();
		node.setLeft(child.getRight());
		child.setRight(node);
		relink(parent, node, child);
		node.setLeftDepth(depth(node.getLeft()));
		child.setRightDepth(depth(node));
	}

	// profundidade que um filho acrescenta ao pai
	private int depth(AvlNode node) {
		return node == null ? 0 : node.maxDepth() + 1;
	}

	// o pai passa a apontar para child no lugar de node; sem pai, node era a raiz
	private void relink(AvlNode parent, AvlNode node, AvlNode child) {
		if (parent == null) {
			root = child;
		} else if (node == parent.getLeft()) {
			parent.setLeft(child);
		} else {
			parent.setRight(child);
		}
	}

	// caminho da raiz até o nó, que fica no topo; se o id não existe, o topo é null
	private Stack<AvlNode> getStackPath(int id) {
		Stack<AvlNode> stack = new Stack<>();
		AvlNode cursor = root;
		stack.push(cursor);
		while (cursor != null && cursor.getNodeId() != id) {
			cursor = id < cursor.getNodeId() ? cursor.getLeft() : cursor.getRight();
			stack.push(cursor);
		}
		return stack;
	}

	// ---- busca ----

	/** Devolve o pai em [0] e o nó em [1], que é null se o id não está na árvore. */
	public AvlNode[] findNodeById(int id) {
		AvlNode[] node = new AvlNode[2];
		node[1] = root;
		while (true) {
			if (node[1] == null || node[1].getNodeId() == id) {
				return node;
			}
			node[0] = node[1];
			if (id < node[0].getNodeId()) {
				node[1] = node[0].getLeft();
			} else {
				node[1] = node[0].getRight();
			}
		}
	}

	public AvlNode smallerValue() {
		AvlNode cursor = root;
		while (cursor != null && cursor.getLeft() != null) {
			cursor = cursor.getLeft();
		}
		return cursor;
	}

	public AvlNode biggerValue() {
		AvlNode cursor = root;
		while (cursor != null && cursor.getRight() != null) {
			cursor = cursor.getRight();
		}
		return cursor;
	}

	/** Quantidade de níveis da árvore, que é o pior caso de uma busca. */
	public int levels() {
		return depth(root);
	}

	// ---- percursos (as versões iterativas estão na pasta 6-bst) ----

	public void preOrderRecursive(AvlNode node) {
		if (node != null) {
			System.out.print(node.getNodeId() + " ");
			preOrderRecursive(node.getLeft());
			preOrderRecursive(node.getRight());
		}
	}

	public void inOrderRecursive(AvlNode node) {
		if (node != null) {
			inOrderRecursive(node.getLeft());
			System.out.print(node.getNodeId() + " ");
			inOrderRecursive(node.getRight());
		}
	}

	public void postOrderRecursive(AvlNode node) {
		if (node != null) {
			postOrderRecursive(node.getLeft());
			postOrderRecursive(node.getRight());
			System.out.print(node.getNodeId() + " ");
		}
	}
}
