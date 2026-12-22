package ed.tad;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

class ListaLigadaTest {

	private static ListaLigada lista(int... valores) {
		ListaLigada l = new ListaLigada();
		for (int v : valores) {
			l.enqueue(new No("n" + v, v));
		}
		return l;
	}

	private static List<Integer> conteudo(ListaLigada l) {
		List<Integer> c = new ArrayList<>();
		for (No e = l.getInicio(); e != null; e = e.getProximo()) {
			c.add(e.getValor());
		}
		return c;
	}

	@Test
	void funcionaComoFila() {
		ListaLigada l = lista(1, 2, 3);
		assertEquals(3, l.getFim().getValor());
		assertEquals(1, l.dequeue().getValor());
		assertEquals(List.of(2, 3), conteudo(l));
		l.dequeue();
		l.dequeue();
		assertTrue(l.isEmpty());
		assertNull(l.dequeue());
		assertNull(l.getFim());
	}

	@Test
	void furaFilaNoInicioNoMeioENoFim() {
		ListaLigada l = lista(1, 2, 3);
		assertTrue(l.inserePos(2, new No("x", 9)));
		assertTrue(l.inserePos(1, new No("y", 8)));
		assertTrue(l.inserePos(6, new No("z", 7)));
		assertEquals(List.of(8, 1, 9, 2, 3, 7), conteudo(l));
	}

	@Test
	void recusaPosicaoQueNaoExiste() {
		ListaLigada l = lista(1, 2, 3);
		assertFalse(l.inserePos(0, new No("x", 9)));
		assertFalse(l.inserePos(5, new No("x", 9)));
		assertNull(l.removePos(0));
		assertNull(l.removePos(4));
		assertFalse(lista().inserePos(2, new No("x", 9)));
		assertNull(lista().removePos(1));
		assertEquals(List.of(1, 2, 3), conteudo(l));
	}

	@Test
	void desistenciaReligaOsVizinhos() {
		ListaLigada l = lista(1, 2, 3);
		No e = l.removePos(2);
		assertEquals(2, e.getValor());
		assertNull(e.getProximo());
		assertEquals(List.of(1, 3), conteudo(l));
		assertEquals(3, l.removePos(2).getValor());
		assertEquals(1, l.getFim().getValor());
	}

	@Test
	void buscaPorValor() {
		ListaLigada l = lista(1, 2, 3);
		assertEquals("n3", l.getElem(3).getNome());
		assertNull(l.getElem(4));
		assertNull(lista().getElem(1));
	}

	@Test
	void seComportaComoAListaDoJava() {
		Random random = new Random(1);
		ListaLigada l = new ListaLigada();
		LinkedList<Integer> esperada = new LinkedList<>();
		for (int i = 0; i < 5000; i++) {
			int p = 1 + random.nextInt(esperada.size() + 2);
			boolean existe = p <= esperada.size();
			switch (random.nextInt(4)) {
			case 0 -> {
				l.enqueue(new No("", i));
				esperada.addLast(i);
			}
			case 1 -> {
				No e = l.dequeue();
				assertEquals(esperada.pollFirst(), e == null ? null : e.getValor());
			}
			case 2 -> {
				boolean cabe = p <= esperada.size() + 1;
				assertEquals(cabe, l.inserePos(p, new No("", i)));
				if (cabe) {
					esperada.add(p - 1, i);
				}
			}
			case 3 -> {
				No e = l.removePos(p);
				assertEquals(existe ? esperada.remove(p - 1) : null, e == null ? null : e.getValor());
			}
			}
			assertEquals(esperada, conteudo(l));
		}
	}
}
