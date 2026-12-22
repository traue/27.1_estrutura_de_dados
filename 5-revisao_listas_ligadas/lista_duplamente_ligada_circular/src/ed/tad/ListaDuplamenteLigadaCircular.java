package ed.tad;

/**
 * Lista duplamente ligada em que o último nó aponta para o primeiro e o primeiro
 * aponta para o último. Basta guardar o início: o último é o anterior dele. No
 * sentido horário segue-se o próximo; no anti-horário, o anterior.
 */
public class ListaDuplamenteLigadaCircular {

	private No inicio;
	private int qtd;

	// o novo nó entra entre o anterior de atual e atual
	private void _insereAntes(No e, No atual) {
		e.setProximo(atual);
		e.setAnterior(atual.getAnterior());
		atual.getAnterior().setProximo(e);
		atual.setAnterior(e);
	}

	// um nó solto aponta para si mesmo
	private void _autoConex(No e) {
		e.setProximo(e);
		e.setAnterior(e);
	}

	public void insereInicio(No e) {
		if (!isEmpty()) {
			_insereAntes(e, inicio);
		}
		inicio = e;
		qtd++;
	}

	/** Entra na mesma casa que em insereInicio. A diferença é que o início não muda. */
	public void insereUltimo(No e) {
		if (isEmpty()) {
			inicio = e;
		} else {
			_insereAntes(e, inicio);
		}
		qtd++;
	}

	public No removeInicio() {
		No e = inicio;
		return removeElemento(e) ? e : null;
	}

	public No removeFim() {
		No e = getUltimo();
		return removeElemento(e) ? e : null;
	}

	/** Remove um nó, que precisa ser desta lista. */
	public boolean removeElemento(No e) {
		if (isEmpty() || e == null) {
			return false;
		}
		if (qtd == 1) {
			inicio = null;
		} else {
			if (e == inicio) {
				inicio = e.getProximo();
			}
			e.getAnterior().setProximo(e.getProximo());
			e.getProximo().setAnterior(e.getAnterior());
		}
		_autoConex(e);
		qtd--;
		return true;
	}

	/**
	 * No sentido horário, o novo nó fica no lugar do atual, que passa a ser o
	 * seguinte. Devolve false se não há nó atual.
	 */
	public boolean insereHorario(No novo, No atual) {
		if (atual == null) {
			return false;
		}
		_insereAntes(novo, atual);
		if (atual == inicio) {
			inicio = novo;
		}
		qtd++;
		return true;
	}

	/** O mesmo que insereHorario, mas contando no sentido anti-horário. */
	public boolean insereAntihorario(No novo, No atual) {
		if (atual == null) {
			return false;
		}
		_insereAntes(novo, atual.getProximo());
		if (atual == inicio) {
			inicio = novo;
		}
		qtd++;
		return true;
	}

	/** Nó da posição, contando a partir do nó e, que é a posição 1. */
	public No getPosHorario(No e, int pos) {
		if (pos < 1 || pos > qtd) {
			return null;
		}
		for (int posAtual = 1; posAtual < pos; posAtual++) {
			e = e.getProximo();
		}
		return e;
	}

	/** O mesmo que getPosHorario, mas andando para trás. */
	public No getPosAntiHorario(No e, int pos) {
		if (pos < 1 || pos > qtd) {
			return null;
		}
		for (int posAtual = 1; posAtual < pos; posAtual++) {
			e = e.getAnterior();
		}
		return e;
	}

	/** Procura um nó pelo id. A volta termina quando o cursor chega de novo ao início. */
	public No getElem(int id) {
		if (isEmpty()) {
			return null;
		}
		No cursor = inicio;
		do {
			if (cursor.getId() == id) {
				return cursor;
			}
			cursor = cursor.getProximo();
		} while (cursor != inicio);
		return null;
	}

	public void imprimeHorario() {
		No e = inicio;
		for (int i = 0; i < qtd; i++) {
			System.out.print(e.getId() + " ");
			e = e.getProximo();
		}
		System.out.println();
	}

	public void imprimeAntiHorario() {
		No e = inicio;
		for (int i = 0; i < qtd; i++) {
			System.out.print(e.getId() + " ");
			e = e.getAnterior();
		}
		System.out.println();
	}

	public No getInicio() {
		return inicio;
	}

	public No getUltimo() {
		return isEmpty() ? null : inicio.getAnterior();
	}

	public boolean isEmpty() {
		return inicio == null;
	}

	public int getQtd() {
		return qtd;
	}

	public void destroi() {
		inicio = null;
		qtd = 0;
	}
}
