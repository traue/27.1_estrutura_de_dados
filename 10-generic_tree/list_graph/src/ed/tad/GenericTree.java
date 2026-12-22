package ed.tad;

import java.util.ArrayList;
import java.util.List;

/**
 * Árvore genérica como um grafo de listas. O pai aponta só para o primeiro filho,
 * e os outros são alcançados de irmão em irmão. O ponteiro para o pai permite
 * voltar em direção à raiz.
 */
public class GenericTree {

	private final Node root;

	public GenericTree(Node root) {
		this.root = root;
	}

	public Node getRoot() {
		return root;
	}

	public Node findNode(String nodeId) {
		return find(root, nodeId);
	}

	// procura no nó, abaixo dele e nos irmãos seguintes
	private Node find(Node node, String nodeId) {
		while (node != null) {
			if (node.getNodeId().equals(nodeId)) {
				return node;
			}
			Node found = find(node.child, nodeId);
			if (found != null) {
				return found;
			}
			node = node.sibling;
		}
		return null;
	}

	/**
	 * O novo nó entra depois do último filho. Devolve false se o pai não existe ou
	 * se o id é repetido.
	 */
	public boolean insert(String parentId, Node node) {
		Node parent = findNode(parentId);
		if (parent == null || findNode(node.getNodeId()) != null) {
			return false;
		}
		link(parent, node);
		return true;
	}

	private void link(Node parent, Node node) {
		node.parent = parent;
		if (parent.child == null) {
			parent.child = node;
			return;
		}
		Node cursor = parent.child;
		while (cursor.sibling != null) {
			cursor = cursor.sibling;
		}
		cursor.sibling = node;
	}

	/** Remove o nó e tudo o que está abaixo dele. A raiz não pode ser removida. */
	public boolean remove(String nodeId) {
		Node node = findNode(nodeId);
		if (node == null || node == root) {
			return false;
		}
		Node parent = node.parent;
		if (parent.child == node) {
			parent.child = node.sibling; // era o primeiro filho
		} else {
			Node cursor = parent.child;
			while (cursor.sibling != node) {
				cursor = cursor.sibling;
			}
			cursor.sibling = node.sibling;
		}
		node.sibling = null;
		node.parent = null;
		return true;
	}

	/** Leva o nó, com tudo o que está abaixo dele, para outro pai. */
	public boolean move(String nodeId, String parentId) {
		Node node = findNode(nodeId);
		Node parent = findNode(parentId);
		if (node == null || parent == null) {
			return false;
		}
		// o novo pai não pode ser o próprio nó nem estar abaixo dele
		for (Node cursor = parent; cursor != null; cursor = cursor.parent) {
			if (cursor == node) {
				return false;
			}
		}
		remove(nodeId);
		link(parent, node);
		return true;
	}

	public List<Node> children(Node node) {
		List<Node> found = new ArrayList<>();
		Node cursor = node.child;
		while (cursor != null) {
			found.add(cursor);
			cursor = cursor.sibling;
		}
		return found;
	}

	/** Quantos níveis o nó está abaixo da raiz. */
	public int depth(Node node) {
		int depth = 0;
		while (node.parent != null) {
			node = node.parent;
			depth++;
		}
		return depth;
	}

	/** Quantos níveis existem abaixo do nó. */
	public int subtreeDepth(Node node) {
		int deepest = 0;
		for (Node child : children(node)) {
			deepest = Math.max(deepest, 1 + subtreeDepth(child));
		}
		return deepest;
	}

	/** Imprime a árvore inteira, com um recuo por nível. */
	public void print() {
		print(root, 0);
	}

	/** Imprime a subárvore de um nó, a partir de um recuo. */
	public void print(Node node, int level) {
		System.out.println("    ".repeat(level) + node);
		Node cursor = node.child;
		while (cursor != null) {
			print(cursor, level + 1);
			cursor = cursor.sibling;
		}
	}
}
