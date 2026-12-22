package ed.tad;

import java.util.ArrayList;
import java.util.List;

/**
 * Árvore genérica em uma lista encadeada, na ordem em que seria impressa. Não há
 * ponteiros para pai ou filhos: a hierarquia está no nível de cada nó. Tudo o que
 * vem depois de um nó com nível maior que o dele está abaixo dele.
 */
public class GenericTree {

	private final Node root;
	private int qty;

	public GenericTree(Node root) {
		this.root = root;
		this.qty = 1;
	}

	public Node getRoot() {
		return root;
	}

	public int getQty() {
		return qty;
	}

	public Node findNode(String nodeId) {
		Node cursor = root;
		while (cursor != null) {
			if (cursor.getNodeId().equals(nodeId)) {
				return cursor;
			}
			cursor = cursor.next;
		}
		return null;
	}

	/**
	 * O novo nó entra logo depois do pai, antes dos outros filhos. Devolve false se o
	 * pai não existe ou se o id é repetido.
	 */
	public boolean insert(String parentId, Node node) {
		Node parent = findNode(parentId);
		if (parent == null || findNode(node.getNodeId()) != null) {
			return false;
		}
		node.level = parent.level + 1;
		node.next = parent.next;
		parent.next = node;
		qty++;
		return true;
	}

	/** Remove o nó e tudo o que está abaixo dele. A raiz não pode ser removida. */
	public boolean remove(String nodeId) {
		Node before = previous(nodeId);
		if (before == null) {
			return false;
		}
		Node node = before.next;
		Node end = node;
		do {
			end = end.next;
			qty--;
		} while (end != null && end.level > node.level);
		before.next = end;
		return true;
	}

	/** Leva o nó, com tudo o que está abaixo dele, para outro pai. */
	public boolean move(String nodeId, String parentId) {
		Node before = previous(nodeId);
		Node parent = findNode(parentId);
		if (before == null || parent == null) {
			return false;
		}
		Node node = before.next;
		Node last = lastBelow(node);
		// o novo pai não pode ser o próprio nó nem estar abaixo dele
		for (Node cursor = node; cursor != last.next; cursor = cursor.next) {
			if (cursor == parent) {
				return false;
			}
		}
		before.next = last.next; // solta o trecho inteiro
		last.next = null;

		int diff = parent.level + 1 - node.level;
		for (Node cursor = node; cursor != null; cursor = cursor.next) {
			cursor.level += diff;
		}
		last.next = parent.next;
		parent.next = node;
		return true;
	}

	// nó que vem antes na lista, ou null se o id é o da raiz ou não existe
	private Node previous(String nodeId) {
		Node cursor = root;
		while (cursor.next != null) {
			if (cursor.next.getNodeId().equals(nodeId)) {
				return cursor;
			}
			cursor = cursor.next;
		}
		return null;
	}

	// último nó da subárvore, que é o próprio nó se ele não tem filhos
	private Node lastBelow(Node node) {
		Node last = node;
		while (last.next != null && last.next.level > node.level) {
			last = last.next;
		}
		return last;
	}

	public List<Node> children(Node node) {
		List<Node> found = new ArrayList<>();
		Node cursor = node.next;
		while (cursor != null && cursor.level > node.level) {
			if (cursor.level == node.level + 1) {
				found.add(cursor); // os de nível maior são netos, bisnetos...
			}
			cursor = cursor.next;
		}
		return found;
	}

	/** O pai é o último nó, antes deste, que está um nível acima. */
	public Node parent(Node node) {
		Node parent = null;
		for (Node cursor = root; cursor != node; cursor = cursor.next) {
			if (cursor.level == node.level - 1) {
				parent = cursor;
			}
		}
		return parent;
	}

	/** Quantos níveis existem abaixo do nó. */
	public int subtreeDepth(Node node) {
		int deepest = node.level;
		Node cursor = node.next;
		while (cursor != null && cursor.level > node.level) {
			deepest = Math.max(deepest, cursor.level);
			cursor = cursor.next;
		}
		return deepest - node.level;
	}

	/** Imprime a árvore inteira, com um recuo por nível. */
	public void print() {
		print(root);
	}

	/** Imprime só a subárvore de um nó. */
	public void print(Node node) {
		Node cursor = node;
		do {
			System.out.println("    ".repeat(cursor.level - node.level) + cursor);
			cursor = cursor.next;
		} while (cursor != null && cursor.level > node.level);
	}
}
