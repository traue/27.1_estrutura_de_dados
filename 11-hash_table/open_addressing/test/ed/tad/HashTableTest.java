package ed.tad;

import static ed.tad.HashOperation.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class HashTableTest {

	private static Element e(int value) {
		return new Element(value, "e" + value, "");
	}

	private static void insere(HashTable t, int... values) {
		for (int v : values) {
			assertEquals(SUCCESS, t.insert(e(v)), "valor " + v);
		}
	}

	/** Escreve o vetor como - - 18 R 26 13 - -. */
	private static String texto(HashTable t) {
		return t.printTable().lines()
				.map(l -> l.substring(l.indexOf("--- ") + 4))
				.map(l -> l.equals("vazia") ? "-" : l.equals("REMOVIDO") ? "R" : l.split(" ")[0])
				.reduce((a, b) -> a + " " + b).get();
	}

	@Test
	void calculaOIndicePeloRestoDaDivisao() {
		HashTable t = new HashTable(28, Probing.LINEAR);
		insere(t, 934, 906);
		assertEquals(10, t.findElement(934));
		assertEquals(11, t.findElement(906)); // colidiu com o 934
	}

	@Test
	void exemploDaRemocaoComMarca() {
		HashTable t = new HashTable(8, Probing.LINEAR);
		insere(t, 18, 27, 26, 13);
		assertEquals("- - 18 27 26 13 - -", texto(t));
		assertEquals("e27", t.remove(27).getName());
		assertEquals("- - 18 R 26 13 - -", texto(t));
		assertEquals(4, t.findElement(26));
		assertEquals(-1, t.findElement(34));
		assertEquals(-1, t.findElement(27));
		assertNull(t.getElementFromPosition(3));
		insere(t, 35);
		assertEquals("- - 18 35 26 13 - -", texto(t));
	}

	@Test
	void reaproveitaAMarcaSoDepoisDeProcurarRepetido() {
		HashTable t = new HashTable(8, Probing.LINEAR);
		insere(t, 18, 27, 26);
		t.remove(27);
		assertEquals(ELEMENT_REPEATED, t.insert(e(26)));
		assertEquals("- - 18 R 26 - - -", texto(t));
		assertEquals(2, t.getQty());
	}

	@Test
	void sondagemQuadraticaPodeNaoAcharVagaQueExiste() {
		HashTable t = new HashTable(8, Probing.QUADRATIC);
		insere(t, 18, 27, 14);
		assertEquals(TABLE_FULL, t.insert(e(26)));
		assertEquals("- - 18 27 - - 14 -", texto(t));
		assertEquals(1, t.getWaiting().size());
		t.remove(27);
		assertEquals("- - 18 26 - - 14 -", texto(t));
		assertTrue(t.getWaiting().isEmpty());
	}

	@Test
	void duploHashSaltaDeAcordoComOValor() {
		HashTable t = new HashTable(7, Probing.DOUBLE_HASH);
		insere(t, 14, 21); // h(21) = 0, já ocupado, e o salto é 1 + 21 MOD 6 = 4
		assertEquals(4, t.findElement(21));
	}

	@Test
	void lotadaUsaAFilaAuxiliarNaOrdemDeChegada() {
		HashTable t = new HashTable(3, Probing.LINEAR);
		insere(t, 1, 2, 3);
		assertEquals(TABLE_FULL, t.insert(e(4)));
		assertEquals(TABLE_FULL, t.insert(e(5)));
		assertEquals(ELEMENT_REPEATED, t.insert(e(4)));
		assertEquals(ELEMENT_REPEATED, t.insert(e(2)));
		assertEquals(-1, t.findElement(4));
		t.remove(2);
		assertTrue(t.findElement(4) >= 0);
		assertEquals(-1, t.findElement(5));
		assertEquals("[5 | e5]", t.getWaiting().toString());
		t.rehash();
		assertTrue(t.findElement(5) >= 0);
		assertEquals(4, t.getQty());
		assertEquals(7, t.getSize());
	}

	@Test
	void exemploDoRehashing() {
		HashTable t = new HashTable(8, Probing.LINEAR, 0.75);
		insere(t, 18, 27, 13, 26, 40, 48);
		assertEquals("40 48 18 27 26 13 - -", texto(t));
		assertEquals(0.75, t.loadFactor());
		insere(t, 55); // passa do limite
		assertEquals("- 18 - - 55 - 40 - - 26 27 - - 13 48 - -", texto(t));
		assertEquals(7.0 / 17, t.loadFactor());
	}

	@Test
	void eliminaAsMarcasNoMesmoTamanho() {
		HashTable t = new HashTable(8, Probing.LINEAR);
		insere(t, 18, 27, 26, 13);
		t.remove(18);
		t.remove(27);
		assertEquals("- - R R 26 13 - -", texto(t));
		t.clearMarks();
		assertEquals("- - 26 - - 13 - -", texto(t));
	}

	@Test
	void aceitaValorNegativo() {
		for (Probing probing : Probing.values()) {
			HashTable t = new HashTable(7, probing);
			insere(t, -3, 4, -10, Integer.MIN_VALUE);
			assertEquals(4, t.findElement(-3));
			assertTrue(t.findElement(-10) >= 0);
			assertEquals("e-10", t.remove(-10).getName());
		}
	}

	@ParameterizedTest
	@EnumSource(Probing.class)
	void crescendoSeComportaComoOMapaDoJava(Probing probing) {
		Random random = new Random(1);
		for (int inicial : new int[] { 2, 7, 8 }) {
			HashTable t = new HashTable(inicial, probing, probing == Probing.QUADRATIC ? 0.5 : 0.75);
			Map<Integer, Element> esperada = new HashMap<>();
			for (int i = 0; i < 20000; i++) {
				int value = random.nextInt(-400, 400);
				if (random.nextInt(100) < 55) {
					Element novo = e(value);
					boolean entrou = esperada.putIfAbsent(value, novo) == null;
					assertEquals(entrou ? SUCCESS : ELEMENT_REPEATED, t.insert(novo));
				} else {
					assertSame(esperada.remove(value), t.remove(value));
				}
				int p = t.findElement(value);
				assertSame(esperada.get(value), p == -1 ? null : t.getElementFromPosition(p));
				assertEquals(esperada.size(), t.getQty());
				assertTrue(t.getWaiting().isEmpty());
			}
			for (int value : esperada.keySet()) {
				assertSame(esperada.get(value), t.getElementFromPosition(t.findElement(value)));
			}
			assertTrue(t.getSize() < 10 * 800, "marcas demais fizeram a tabela crescer sem parar");
		}
	}

	@ParameterizedTest
	@EnumSource(Probing.class)
	void comTamanhoFixoNinguemSePerde(Probing probing) {
		Random random = new Random(1);
		HashTable t = new HashTable(11, probing);
		Map<Integer, Element> esperada = new HashMap<>(); // na tabela ou na fila
		for (int i = 0; i < 20000; i++) {
			int value = random.nextInt(25);
			if (random.nextInt(100) < 60) {
				Element novo = e(value);
				boolean entrou = esperada.putIfAbsent(value, novo) == null;
				assertEquals(!entrou, t.insert(novo) == ELEMENT_REPEATED);
			} else if (t.findElement(value) >= 0) {
				assertSame(esperada.remove(value), t.remove(value));
			} else {
				assertNull(t.remove(value));
			}
			assertEquals(esperada.size(), t.getQty() + t.getWaiting().size());
			for (Element w : t.getWaiting()) {
				assertSame(esperada.get(w.getValue()), w);
				assertEquals(-1, t.findElement(w.getValue()));
			}
		}
	}
}
