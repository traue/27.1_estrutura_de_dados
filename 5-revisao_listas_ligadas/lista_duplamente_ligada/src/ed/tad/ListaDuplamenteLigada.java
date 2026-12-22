package ed.tad;

/**
 * Lista em que cada nó conhece o próximo e o anterior, o que permite percorrê-la
 * nos dois sentidos. As posições são contadas a partir de 1.
 */
public class ListaDuplamenteLigada {

	private No inicio;
	private No ultimo;
	private int qtd;

	private void _insereEmVazio(No e) {
		inicio = e;
		ultimo = e;
	}

	private No _removeUnico() {
		No e = inicio;
		inicio = null;
		ultimo = null;
		qtd = 0;
		return e;
	}

	public void insereInicio(No e) {
		if (isEmpty()) {
			_insereEmVazio(e);
		} else {
			e.setProximo(inicio);
			inicio.setAnterior(e);
			inicio = e;
		}
		qtd++;
	}

	public void insereUltimo(No e) {
		if (isEmpty()) {
			_insereEmVazio(e);
		} else {
			ultimo.setProximo(e);
			e.setAnterior(ultimo);
			ultimo = e;
		}
		qtd++;
	}

	public No removeInicio() {
		if (isEmpty()) {
			return null;
		}
		if (qtd == 1) {
			return _removeUnico();
		}
		No e = inicio;
		inicio = e.getProximo();
		inicio.setAnterior(null); // o novo início não tem ninguém antes dele
		e.setProximo(null);
		qtd--;
		return e;
	}

	public No removeUltimo() {
		if (isEmpty()) {
			return null;
		}
		if (qtd == 1) {
			return _removeUnico();
		}
		No e = ultimo;
		ultimo = e.getAnterior();
		ultimo.setProximo(null); // o novo último não tem ninguém depois dele
		e.setAnterior(null);
		qtd--;
		return e;
	}

	/**
	 * O nó passa a ocupar a posição informada, contada do início para o fim, de 1
	 * até qtd + 1. Devolve false se a posição não existe.
	 */
	public boolean inserePosParaFim(int posicao, No e) {
		if (posicao < 1 || posicao > qtd + 1) {
			return false;
		}
		if (posicao == 1) {
			insereInicio(e);
		} else if (posicao == qtd + 1) {
			insereUltimo(e);
		} else {
			No cursor = getPosDoInicio(posicao - 1);
			e.setProximo(cursor.getProximo());
			e.setAnterior(cursor);
			cursor.getProximo().setAnterior(e);
			cursor.setProximo(e);
			qtd++;
		}
		return true;
	}

	/** O mesmo que inserePosParaFim, mas contando do fim para o início. */
	public boolean inserePosParaInicio(int posicao, No e) {
		if (posicao < 1 || posicao > qtd + 1) {
			return false;
		}
		if (posicao == 1) {
			insereUltimo(e);
		} else if (posicao == qtd + 1) {
			insereInicio(e);
		} else {
			No cursor = getPosDoFim(posicao - 1);
			e.setAnterior(cursor.getAnterior());
			e.setProximo(cursor);
			cursor.getAnterior().setProximo(e);
			cursor.setAnterior(e);
			qtd++;
		}
		return true;
	}

	/** Remove da posição contada do início para o fim. Devolve null se ela não existe. */
	public No removePosParaFim(int posicao) {
		return _desliga(getPosDoInicio(posicao));
	}

	/** Remove da posição contada do fim para o início. Devolve null se ela não existe. */
	public No removePosParaInicio(int posicao) {
		return _desliga(getPosDoFim(posicao));
	}

	// liga os dois vizinhos entre si e solta o nó
	private No _desliga(No e) {
		if (e == null) {
			return null;
		}
		if (e == inicio) {
			return removeInicio();
		}
		if (e == ultimo) {
			return removeUltimo();
		}
		e.getAnterior().setProximo(e.getProximo());
		e.getProximo().setAnterior(e.getAnterior());
		e.setProximo(null);
		e.setAnterior(null);
		qtd--;
		return e;
	}

	public No getPosDoInicio(int posicao) {
		if (posicao < 1 || posicao > qtd) {
			return null;
		}
		No e = inicio;
		for (int posAtual = 1; posAtual < posicao; posAtual++) {
			e = e.getProximo();
		}
		return e;
	}

	public No getPosDoFim(int posicao) {
		if (posicao < 1 || posicao > qtd) {
			return null;
		}
		No e = ultimo;
		for (int posAtual = 1; posAtual < posicao; posAtual++) {
			e = e.getAnterior();
		}
		return e;
	}

	/** Primeiro nó com o valor, procurando do início para o fim, ou null se não houver. */
	public No getElemDoInicio(int num) {
		No e = inicio;
		while (e != null && e.getValor() != num) {
			e = e.getProximo();
		}
		return e;
	}

	/** Primeiro nó com o valor, procurando do fim para o início, ou null se não houver. */
	public No getElemDoFim(int num) {
		No e = ultimo;
		while (e != null && e.getValor() != num) {
			e = e.getAnterior();
		}
		return e;
	}

	public void imprimeParaFim() {
		No e = inicio;
		while (e != null) {
			System.out.println(e);
			e = e.getProximo();
		}
	}

	public void imprimeParaInicio() {
		No e = ultimo;
		while (e != null) {
			System.out.println(e);
			e = e.getAnterior();
		}
	}

	public No getInicio() {
		return inicio;
	}

	public No getUltimo() {
		return ultimo;
	}

	public boolean isEmpty() {
		return inicio == null;
	}

	public int getQtd() {
		return qtd;
	}

	public void destroi() {
		inicio = null;
		ultimo = null;
		qtd = 0;
	}
}
