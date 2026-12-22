package ed.tad;

/** Um nó novo já nasce apontando para si mesmo, nos dois sentidos. */
public class No {

	private int id;
	private No proximo;
	private No anterior;

	public No(int id) {
		this.id = id;
		this.proximo = this;
		this.anterior = this;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public No getProximo() {
		return proximo;
	}

	public void setProximo(No proximo) {
		this.proximo = proximo;
	}

	public No getAnterior() {
		return anterior;
	}

	public void setAnterior(No anterior) {
		this.anterior = anterior;
	}
}
