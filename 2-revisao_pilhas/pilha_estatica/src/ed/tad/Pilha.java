package ed.tad;

/** Pilha estática: os elementos ficam em um vetor de tamanho fixo. */
public class Pilha {

	private int topo; // posição do último elemento; -1 quando a pilha está vazia
	private final int[] dados;

	public Pilha(int capacidade) {
		topo = -1;
		dados = new int[capacidade];
	}

	public boolean estaVazia() {
		return topo == -1;
	}

	public boolean estaCheia() {
		return topo == dados.length - 1;
	}

	/** Põe o elemento no topo, se houver espaço. */
	public void push(int elemento) {
		if (estaCheia()) {
			System.err.println("Erro! A pilha está cheia!");
		} else {
			dados[++topo] = elemento;
		}
	}

	/** Tira e devolve o elemento do topo. Confira antes se a pilha está vazia. */
	public int pop() {
		int r = -1;
		if (estaVazia()) {
			System.err.println("Erro! A pilha está vazia!");
		} else {
			r = dados[topo--];
		}
		return r;
	}

	/** Imprime do topo para a base. */
	public void imprimirPilha() {
		if (estaVazia()) {
			System.out.println("A pilha está vazia.");
		}
		for (int i = topo; i > -1; i--) {
			System.out.println("|" + dados[i] + "|");
		}
	}
}
