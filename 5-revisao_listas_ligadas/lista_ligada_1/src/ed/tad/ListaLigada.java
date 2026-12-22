package ed.tad;

/**
 * Lista ligada com o mínimo de operações: inserir e remover no início. Usada
 * assim, ela funciona como uma pilha.
 */
public class ListaLigada {

	private No inicio; // null quando a lista está vazia

	/** Insere no início. A ordem dos passos importa: ao contrário, perde-se a lista. */
	public void push(No e) {
		e.setProximo(inicio);
		inicio = e;
	}

	/** Remove do início e devolve o nó, ou null se a lista está vazia. */
	public No pop() {
		if (inicio == null) {
			return null;
		}
		No e = inicio;
		inicio = e.getProximo();
		e.setProximo(null);
		return e;
	}

	public boolean isEmpty() {
		return inicio == null;
	}

	public void imprime() {
		No e = inicio;
		while (e != null) {
			System.out.println(e);
			e = e.getProximo();
		}
	}
}
