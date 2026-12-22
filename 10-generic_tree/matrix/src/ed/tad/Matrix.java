package ed.tad;

import java.util.ArrayList;
import java.util.List;

/**
 * Árvore genérica em um vetor bidimensional: cada linha tem um pai e um filho. A
 * raiz não é guardada em separado. Ela é o pai que não aparece como filho.
 */
public class Matrix {

	// as duas colunas da tabela; a linha i é (parents[i], children[i])
	private final List<String> parents = new ArrayList<>();
	private final List<String> children = new ArrayList<>();

	/** Percorre a coluna pai até achar quem não aparece como filho. */
	public String findRoot() {
		for (String parent : parents) {
			if (!children.contains(parent)) {
				return parent;
			}
		}
		return null; // tabela vazia
	}

	/** Linha em que o nó aparece como filho, ou -1. A raiz não aparece em nenhuma. */
	public int find(String node) {
		for (int i = 0; i < children.size(); i++) {
			if (children.get(i).equals(node)) {
				return i;
			}
		}
		return -1;
	}

	public boolean contains(String node) {
		return find(node) >= 0 || node.equals(findRoot());
	}

	/**
	 * Acrescenta uma linha. Com a tabela vazia, o pai informado passa a ser a raiz.
	 * Devolve false se o pai não existe ou se o filho já está na árvore.
	 */
	public boolean insert(String parent, String child) {
		if (parent.equals(child) || contains(child)) {
			return false;
		}
		if (!parents.isEmpty() && !contains(parent)) {
			return false;
		}
		parents.add(parent);
		children.add(child);
		return true;
	}

	/** Remove o nó e tudo o que está abaixo dele. A raiz não pode ser removida. */
	public boolean remove(String node) {
		int i = find(node);
		if (i < 0) {
			return false;
		}
		parents.remove(i);
		children.remove(i);
		for (String child : childrenOf(node)) {
			remove(child);
		}
		return true;
	}

	/** Troca o pai de um nó, que leva junto tudo o que está abaixo dele. */
	public boolean move(String node, String newParent) {
		int i = find(node);
		if (i < 0 || !contains(newParent)) {
			return false;
		}
		// o novo pai não pode ser o próprio nó nem estar abaixo dele
		for (String p = newParent; p != null; p = parentOf(p)) {
			if (p.equals(node)) {
				return false;
			}
		}
		parents.set(i, newParent);
		return true;
	}

	public List<String> childrenOf(String node) {
		List<String> found = new ArrayList<>();
		for (int i = 0; i < parents.size(); i++) {
			if (parents.get(i).equals(node)) {
				found.add(children.get(i));
			}
		}
		return found;
	}

	/** Pai do nó, ou null se ele é a raiz ou não está na árvore. */
	public String parentOf(String node) {
		int i = find(node);
		return i < 0 ? null : parents.get(i);
	}

	/** Quantos níveis o nó está abaixo da raiz, ou -1 se ele não está na árvore. */
	public int depth(String node) {
		if (!contains(node)) {
			return -1;
		}
		int depth = 0;
		for (String p = parentOf(node); p != null; p = parentOf(p)) {
			depth++;
		}
		return depth;
	}

	/** Quantos níveis existem abaixo do nó. Avança um nível de cada vez. */
	public int subtreeDepth(String node) {
		int depth = 0;
		List<String> level = childrenOf(node);
		while (!level.isEmpty()) {
			depth++;
			List<String> next = new ArrayList<>();
			for (String child : level) {
				next.addAll(childrenOf(child));
			}
			level = next;
		}
		return depth;
	}

	/**
	 * Monta uma lista ligada na ordem de impressão, em que cada nó tem o seu nível.
	 * A cada volta, põe os filhos dos nós de um nível logo depois do pai deles.
	 */
	public Node toList() {
		if (parents.isEmpty()) {
			return null;
		}
		Node head = new Node(findRoot(), 0);
		int level = 0;
		boolean found = true;
		while (found) {
			found = false;
			for (Node n = head; n != null; n = n.next) {
				if (n.level == level && insertChildrenAfter(n)) {
					found = true;
				}
			}
			level++;
		}
		return head;
	}

	private boolean insertChildrenAfter(Node n) {
		Node last = n;
		for (String child : childrenOf(n.nodeId)) {
			Node c = new Node(child, n.level + 1);
			c.next = last.next;
			last.next = c;
			last = c;
		}
		return last != n;
	}

	/** Imprime a árvore inteira, com um recuo por nível. */
	public void print() {
		print(findRoot());
	}

	/** Imprime só a subárvore de um nó. */
	public void print(String node) {
		Node n = toList();
		while (n != null && !n.nodeId.equals(node)) {
			n = n.next;
		}
		if (n == null) {
			return;
		}
		int first = n.level;
		do {
			System.out.println("    ".repeat(n.level - first) + n.nodeId);
			n = n.next;
		} while (n != null && n.level > first);
	}

	/** Imprime as duas colunas. */
	public void printTable() {
		for (int i = 0; i < parents.size(); i++) {
			System.out.printf("%-12s %s%n", parents.get(i), children.get(i));
		}
	}
}
