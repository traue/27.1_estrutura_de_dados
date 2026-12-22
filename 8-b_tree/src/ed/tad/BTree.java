package ed.tad;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * Árvore B, com a definição de Knuth: a ordem é o máximo de filhos de uma página.
 * Cada página guarda até K = ordem - 1 chaves e, com exceção da raiz, no mínimo
 * K / 2, arredondado para baixo.
 */
public class BTree {

	private final int k; // máximo de chaves por página
	private final int min; // mínimo de chaves por página, exceto na raiz
	private Page root;
	private int qty;

	public BTree(int order) {
		if (order < 3) {
			throw new IllegalArgumentException("A ordem mínima de uma árvore B é 3");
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

	/** Página em que a chave está, ou null se ela não está na árvore. */
	public Page find(int key) {
		Page page = root;
		while (page != null && !page.hasKey(key)) {
			page = page.child(page.position(key));
		}
		return page;
	}

	// caminho da raiz até a página da chave ou, se ela não existe, até a folha em que entraria
	private Stack<Page> pathTo(int key) {
		Stack<Page> path = new Stack<>();
		Page page = root;
		while (page != null) {
			path.push(page);
			page = page.hasKey(key) ? null : page.child(page.position(key));
		}
		return path;
	}

	// ---- inserção ----

	/** Devolve false se a chave já existe. */
	public boolean insert(int key) {
		if (root == null) {
			root = new Page(key);
			qty++;
			return true;
		}
		Stack<Page> path = pathTo(key);
		if (path.peek().hasKey(key)) {
			return false;
		}
		qty++;

		// começa na folha e só continua subindo enquanto houver divisão
		Page right = null;
		while (!path.empty()) {
			Page page = path.pop();
			if (page.keys.size() < k) {
				page.add(key, right);
				return true;
			}
			// página cheia
			int middle = k / 2;
			boolean odd = k % 2 == 1;
			if (!odd) {
				page.add(key, right); // K par: a nova entra e o central é escolhido depois
			}
			int up = page.keys.get(middle);
			Page half = page.split(middle);
			if (odd) {
				Page side = key < up ? page : half; // K ímpar: a nova entra depois da divisão
				side.add(key, right);
			}
			key = up; // agora é a chave central que sobe
			right = half;
		}
		// a raiz foi dividida: a árvore ganha um nível
		Page old = root;
		root = new Page(key);
		root.children.add(old);
		root.children.add(right);
		return true;
	}

	// ---- remoção ----

	/** Devolve false se a chave não está na árvore. */
	public boolean remove(int key) {
		Stack<Page> path = pathTo(key);
		if (path.empty() || !path.peek().hasKey(key)) {
			return false;
		}
		Page page = path.peek();
		int i = page.position(key);
		if (page.isLeaf()) {
			page.keys.remove(i);
		} else {
			// troca pelo antecessor, o maior do lado esquerdo, que está sempre em uma folha
			Page leaf = page.children.get(i);
			path.push(leaf);
			while (!leaf.isLeaf()) {
				leaf = leaf.children.get(leaf.keys.size());
				path.push(leaf);
			}
			page.keys.set(i, leaf.keys.remove(leaf.keys.size() - 1));
		}
		qty--;
		balance(path);
		return true;
	}

	// da folha até a raiz, corrige as páginas que ficaram abaixo do mínimo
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
			// nenhum vizinho tem sobra: junta duas páginas e o pai perde uma chave
			if (right != null) {
				merge(father, page, right, j);
			} else {
				merge(father, left, page, j - 1);
			}
		}
		// a raiz perdeu a única chave: a árvore perde um nível
		if (root.keys.isEmpty()) {
			root = root.child(0);
		}
	}

	// desce a chave i do pai e sobe a menor do vizinho da direita
	private void rotateFromRight(Page father, Page page, Page right, int i) {
		page.keys.add(father.keys.get(i));
		father.keys.set(i, right.keys.remove(0));
		if (!right.isLeaf()) {
			page.children.add(right.children.remove(0));
		}
	}

	// desce a chave i do pai e sobe a maior do vizinho da esquerda
	private void rotateFromLeft(Page father, Page page, Page left, int i) {
		page.keys.add(0, father.keys.get(i));
		father.keys.set(i, left.keys.remove(left.keys.size() - 1));
		if (!left.isLeaf()) {
			page.children.add(0, left.children.remove(left.children.size() - 1));
		}
	}

	// a chave i do pai desce e fica entre as chaves das duas páginas
	private void merge(Page father, Page left, Page right, int i) {
		left.keys.add(father.keys.remove(i));
		left.keys.addAll(right.keys);
		left.children.addAll(right.children);
		father.children.remove(i + 1);
	}

	// ---- percurso e impressão ----

	/** Imprime as chaves em ordem crescente. */
	public void inOrder(Page page) {
		if (page == null) {
			return;
		}
		int n = page.keys.size();
		for (int i = 0; i < n; i++) {
			inOrder(page.child(i));
			System.out.print(page.keys.get(i) + " ");
		}
		inOrder(page.child(n));
	}

	/** Imprime um nível por linha. A barra separa os filhos de páginas diferentes. */
	public void printTree() {
		if (root == null) {
			System.out.println("(árvore vazia)");
			return;
		}
		List<Page> level = List.of(root);
		System.out.println(root);
		while (!level.get(0).isLeaf()) {
			List<Page> next = new ArrayList<>();
			List<String> families = new ArrayList<>();
			for (Page page : level) {
				next.addAll(page.children);
				String family = "";
				for (Page child : page.children) {
					family += child + " ";
				}
				families.add(family);
			}
			System.out.println(String.join("| ", families));
			level = next;
		}
	}
}
