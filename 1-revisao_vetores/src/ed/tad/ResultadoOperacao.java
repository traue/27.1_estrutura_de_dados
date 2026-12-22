package ed.tad;

public enum ResultadoOperacao {

	BEMSUCEDIDA("Operação executada."),
	FORADAFAIXA("Ops... Valor fora da faixa permitida no vetor."),
	FORADASFRONTEIRAS("Ops... Posição fora dos limites do vetor."),
	PREVISTOOPERACAO("Ops... A posição está ocupada (na inclusão) ou vaga (na alteração e na remoção)."),
	VALOREXISTENTE("Ops... Valor já existente no vetor."),
	INEXISTENTE("Ops... Não há posição vaga (na inclusão) ou ocupada (na remoção).");

	public final String msg;

	private ResultadoOperacao(String msg) {
		this.msg = msg;
	}
}
