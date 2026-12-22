package ed.tad;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

class ListaDuplamenteLigadaCircularTest {

	private static ListaDuplamenteLigadaCircular lista(int... ids) {
		ListaDuplamenteLigadaCircular l = new ListaDuplamenteLigadaCircular();
		for (int id : ids) {
			l.insereUltimo(new No(id));
		}
		return l;
	}

	/** Confere a volta completa nos dois sentidos e se ela fecha no início. */
	private static void confere(List<Integer> esperada, ListaDuplamenteLigadaCircular l) {
		assertEquals(esperada.size(), l.getQtd());
		assertEquals(esperada.isEmpty(), l.isEmpty());
		List<Integer> volta = new ArrayList<>();
		No e = l.getInicio();
		for (int i = 0; i < l.getQtd(); i++) {
			volta.add(e.getId());
			assertSame(e, e.getProximo().getAnterior());
			assertSame(e, e.getAnterior().getProximo());
			e = e.getProximo();
		}
		assertSame(l.getInicio(), e);
		assertEquals(esperada, volta);
	}

	@Test
	void insereERemoveNasPontas() {
		ListaDuplamenteLigadaCircular l = lista(1, 2, 3);
		l.insereInicio(new No(9));
		confere(List.of(9, 1, 2, 3), l);
		assertEquals(3, l.getUltimo().getId());
		assertEquals(9, l.removeInicio().getId());
		assertEquals(3, l.removeFim().getId());
		confere(List.of(1, 2), l);
		l.removeFim();
		l.removeFim();
		confere(List.of(), l);
		assertNull(l.removeInicio());
		assertNull(l.removeFim());
		assertNull(l.getUltimo());
	}

	@Test
	void insercaoHorariaOcupaAPosicaoInformada() {
		for (int pos = 1; pos <= 4; pos++) {
			ListaDuplamenteLigadaCircular l = lista(1, 2, 3, 4);
			assertTrue(l.insereHorario(new No(99), l.getPosHorario(l.getInicio(), pos)));
			List<Integer> esperada = new ArrayList<>(List.of(1, 2, 3, 4));
			esperada.add(pos - 1, 99);
			confere(esperada, l);
		}
	}

	@Test
	void insercaoAntihorariaOcupaAPosicaoInformada() {
		for (int pos = 1; pos <= 4; pos++) {
			ListaDuplamenteLigadaCircular l = lista(1, 2, 3, 4);
			assertTrue(l.insereAntihorario(new No(99), l.getPosAntiHorario(l.getInicio(), pos)));
			assertEquals(99, l.getPosAntiHorario(l.getInicio(), pos).getId());
			List<Integer> esperada = new ArrayList<>(List.of(1, 4, 3, 2));
			esperada.add(pos - 1, 99);
			for (int p = 1; p <= 5; p++) {
				assertEquals(esperada.get(p - 1), l.getPosAntiHorario(l.getInicio(), p).getId());
			}
		}
	}

	@Test
	void recusaPosicaoQueNaoExiste() {
		ListaDuplamenteLigadaCircular l = lista(1, 2);
		assertNull(l.getPosHorario(l.getInicio(), 0));
		assertNull(l.getPosHorario(l.getInicio(), 3));
		assertFalse(l.insereHorario(new No(9), null));
		assertFalse(l.insereAntihorario(new No(9), null));
		assertFalse(l.removeElemento(null));
		confere(List.of(1, 2), l);
	}

	@Test
	void buscaTerminaMesmoQuandoNaoEncontra() {
		ListaDuplamenteLigadaCircular l = lista(1, 2, 3);
		assertEquals(3, l.getElem(3).getId());
		assertNull(l.getElem(4));
		assertNull(lista().getElem(1));
	}

	@Test
	void seComportaComoAListaDoJava() {
		Random random = new Random(1);
		ListaDuplamenteLigadaCircular l = new ListaDuplamenteLigadaCircular();
		LinkedList<Integer> esperada = new LinkedList<>();
		for (int i = 0; i < 5000; i++) {
			int n = esperada.size();
			int p = 1 + random.nextInt(n + 1);
			No naPosicao = l.getPosHorario(l.getInicio(), p);
			switch (random.nextInt(6)) {
			case 0 -> {
				l.insereInicio(new No(i));
				esperada.addFirst(i);
			}
			case 1 -> {
				l.insereUltimo(new No(i));
				esperada.addLast(i);
			}
			case 2 -> {
				assertEquals(p <= n, l.insereHorario(new No(i), naPosicao));
				if (p <= n) {
					esperada.add(p - 1, i);
				}
			}
			case 3 -> {
				assertEquals(p <= n, l.removeElemento(naPosicao));
				if (p <= n) {
					assertEquals(esperada.remove(p - 1), naPosicao.getId());
				}
			}
			case 4 -> {
				No e = l.removeInicio();
				assertEquals(esperada.pollFirst(), e == null ? null : e.getId());
			}
			case 5 -> {
				No e = l.removeFim();
				assertEquals(esperada.pollLast(), e == null ? null : e.getId());
			}
			}
			confere(esperada, l);
		}
	}
}
