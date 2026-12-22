package ed.tad;

/**
 * Tabela de dispersão com encadeamento: os elementos que caem na mesma posição
 * formam uma lista ligada. A tabela nunca fica lotada, mas as listas ficam longas
 * se o tamanho for pequeno para a quantidade de elementos.
 */
public class HashTable {

	private Node[] table;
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
		this.table = new Node[size];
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
			table[h] = new Node(e);
		} else {
			Node cursor = table[h];
			while (true) {
				if (cursor.element.getValue() == e.getValue()) {
					return HashOperation.ELEMENT_REPEATED;
				}
				if (cursor.next == null) {
					break;
				}
				cursor = cursor.next;
			}
			cursor.next = new Node(e); // colisão: entra no fim da lista
		}
		qty++;
		if (maxLoad > 0 && loadFactor() > maxLoad) {
			rehash();
		}
		return HashOperation.SUCCESS;
	}

	/** Elemento com o valor, ou null se ele não está na tabela. */
	public Element findElement(int value) {
		Node cursor = table[hash(value)];
		while (cursor != null) {
			if (cursor.element.getValue() == value) {
				return cursor.element;
			}
			cursor = cursor.next;
		}
		return null;
	}

	/** Remove e devolve o elemento, ou null se ele não está na tabela. */
	public Element remove(int value) {
		int h = hash(value);
		Node before = null;
		Node cursor = table[h];
		while (cursor != null && cursor.element.getValue() != value) {
			before = cursor;
			cursor = cursor.next;
		}
		if (cursor == null) {
			return null;
		}
		if (before == null) {
			table[h] = cursor.next; // era o primeiro: o seguinte assume a posição no vetor
		} else {
			before.next = cursor.next;
		}
		qty--;
		return cursor.element;
	}

	/** Quantidade de elementos dividida pelo tamanho. Aqui pode passar de 1. */
	public double loadFactor() {
		return (double) qty / table.length;
	}

	/** Passa todos para uma tabela maior: o próximo número primo depois do dobro. */
	public void rehash() {
		Node[] old = table;
		table = new Node[nextPrime(old.length * 2)];
		qty = 0;
		for (Node cursor : old) {
			while (cursor != null) {
				insert(cursor.element); // o índice depende do tamanho, que mudou
				cursor = cursor.next;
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

	public String printTable() {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < table.length; i++) {
			sb.append(i).append(" | ---");
			if (table[i] == null) {
				sb.append(" vazia");
			}
			for (Node cursor = table[i]; cursor != null; cursor = cursor.next) {
				sb.append(" [").append(cursor.element).append("]");
				if (cursor.next != null) {
					sb.append(" ->");
				}
			}
			sb.append("\n");
		}
		return sb.toString();
	}
}
