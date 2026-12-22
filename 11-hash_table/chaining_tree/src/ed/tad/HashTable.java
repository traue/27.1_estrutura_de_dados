package ed.tad;

/**
 * Tabela de dispersão com encadeamento em árvore: os elementos que caem na mesma
 * posição formam uma árvore binária de busca, o que encurta as buscas quando há
 * muitas colisões.
 */
public class HashTable {

	private BST[] table;
	private final double maxLoad; // 0 na tabela de tamanho fixo
	private int qty;

	/** Tabela de tamanho fixo. */
	public HashTable(int size) {
		this(size, 0);
	}

	/** Tabela que cresce quando o fator de carga passa do limite. */
	public HashTable(int size, double maxLoad) {
		if (size < 1) {
			throw new IllegalArgumentException("A tabela precisa de pelo menos 1 posição");
		}
		this.table = new BST[size];
		this.maxLoad = maxLoad;
	}

	// resto da divisão; o floorMod não dá resultado negativo, como o % daria com valores negativos
	private int hash(int value) {
		return Math.floorMod(value, table.length);
	}

	/** Devolve ELEMENT_REPEATED se já existe um elemento com o mesmo valor. */
	public HashOperation insert(Element e) {
		int h = hash(e.getValue());
		if (table[h] == null) {
			table[h] = new BST();
		}
		if (!table[h].insert(e)) {
			return HashOperation.ELEMENT_REPEATED;
		}
		qty++;
		if (maxLoad > 0 && loadFactor() > maxLoad) {
			rehash();
		}
		return HashOperation.SUCCESS;
	}

	/** Elemento com o valor, ou null se ele não está na tabela. */
	public Element findElement(int value) {
		BST tree = table[hash(value)];
		return tree == null ? null : tree.find(value);
	}

	/** Remove e devolve o elemento, ou null se ele não está na tabela. */
	public Element remove(int value) {
		BST tree = table[hash(value)];
		if (tree == null) {
			return null;
		}
		Element e = tree.remove(value);
		if (e != null) {
			qty--;
		}
		return e;
	}

	/** Quantidade de elementos dividida pelo tamanho. Aqui pode passar de 1. */
	public double loadFactor() {
		return (double) qty / table.length;
	}

	/** Passa todos para uma tabela maior: o próximo número primo depois do dobro. */
	public void rehash() {
		BST[] old = table;
		table = new BST[nextPrime(old.length * 2)];
		qty = 0;
		for (BST tree : old) {
			if (tree == null) {
				continue;
			}
			for (Element e : tree.elements()) {
				insert(e); // o índice depende do tamanho, que mudou
			}
		}
	}

	private static int nextPrime(int n) {
		while (!isPrime(n)) {
			n++;
		}
		return n;
	}

	private static boolean isPrime(int n) {
		for (int d = 2; d <= n / d; d++) {
			if (n % d == 0) {
				return false;
			}
		}
		return n > 1;
	}

	public int getQty() {
		return qty;
	}

	public int getSize() {
		return table.length;
	}

	/** Uma linha por posição. Os filhos de cada valor aparecem entre parênteses. */
	public String printTable() {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < table.length; i++) {
			boolean empty = table[i] == null || table[i].isEmpty();
			sb.append(i).append(" | --- ").append(empty ? "vazia" : table[i]).append("\n");
		}
		return sb.toString();
	}
}
