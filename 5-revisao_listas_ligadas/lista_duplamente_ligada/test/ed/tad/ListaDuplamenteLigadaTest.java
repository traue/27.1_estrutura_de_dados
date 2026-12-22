package ed.tad;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

class ListaDuplamenteLigadaTest {

	private static ListaDuplamenteLigada lista(int... valores) {
		ListaDuplamenteLigada l = new ListaDuplamenteLigada();
		for (int v : valores) {
			l.insereUltimo(new No("n" + v, v));
		}
		return l;
	}

	/** Confere os dois sentidos: a volta precisa ser a ida ao contrário. */
	private static void confere(List<Integer> esperada, ListaDuplamenteLigada l) {
		List<Integer> ida = new ArrayList<>();
		for (No e = l.getInicio(); e != null; e = e.getProximo()) {
			ida.add(e.getValor());
		}
		List<Integer> volta = new ArrayList<>();
		for (No e = l.getUltimo(); e != null; e = e.getAnterior()) {
			volta.add(e.getValor());
		}
		Collections.reverse(volta);
		assertEquals(esperada, ida);
		assertEquals(esperada, volta);
		assertEquals(esperada.size(), l.getQtd());
		assertEquals(esperada.isEmpty(), l.isEmpty());
	}

	private static Integer valor(No e) {
		if (e == null) {
			return null;
		}
		// quem sai da lista não pode continuar apontando para ela
		assertNull(e.getProximo());
		assertNull(e.getAnterior());
		return e.getValor();
	}

	@Test
	void removeInicioConservaORestoDaLista() {
		ListaDuplamenteLigada l = lista(1, 2, 3, 4);
		assertEquals(1, valor(l.removeInicio()));
		confere(List.of(2, 3, 4), l);
	}

	@Test
	void removeUltimoDesligaONoRemovido() {
		ListaDuplamenteLigada l = lista(1, 2, 3, 4);
		assertEquals(4, valor(l.removeUltimo()));
		confere(List.of(1, 2, 3), l);
	}

	@Test
	void insereNasPosicoesDosDoisSentidos() {
		ListaDuplamenteLigada l = lista(1, 2, 3);
		assertTrue(l.inserePosParaFim(2, new No("", 9)));
		confere(List.of(1, 9, 2, 3), l);
		assertTrue(l.inserePosParaInicio(2, new No("", 8)));
		confere(List.of(1, 9, 2, 8, 3), l);
		assertTrue(l.inserePosParaInicio(1, new No("", 7)));
		assertTrue(l.inserePosParaInicio(7, new No("", 6)));
		confere(List.of(6, 1, 9, 2, 8, 3, 7), l);
	}

	@Test
	void recusaPosicaoQueNaoExiste() {
		ListaDuplamenteLigada l = lista(1, 2, 3);
		for (int p : new int[] { -1, 0, 5 }) {
			assertFalse(l.inserePosParaFim(p, new No("", 9)));
			assertFalse(l.inserePosParaInicio(p, new No("", 9)));
		}
		for (int p : new int[] { -1, 0, 4 }) {
			assertNull(l.removePosParaFim(p));
			assertNull(l.removePosParaInicio(p));
			assertNull(l.getPosDoInicio(p));
			assertNull(l.getPosDoFim(p));
		}
		confere(List.of(1, 2, 3), l);
		assertNull(lista().removePosParaFim(1));
		assertNull(lista().removePosParaInicio(1));
	}

	@Test
	void buscaNosDoisSentidos() {
		ListaDuplamenteLigada l = new ListaDuplamenteLigada();
		l.insereUltimo(new No("primeiro", 5));
		l.insereUltimo(new No("meio", 7));
		l.insereUltimo(new No("último", 5));
		assertEquals("primeiro", l.getElemDoInicio(5).getNome());
		assertEquals("último", l.getElemDoFim(5).getNome());
		assertNull(l.getElemDoInicio(9));
		assertNull(l.getElemDoFim(9));
		assertNull(lista().getElemDoInicio(9));
	}

	@Test
	void seComportaComoAListaDoJava() {
		Random random = new Random(1);
		ListaDuplamenteLigada l = new ListaDuplamenteLigada();
		LinkedList<Integer> esperada = new LinkedList<>();
		for (int i = 0; i < 5000; i++) {
			int n = esperada.size();
			int p = 1 + random.nextInt(n + 1);
			No novo = new No("", i);
			switch (random.nextInt(8)) {
			case 0 -> {
				l.insereInicio(novo);
				esperada.addFirst(i);
			}
			case 1 -> {
				l.insereUltimo(novo);
				esperada.addLast(i);
			}
			case 2 -> {
				l.inserePosParaFim(p, novo);
				esperada.add(p - 1, i);
			}
			case 3 -> {
				l.inserePosParaInicio(p, novo);
				esperada.add(n + 1 - p, i);
			}
			case 4 -> assertEquals(esperada.pollFirst(), valor(l.removeInicio()));
			case 5 -> assertEquals(esperada.pollLast(), valor(l.removeUltimo()));
			case 6 -> assertEquals(p <= n ? esperada.remove(p - 1) : null, valor(l.removePosParaFim(p)));
			case 7 -> assertEquals(p <= n ? esperada.remove(n - p) : null, valor(l.removePosParaInicio(p)));
			}
			confere(esperada, l);
		}
	}
}
