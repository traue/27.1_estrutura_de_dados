package ed.tad;

import java.util.ArrayList;
import java.util.List;

/**
 * Página (nó) da árvore B+. Há dois tipos. As folhas guardam os elementos de dados
 * e apontam para a folha seguinte. As outras páginas só têm sinalizadores, que
 * indicam o caminho: à direita de um sinalizador ficam os valores maiores ou
 * iguais a ele.
 */
public class Page {

	final List<Integer> keys = new ArrayList<>(); // sinalizadores ou, na folha, as chaves dos elementos
	final List<Page> children = new ArrayList<>(); // vazia nas folhas
	final List<Element> elements = new ArrayList<>(); // só nas folhas, na mesma ordem das chaves
	Page next; // só nas folhas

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

	boolean hasKey(int key) {
		int i = position(key);
		return i < keys.size() && keys.get(i) == key;
	}

	// ---- folhas ----

	void addElement(Element e) {
		int i = position(e.getValue());
		keys.add(i, e.getValue());
		elements.add(i, e);
	}

	Element removeElement(int i) {
		keys.remove(i);
		return elements.remove(i);
	}

	/** Divide a folha. O elemento do meio vai para a nova, que entra na lista de folhas. */
	Page splitLeaf(int middle) {
		Page right = new Page();
		while (keys.size() > middle) {
			right.addElement(removeElement(middle));
		}
		right.next = next;
		next = right;
		return right;
	}

	/** Recebe todos os elementos da folha seguinte, que sai da lista de folhas. */
	void joinLeaf(Page right) {
		keys.addAll(right.keys);
		elements.addAll(right.elements);
		next = right.next;
	}

	// ---- páginas de sinalizadores, iguais às da árvore B ----

	/** Filho por onde a busca da chave continua. */
	Page childFor(int key) {
		int i = position(key);
		return children.get(hasKey(key) ? i + 1 : i); // igual ao sinalizador: direita
	}

	void addSignal(int key, Page right) {
		int i = position(key);
		keys.add(i, key);
		children.add(i + 1, right);
	}

	/** Divide a página. O sinalizador do meio sai das duas, porque vai subir. */
	Page split(int middle) {
		Page half = new Page();
		List<Integer> moved = keys.subList(middle + 1, keys.size());
		half.keys.addAll(moved);
		moved.clear();
		keys.remove(middle);
		List<Page> movedChildren = children.subList(middle + 1, children.size());
		half.children.addAll(movedChildren);
		movedChildren.clear();
		return half;
	}

	@Override
	public String toString() {
		return keys.toString();
	}
}
