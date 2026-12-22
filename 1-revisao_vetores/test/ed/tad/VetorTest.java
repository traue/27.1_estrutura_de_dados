package ed.tad;

import static ed.tad.ResultadoOperacao.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

class VetorTest {

	private static final int VAGA = -1;

	private static Vetor vetor(int repete, int... valores) {
		Vetor v = new Vetor(valores.length, 0, 99, VAGA, repete);
		for (int i = 0; i < valores.length; i++) {
			if (valores[i] != VAGA) {
				assertEquals(BEMSUCEDIDA, v.armazenar(valores[i], i));
			}
		}
		return v;
	}

	private static int[] conteudo(Vetor v) {
		int[] c = new int[v.getTamanho()];
		for (int i = 0; i < c.length; i++) {
			c[i] = v.ler(i);
		}
		return c;
	}

	@Test
	void localizaTodasAsOcorrenciasMesmoComTodosOsValoresIguais() {
		assertArrayEquals(new int[] { 3, 0, 1, 2 }, vetor(1, 5, 5, 5).localizar(5, 0));
	}

	@Test
	void localizaApenasAsPrimeirasQuandoPedido() {
		int[] res = vetor(1, 5, 8, 5, 5).localizar(5, 2);
		assertArrayEquals(new int[] { 2, 0, 2 }, Arrays.copyOf(res, 3));
	}

	@Test
	void naoLocalizaValorAusenteNemForaDaFaixa() {
		Vetor v = vetor(1, 5, VAGA, 8);
		assertEquals(0, v.localizar(7, 0)[0]);
		assertEquals(0, v.localizar(VAGA, 0)[0]);
	}

	@Test
	void armazenaSoEmPosicaoVagaEComValorValido() {
		Vetor v = vetor(1, 5, VAGA, 8);
		assertEquals(PREVISTOOPERACAO, v.armazenar(9, 0));
		assertEquals(FORADAFAIXA, v.armazenar(100, 1));
		assertEquals(FORADASFRONTEIRAS, v.armazenar(9, 3));
		assertEquals(BEMSUCEDIDA, v.armazenar(9, 1));
		assertArrayEquals(new int[] { 5, 9, 8 }, conteudo(v));
	}

	@Test
	void semRepeticaoRecusaValorExistente() {
		Vetor v = vetor(0, 5, VAGA, 8);
		assertEquals(VALOREXISTENTE, v.armazenar(8, 1));
		assertEquals(VALOREXISTENTE, v.alterar(8, 0));
		assertEquals(VALOREXISTENTE, v.armazenar1Vaga(8));
		assertArrayEquals(new int[] { 5, VAGA, 8 }, conteudo(v));
	}

	@Test
	void alteraSoPosicaoOcupada() {
		Vetor v = vetor(1, 5, VAGA);
		assertEquals(PREVISTOOPERACAO, v.alterar(7, 1));
		assertEquals(BEMSUCEDIDA, v.alterar(7, 0));
		assertArrayEquals(new int[] { 7, VAGA }, conteudo(v));
	}

	@Test
	void excluiDistinguePosicaoInvalidaDePosicaoVaga() {
		Vetor v = vetor(1, 5, VAGA);
		assertEquals(FORADASFRONTEIRAS, v.excluir(2));
		assertEquals(FORADASFRONTEIRAS, v.excluir(-1));
		assertEquals(PREVISTOOPERACAO, v.excluir(1));
		assertEquals(BEMSUCEDIDA, v.excluir(0));
		assertArrayEquals(new int[] { VAGA, VAGA }, conteudo(v));
	}

	@Test
	void lerPosicaoInvalidaLancaExcecao() {
		assertThrows(IndexOutOfBoundsException.class, () -> vetor(1, 5).ler(1));
	}

	@Test
	void inserePrimeiraVagaERemoveUltimaOcupada() {
		Vetor v = vetor(1, 5, VAGA, 8, VAGA);
		assertEquals(BEMSUCEDIDA, v.armazenar1Vaga(6));
		assertEquals(BEMSUCEDIDA, v.removerUltima());
		assertArrayEquals(new int[] { 5, 6, VAGA, VAGA }, conteudo(v));
		assertEquals(INEXISTENTE, vetor(1, 5, 6).armazenar1Vaga(7));
		assertEquals(INEXISTENTE, vetor(1, VAGA, VAGA).removerUltima());
	}
}
