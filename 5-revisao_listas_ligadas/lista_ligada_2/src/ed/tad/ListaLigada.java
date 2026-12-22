package ed.tad;

/**
 * Lista ligada operando como fila: entra pelo final e sai pelo início. Aceita
 * também o fura-fila (inserção no meio) e a desistência (remoção do meio).
 */
public class ListaLigada {

	private No inicio; // null quando a lista está vazia

	public boolean isEmpty() {
		return inicio == null;
	}

	/** Insere no final. */
	public void enqueue(No e) {
		if (isEmpty()) {
			inicio = e;
		} else {
			getFim().setProximo(e);
		}
	}

	/** Remove do início e devolve o nó, ou null se a lista está vazia. */
	public No dequeue() {
		if (isEmpty()) {
			return null;
		}
		No e = inicio;
		inicio = e.getProximo();
		e.setProximo(null);
		return e;
	}

	/**
	 * Fura-fila: o nó passa a ocupar a posição informada, de 1 até a quantidade de
	 * elementos mais 1. Devolve false se a posição não existe.
	 */
	public boolean inserePos(int posicao, No e) {
		if (posicao < 1) {
			return false;
		}
		if (posicao == 1) {
			e.setProximo(inicio);
			inicio = e;
			return true;
		}
		No cursor = getPos(posicao - 1);
		if (cursor == null) {
			return false;
		}
		e.setProximo(cursor.getProximo());
		cursor.setProximo(e);
		return true;
	}

	/** Desistência: remove e devolve o nó da posição, ou null se ela não existe. */
	public No removePos(int posicao) {
		if (posicao == 1) {
			return dequeue();
		}
		No cursor = getPos(posicao - 1);
		if (cursor == null || cursor.getProximo() == null) {
			return null;
		}
		No e = cursor.getProximo();
		cursor.setProximo(e.getProximo());
		e.setProximo(null);
		return e;
	}

	/** Nó de uma posição, contando a partir de 1, ou null se ela não existe. */
	public No getPos(int posicao) {
		if (posicao < 1) {
			return null;
		}
		No cursor = inicio;
		for (int i = 1; i < posicao && cursor != null; i++) {
			cursor = cursor.getProximo();
		}
		return cursor;
	}

	/** Primeiro nó com o valor informado, ou null se não houver. */
	public No getElem(int num) {
		No cursor = inicio;
		while (cursor != null) {
			if (cursor.getValor() == num) {
				return cursor;
			}
			cursor = cursor.getProximo();
		}
		return null;
	}

	public No getInicio() {
		return inicio;
	}

	/** Sem um ponteiro para o final, é preciso percorrer a lista inteira. */
	public No getFim() {
		if (isEmpty()) {
			return null;
		}
		No e = inicio;
		while (e.getProximo() != null) {
			e = e.getProximo();
		}
		return e;
	}

	public void imprime() {
		No e = inicio;
		while (e != null) {
			System.out.println(e);
			e = e.getProximo();
		}
	}
}
