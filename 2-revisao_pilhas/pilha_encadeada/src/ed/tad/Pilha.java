package ed.tad;

/** Pilha encadeada: cada nó aponta para o que está logo abaixo dele. */
public class Pilha {

	private No inicio; // o topo; null quando a pilha está vazia

	public boolean estaVazia() {
		return inicio == null;
	}

	/** Põe o elemento no topo. Não há limite de tamanho. */
	public void push(int elemento) {
		No novo = new No(elemento);
		novo.prox = inicio;
		inicio = novo;
	}

	/** Tira e devolve o elemento do topo. Confira antes se a pilha está vazia. */
	public int pop() {
		int r = -1;
		if (estaVazia()) {
			System.err.println("Erro! A pilha está vazia!");
		} else {
			r = inicio.dado;
			inicio = inicio.prox;
		}
		return r;
	}

	/** Imprime do topo para a base. */
	public void imprimirPilha() {
		if (estaVazia()) {
			System.out.println("A pilha está vazia.");
		}
		No aux = inicio;
		while (aux != null) {
			System.out.println("|" + aux.dado + "|");
			aux = aux.prox;
		}
	}
}
