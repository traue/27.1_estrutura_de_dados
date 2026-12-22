package ed.tad;

/**
 * Fila em vetor circular. O início aponta para o primeiro elemento e o fim, para
 * a próxima posição vaga. Quando os dois coincidem, a fila está vazia ou cheia, e
 * quem desempata é a última operação realizada.
 */
public class Fila {

	private int inicio;
	private int fim;
	private int operacao; // última operação: -1 = saída; +1 = entrada; 0 = nenhuma
	private final int tamanho;
	private final int[] fila;

	public Fila(int tamanho) {
		this.tamanho = tamanho;
		this.fila = new int[tamanho];
	}

	public boolean isEmpty() {
		return inicio == fim && operacao <= 0;
	}

	public boolean isFull() {
		return inicio == fim && operacao == 1;
	}

	/** Primeiro da fila, sem removê-lo, ou null se a fila está vazia. */
	public Integer peek() {
		if (isEmpty()) {
			return null;
		}
		return fila[inicio];
	}

	public String enqueue(int elem) {
		if (isFull()) {
			return "OPS...: a fila já está cheia";
		}
		fila[fim] = elem;
		fim = (fim + 1) % tamanho; // depois da última posição, volta à 0
		operacao = 1;
		return "Elemento inserido!";
	}

	/** Remove e devolve o primeiro da fila, ou null se ela está vazia. */
	public Integer dequeue() {
		if (isEmpty()) {
			return null;
		}
		Integer elem = peek();
		inicio = (inicio + 1) % tamanho;
		operacao = -1;
		return elem;
	}

	/** Quantidade de elementos na fila. */
	public int size() {
		if (inicio < fim) {
			return fim - inicio;
		}
		if (inicio == fim) {
			return isEmpty() ? 0 : tamanho;
		}
		return tamanho - inicio + fim;
	}

	/** Elementos do primeiro ao último, separados por espaço. */
	public String print() {
		if (isEmpty()) {
			return "A fila está vazia";
		}
		String ret = "";
		for (int i = 0; i < size(); i++) {
			ret += fila[(inicio + i) % tamanho] + " ";
		}
		return ret;
	}

	public int getInicio() {
		return inicio;
	}

	public int getFim() {
		return fim;
	}

	public int getOperacao() {
		return operacao;
	}

	public int getTamanho() {
		return tamanho;
	}
}
