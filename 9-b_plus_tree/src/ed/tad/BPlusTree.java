package ed.tad;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * Árvore B+: os dados ficam só nas folhas, ligadas em uma lista, e as páginas de
 * cima têm apenas sinalizadores. Como na árvore B, a ordem é o máximo de filhos
 * de uma página, K = ordem - 1 é a lotação máxima e K / 2, a mínima.
 */
public class BPlusTree {

	private final int k; // máximo por página
	private final int min; // mínimo por página, exceto na raiz
	private Page root;
	private int qty;

	public BPlusTree(int order) {
		if (order < 3) {
			throw new IllegalArgumentException("A ordem mínima de uma árvore B+ é 3");
		}
		this.k = order - 1;
		this.min = k / 2;
	}

	public Page getRoot() {
		return root;
	}

	public int getQty() {
		return qty;
	}

	// ---- busca ----

	/** Elemento com a chave, ou null se não houver. A busca sempre vai até uma folha. */
	public Element find(int key) {
		Page leaf = leafOf(key);
		if (leaf == null || !leaf.hasKey(key)) {
			return null;
		}
		return leaf.elements.get(leaf.position(key));
	}

	/** Elementos com chave entre from e to, inclusive, lidos folha a folha. */
	public List<Element> range(int from, int to) {
		List<Element> found = new ArrayList<>();
		Page leaf = leafOf(from);
		while (leaf != null) {
			for (Element e : leaf.elements) {
				if (e.getValue() > to) {
					return found;
				}
				if (e.getValue() >= from) {
					found.add(e);
				}
			}
			leaf = leaf.next;
		}
		return found;
	}

	private Page leafOf(int key) {
		Page page = root;
		while (page != null && !page.isLeaf()) {
			page = page.childFor(key);
		}
		return page;
	}

	// caminho da raiz até a folha da chave
	private Stack<Page> pathTo(int key) {
		Stack<Page> path = new Stack<>();
		path.push(root);
		while (!path.peek().isLeaf()) {
			path.push(path.peek().childFor(key));
		}
		return path;
	}

	// ---- inserção ----

	/** Devolve false se já existe um elemento com a mesma chave. */
	public boolean insert(Element e) {
		if (root == null) {
			root = new Page();
		}
		int key = e.getValue();
		Stack<Page> path = pathTo(key);
		Page leaf = path.pop();
		if (leaf.hasKey(key)) {
			return false;
		}
		qty++;
		if (leaf.keys.size() < k) {
			leaf.addElement(e);
			return true;
		}
		// folha cheia: o critério é o da árvore B, mas o central continua na folha da direita
		int middle = k / 2;
		boolean odd = k % 2 == 1;
		if (!odd) {
			leaf.addElement(e);
		}
		int signal = leaf.keys.get(middle);
		Page right = leaf.splitLeaf(middle);
		if (odd) {
			Page side = key < signal ? leaf : right;
			side.addElement(e);
		}
		insertSignal(path, signal, right);
		return true;
	}

	// nas páginas de sinalizadores a inserção é igual à da árvore B
	private void insertSignal(Stack<Page> path, int key, Page right) {
		while (!path.empty()) {
			Page page = path.pop();
			if (page.keys.size() < k) {
				page.addSignal(key, right);
				return;
			}
			int middle = k / 2;
			boolean odd = k % 2 == 1;
			if (!odd) {
				page.addSignal(key, right);
			}
			int up = page.keys.get(middle);
			Page half = page.split(middle);
			if (odd) {
				Page side = key < up ? page : half;
				side.addSignal(key, right);
			}
			key = up;
			right = half;
		}
		// a raiz foi dividida: a árvore ganha um nível
		Page old = root;
		root = new Page();
		root.keys.add(key);
		root.children.add(old);
		root.children.add(right);
	}

	// ---- remoção ----

	/** Remove e devolve o elemento, ou null se a chave não está na árvore. */
	public Element remove(int key) {
		if (root == null) {
			return null;
		}
		Stack<Page> path = pathTo(key);
		Page leaf = path.pop();
		if (!leaf.hasKey(key)) {
			return null;
		}
		Element removed = leaf.removeElement(leaf.position(key));
		qty--;
		if (path.empty()) {
			// a única folha é também a raiz, e para ela não há mínimo
			if (leaf.keys.isEmpty()) {
				root = null;
			}
			return removed;
		}
		if (leaf.keys.size() < min) {
			leaf = fillLeaf(path.peek(), leaf);
		}
		// se o removido era o menor da folha, ainda pode haver um sinalizador com o valor dele
		for (Page page : path) {
			int i = page.keys.indexOf(key);
			if (i >= 0) {
				page.keys.set(i, leaf.keys.get(0));
			}
		}
		balance(path);
		return removed;
	}

	// completa uma folha abaixo do mínimo e devolve a folha em que os elementos dela ficaram
	private Page fillLeaf(Page father, Page leaf) {
		int j = father.children.indexOf(leaf);
		Page left = father.child(j - 1);
		Page right = father.child(j + 1);
		if (left != null && left.keys.size() > min) {
			leaf.addElement(left.removeElement(left.keys.size() - 1));
			father.keys.set(j - 1, leaf.keys.get(0));
			return leaf;
		}
		if (right != null && right.keys.size() > min) {
			leaf.addElement(right.removeElement(0));
			father.keys.set(j, right.keys.get(0));
			return leaf;
		}
		// junção: o sinalizador entre as duas folhas some, sem descer, porque era só uma cópia
		if (left == null) {
			left = leaf;
			leaf = right;
			j = j + 1;
		}
		left.joinLeaf(leaf);
		father.keys.remove(j - 1);
		father.children.remove(j);
		return left;
	}

	// nas páginas de sinalizadores a correção é igual à da árvore B
	private void balance(Stack<Page> path) {
		while (path.size() > 1) {
			Page page = path.pop();
			if (page.keys.size() >= min) {
				return;
			}
			Page father = path.peek();
			int j = father.children.indexOf(page);
			Page left = father.child(j - 1);
			Page right = father.child(j + 1);
			if (right != null && right.keys.size() > min) {
				rotateFromRight(father, page, right, j);
				return;
			}
			if (left != null && left.keys.size() > min) {
				rotateFromLeft(father, page, left, j - 1);
				return;
			}
			if (right != null) {
				merge(father, page, right, j);
			} else {
				merge(father, left, page, j - 1);
			}
		}
		// a raiz perdeu o único sinalizador: a árvore perde um nível
		if (root.keys.isEmpty()) {
			root = root.child(0);
		}
	}

	private void rotateFromRight(Page father, Page page, Page right, int i) {
		page.keys.add(father.keys.get(i));
		father.keys.set(i, right.keys.remove(0));
		page.children.add(right.children.remove(0));
	}

	private void rotateFromLeft(Page father, Page page, Page left, int i) {
		page.keys.add(0, father.keys.get(i));
		father.keys.set(i, left.keys.remove(left.keys.size() - 1));
		page.children.add(0, left.children.remove(left.children.size() - 1));
	}

	private void merge(Page father, Page left, Page right, int i) {
		left.keys.add(father.keys.remove(i));
		left.keys.addAll(right.keys);
		left.children.addAll(right.children);
		father.children.remove(i + 1);
	}

	// ---- impressão ----

	/** Imprime um nível por linha. A última linha são as folhas, ligadas em lista. */
	public void printTree() {
		if (root == null) {
			System.out.println("(árvore vazia)");
			return;
		}
		List<Page> level = List.of(root);
		while (!level.get(0).isLeaf()) {
			List<Page> next = new ArrayList<>();
			String line = "";
			for (Page page : level) {
				line += page + " ";
				next.addAll(page.children);
			}
			System.out.println(line);
			level = next;
		}
		String line = "";
		for (Page leaf = level.get(0); leaf != null; leaf = leaf.next) {
			line += leaf + (leaf.next == null ? "" : " -> ");
		}
		System.out.println(line);
	}
}
