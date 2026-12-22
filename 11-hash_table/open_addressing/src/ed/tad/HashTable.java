package ed.tad;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Tabela de dispersão com endereçamento aberto: todos os elementos ficam no próprio
 * vetor e, quando há colisão, uma sondagem procura outra posição.
 */
public class HashTable {

	// marca (lápide) de uma posição que já teve um elemento
	private static final Element REMOVED = new Element(0, "REMOVIDO", "");

	private Element[] table;
	private final Probing probing;
	private final double maxLoad; // 0 na tabela de tamanho fixo
	private int qty; // elementos na tabela
	private int marks; // posições marcadas como REMOVIDO
	private final Queue<Element> waiting = new LinkedList<>(); // fila auxiliar

	/** Tabela de tamanho fixo. Quem não encontra vaga espera na fila auxiliar. */
	public HashTable(int size, Probing probing) {
		this(size, probing, 0);
	}

	/** Tabela que cresce quando o fator de carga passa do limite, sem fila auxiliar. */
	public HashTable(int size, Probing probing, double maxLoad) {
		if (size < 2) {
			throw new IllegalArgumentException("A tabela precisa de pelo menos 2 posições");
		}
		this.table = new Element[size];
		this.probing = probing;
		this.maxLoad = maxLoad;
	}

	// ---- posições ----

	// resto da divisão; o floorMod não dá resultado negativo, como o % daria com valores negativos
	private int hash(int value) {
		return Math.floorMod(value, table.length);
	}

	// posição da tentativa i, contada sempre a partir da posição original h
	private int probe(int h, int i, int value) {
		long jump = switch (probing) {
			case LINEAR -> i;
			case QUADRATIC -> (long) i * i;
			// a segunda função de hashing nunca dá zero, senão o salto não sairia do lugar
			case DOUBLE_HASH -> (long) i * (1 + Math.floorMod(value, table.length - 1));
		};
		return (int) ((h + jump) % table.length);
	}

	// ---- operações ----

	/**
	 * Devolve SUCCESS se o elemento entrou, ELEMENT_REPEATED se já existe um com o
	 * mesmo valor e TABLE_FULL se não havia vaga e ele ficou na fila auxiliar.
	 */
	public HashOperation insert(Element e) {
		int h = hash(e.getValue());
		int free = -1;
		// o limite de tentativas é necessário: nem toda sondagem passa por todas as posições
		for (int i = 0; i < table.length; i++) {
			int p = probe(h, i, e.getValue());
			if (table[p] == null) {
				if (free == -1) {
					free = p;
				}
				break; // posição vazia: o elemento não está mais adiante
			}
			if (table[p] == REMOVED) {
				if (free == -1) {
					free = p; // candidata, mas a sondagem continua por causa dos repetidos
				}
			} else if (table[p].getValue() == e.getValue()) {
				return HashOperation.ELEMENT_REPEATED;
			}
		}
		if (free == -1) {
			return noVacancy(e);
		}
		if (table[free] == REMOVED) {
			marks--;
		}
		table[free] = e;
		qty++;
		checkLoad();
		return HashOperation.SUCCESS;
	}

	private HashOperation noVacancy(Element e) {
		if (maxLoad > 0) {
			rehash();
			return insert(e);
		}
		for (Element w : waiting) {
			if (w.getValue() == e.getValue()) {
				return HashOperation.ELEMENT_REPEATED;
			}
		}
		waiting.add(e);
		return HashOperation.TABLE_FULL;
	}

	/** Posição do elemento no vetor, ou -1 se ele não está na tabela. */
	public int findElement(int value) {
		int h = hash(value);
		for (int i = 0; i < table.length; i++) {
			int p = probe(h, i, value);
			if (table[p] == null) {
				return -1; // se existisse, teria sido guardado aqui
			}
			if (table[p] != REMOVED && table[p].getValue() == value) {
				return p;
			}
		}
		return -1;
	}

	/** Remove e devolve o elemento, ou null se ele não está na tabela. */
	public Element remove(int value) {
		int p = findElement(value);
		if (p == -1) {
			return null;
		}
		Element e = table[p];
		table[p] = REMOVED; // se ficasse vazia, interromperia a busca dos que vieram depois
		marks++;
		qty--;
		serveWaiting();
		return e;
	}

	// chama a fila auxiliar uma vez; quem ainda não couber volta para ela, na mesma ordem
	private void serveWaiting() {
		for (int n = waiting.size(); n > 0; n--) {
			insert(waiting.remove());
		}
	}

	// ---- fator de carga e rehashing ----

	/** Quantidade de elementos dividida pelo tamanho da tabela. */
	public double loadFactor() {
		return (double) qty / table.length;
	}

	// para decidir, as marcas também contam, porque alongam as buscas
	private void checkLoad() {
		if (maxLoad == 0 || (double) (qty + marks) / table.length <= maxLoad) {
			return;
		}
		if (marks > qty) {
			clearMarks();
		} else {
			rehash();
		}
	}

	/** Passa todos para uma tabela maior: o próximo número primo depois do dobro. */
	public void rehash() {
		rehash(nextPrime(table.length * 2));
	}

	/** Reconstrói a tabela no mesmo tamanho, só para eliminar as marcas de REMOVIDO. */
	public void clearMarks() {
		rehash(table.length);
	}

	// o índice depende do tamanho: por isso cada elemento é inserido de novo, e não copiado
	private void rehash(int size) {
		Element[] old = table;
		table = new Element[size];
		qty = 0;
		marks = 0;
		for (Element e : old) {
			if (e != null && e != REMOVED) {
				insert(e);
			}
		}
		serveWaiting();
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

	// ---- consulta ----

	public int getQty() {
		return qty;
	}

	public int getSize() {
		return table.length;
	}

	/** Elemento de uma posição, ou null se ela está vazia ou marcada como REMOVIDO. */
	public Element getElementFromPosition(int position) {
		return table[position] == REMOVED ? null : table[position];
	}

	public List<Element> getWaiting() {
		return List.copyOf(waiting);
	}

	public String printTable() {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < table.length; i++) {
			sb.append(i).append(" | --- ");
			if (table[i] == null) {
				sb.append("vazia");
			} else if (table[i] == REMOVED) {
				sb.append("REMOVIDO");
			} else {
				sb.append(table[i]);
			}
			sb.append("\n");
		}
		return sb.toString();
	}
}
