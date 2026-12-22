package ed.tad;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ListaLigadaTest {

	@Test
	void insereERemoveNoInicio() {
		ListaLigada l = new ListaLigada();
		l.push(new No("a", 1));
		l.push(new No("b", 2));
		l.push(new No("c", 3));
		assertEquals(3, l.pop().getValor());
		assertEquals(2, l.pop().getValor());
		assertEquals(1, l.pop().getValor());
		assertTrue(l.isEmpty());
		assertNull(l.pop());
	}

	@Test
	void noRemovidoSaiDesligadoDaLista() {
		ListaLigada l = new ListaLigada();
		l.push(new No("a", 1));
		l.push(new No("b", 2));
		assertNull(l.pop().getProximo());
		assertFalse(l.isEmpty());
	}
}
