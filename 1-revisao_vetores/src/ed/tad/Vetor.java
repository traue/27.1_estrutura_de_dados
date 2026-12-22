package ed.tad;

/**
 * Vetor de inteiros com regras: só aceita valores entre um mínimo e um máximo,
 * marca as posições livres com um valor combinado (vaga) e pode ou não aceitar
 * valores repetidos.
 */
public class Vetor {

	private final int tamanho;
	private final int minimo;
	private final int maximo;
	private final int vaga; // fora do intervalo entre mínimo e máximo
	private final int repete; // 0 = não repete; 1 = pode repetir
	private final int[] dados;

	public Vetor(int tamanho, int minimo, int maximo, int vaga, int repete) {
		this.tamanho = tamanho;
		this.minimo = minimo;
		this.maximo = maximo;
		this.vaga = vaga;
		this.repete = repete;
		this.dados = new int[tamanho];
		limparVetor();
	}

	private boolean valorValido(int valor) {
		return valor >= minimo && valor <= maximo;
	}

	private boolean posicaoValida(int posicao) {
		return posicao >= 0 && posicao < tamanho;
	}

	/**
	 * Procura um valor. Em res[0] fica a quantidade de ocorrências e, de res[1] em
	 * diante, as posições. Com nPrimeiros = 0, localiza todas.
	 */
	public int[] localizar(int valor, int nPrimeiros) {
		// uma casa a mais que o vetor, porque res[0] é o contador
		int[] res = new int[tamanho + 1];
		if (!valorValido(valor)) {
			return res;
		}
		if (repete == 0) {
			nPrimeiros = 1;
		}
		for (int i = 0; i < tamanho; i++) {
			if (dados[i] == valor) {
				res[0]++;
				res[res[0]] = i;
				if (res[0] == nPrimeiros) {
					break;
				}
			}
		}
		return res;
	}

	/** Grava o valor em uma posição vaga. */
	public ResultadoOperacao armazenar(int valor, int posicao) {
		if (!valorValido(valor)) {
			return ResultadoOperacao.FORADAFAIXA;
		}
		if (!posicaoValida(posicao)) {
			return ResultadoOperacao.FORADASFRONTEIRAS;
		}
		if (dados[posicao] != vaga) {
			return ResultadoOperacao.PREVISTOOPERACAO;
		}
		if (repete == 0 && localizar(valor, 1)[0] > 0) {
			return ResultadoOperacao.VALOREXISTENTE;
		}
		dados[posicao] = valor;
		return ResultadoOperacao.BEMSUCEDIDA;
	}

	/** Troca o valor de uma posição ocupada. */
	public ResultadoOperacao alterar(int valor, int posicao) {
		if (!valorValido(valor)) {
			return ResultadoOperacao.FORADAFAIXA;
		}
		if (!posicaoValida(posicao)) {
			return ResultadoOperacao.FORADASFRONTEIRAS;
		}
		if (dados[posicao] == vaga) {
			return ResultadoOperacao.PREVISTOOPERACAO;
		}
		if (repete == 0 && localizar(valor, 1)[0] > 0) {
			return ResultadoOperacao.VALOREXISTENTE;
		}
		dados[posicao] = valor;
		return ResultadoOperacao.BEMSUCEDIDA;
	}

	public ResultadoOperacao excluir(int posicao) {
		if (!posicaoValida(posicao)) {
			return ResultadoOperacao.FORADASFRONTEIRAS;
		}
		if (dados[posicao] == vaga) {
			return ResultadoOperacao.PREVISTOOPERACAO;
		}
		dados[posicao] = vaga;
		return ResultadoOperacao.BEMSUCEDIDA;
	}

	/** Conteúdo da posição, que pode ser o valor que indica vaga. */
	public int ler(int posicao) {
		if (!posicaoValida(posicao)) {
			throw new IndexOutOfBoundsException("Posição " + posicao + " fora do vetor");
		}
		return dados[posicao];
	}

	/** Grava na primeira posição vaga, procurando do início para o fim. */
	public ResultadoOperacao armazenar1Vaga(int valor) {
		if (!valorValido(valor)) {
			return ResultadoOperacao.FORADAFAIXA;
		}
		for (int i = 0; i < tamanho; i++) {
			if (dados[i] == vaga) {
				return armazenar(valor, i);
			}
		}
		return ResultadoOperacao.INEXISTENTE;
	}

	/** Remove da última posição ocupada, procurando do fim para o início. */
	public ResultadoOperacao removerUltima() {
		for (int i = tamanho - 1; i >= 0; i--) {
			if (dados[i] != vaga) {
				return excluir(i);
			}
		}
		return ResultadoOperacao.INEXISTENTE;
	}

	public void limparVetor() {
		for (int i = 0; i < tamanho; i++) {
			dados[i] = vaga;
		}
	}

	public int getTamanho() {
		return tamanho;
	}
}
