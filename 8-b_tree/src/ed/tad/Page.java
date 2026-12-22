package ed.tad;

import java.util.ArrayList;
import java.util.List;

/**
 * Página (nó) da árvore B. As chaves ficam em ordem e, fora das folhas, há sempre
 * um filho a mais que chaves: o filho i guarda os valores menores que a chave i.
 */
public class Page {

	final List<Integer> keys = new ArrayList<>();
	final List<Page> children = new ArrayList<>();

	Page() {
	}

	Page(int key) {
		keys.add(key);
	}

	public boolean isLeaf() {
		return children.isEmpty();
	}

	/** Filho i, ou null se ele não existe. */
	Page child(int i) {
		return i >= 0 && i < children.size() ? children.get(i) : null;
	}

	/** Busca binária: posição da chave ou, se ela não está aqui, o lugar dela. */
	int position(int key) {
		int a = 0;
		int b = keys.size();
		while (a < b) {
			int m = (a + b) / 2;
			if (keys.get(m) < key) {
				a = m + 1;
			} else {
				b = m;
			}
		}
		return a;
	}

	public boolean hasKey(int key) {
		int i = position(key);
		return i < keys.size() && keys.get(i) == key;
	}

	/** Põe a chave no lugar dela e, se houver, a página que fica à sua direita. */
	void add(int key, Page right) {
		int i = position(key);
		keys.add(i, key);
		if (right != null) {
			children.add(i + 1, right);
		}
	}

	/**
	 * Divide a página na chave do meio. Tudo o que vem depois dela vai para uma
	 * página nova, que é devolvida. A chave do meio sai das duas, porque vai subir.
	 */
	Page split(int middle) {
		Page half = new Page();
		List<Integer> moved = keys.subList(middle + 1, keys.size());
		half.keys.addAll(moved);
		moved.clear();
		keys.remove(middle);
		if (!isLeaf()) {
			List<Page> movedChildren = children.subList(middle + 1, children.size());
			half.children.addAll(movedChildren);
			movedChildren.clear();
		}
		return half;
	}

	@Override
	public String toString() {
		return keys.toString();
	}
}
