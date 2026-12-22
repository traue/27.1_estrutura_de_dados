package ed.view;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DequeTest {

	@Test
	void entraESaiPelosDoisLados() {
		Principal.cria(5);
		Principal.inserirNoFim(7);
		Principal.inserirNoFim(33);
		Principal.inserirNoInicio(45);
		assertEquals("[45, 7, 33]", Principal.deque.toString());
		assertEquals(33, Principal.removerDoFim());
		assertEquals(45, Principal.removerDoInicio());
		assertEquals(7, Principal.removerDoInicio());
		assertNull(Principal.removerDoInicio());
		assertNull(Principal.removerDoFim());
	}

	@Test
	void respeitaOTamanhoInformado() {
		Principal.cria(12);
		for (int i = 1; i <= 12; i++) {
			assertTrue(Principal.inserirNoFim(i));
		}
		assertFalse(Principal.inserirNoFim(13));
		assertFalse(Principal.inserirNoInicio(13));
		assertEquals(12, Principal.deque.size());
	}

	@Test
	void lePorPosicaoSemRemover() {
		Principal.cria(3);
		Principal.inserirNoFim(12);
		Principal.inserirNoFim(45);
		assertEquals(12, Principal.lerPosicao(1));
		assertEquals(45, Principal.lerPosicao(2));
		assertNull(Principal.lerPosicao(3));
		assertNull(Principal.lerPosicao(0));
		assertEquals(2, Principal.deque.size());
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "a", "arara", "Socorram-me, subi no ônibus em Marrocos" })
	void reconhecePalindromo(String texto) {
		assertTrue(Palindromo.palindromo(texto));
	}

	@ParameterizedTest
	@ValueSource(strings = { "ab", "banana", "estrutura" })
	void recusaOQueNaoEPalindromo(String texto) {
		assertFalse(Palindromo.palindromo(texto));
	}
}
