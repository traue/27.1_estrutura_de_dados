package ed.tad;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PilhaTest {

	@Test
	void oUltimoAEntrarEOPrimeiroASair() {
		Pilha p = new Pilha();
		assertTrue(p.estaVazia());
		for (int i = 1; i <= 100; i++) {
			p.push(i);
		}
		for (int i = 100; i >= 1; i--) {
			assertFalse(p.estaVazia());
			assertEquals(i, p.pop());
		}
		assertTrue(p.estaVazia());
	}

	@Test
	void popEmPilhaVaziaNaoEstragaAPilha() {
		Pilha p = new Pilha();
		assertEquals(-1, p.pop());
		p.push(12);
		assertEquals(12, p.pop());
	}
}
