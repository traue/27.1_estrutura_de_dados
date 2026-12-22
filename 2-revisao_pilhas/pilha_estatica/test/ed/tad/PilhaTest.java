package ed.tad;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PilhaTest {

	@Test
	void oUltimoAEntrarEOPrimeiroASair() {
		Pilha p = new Pilha(3);
		assertTrue(p.estaVazia());
		p.push(12);
		p.push(45);
		p.push(7);
		assertTrue(p.estaCheia());
		assertEquals(7, p.pop());
		assertEquals(45, p.pop());
		assertEquals(12, p.pop());
		assertTrue(p.estaVazia());
	}

	@Test
	void cheiaRecusaNovoElementoSemPerderOTopo() {
		Pilha p = new Pilha(1);
		p.push(12);
		p.push(45);
		assertEquals(12, p.pop());
		assertTrue(p.estaVazia());
	}

	@Test
	void popEmPilhaVaziaNaoEstragaAPilha() {
		Pilha p = new Pilha(2);
		assertEquals(-1, p.pop());
		p.push(12);
		assertEquals(12, p.pop());
	}
}
