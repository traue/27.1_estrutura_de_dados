package ed.tad;

import static ed.tad.HashOperation.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class HashTableTest {

	private static Element e(int value) {
		return new Element(value, "e" + value, "");
	}

	private static HashTable tabela(int size, int... values) {
		HashTable t = new HashTable(size);
		for (int v : values) {
			assertEquals(SUCCESS, t.insert(e(v)));
		}
		return t;
	}

	/** Linha de uma posição, só com os valores. */
	private static String linha(HashTable t, int i) {
		String l = t.printTable().lines().skip(i).findFirst().get();
		return l.substring(l.indexOf("---") + 4).replaceAll("\\[(-?\\d+) [^]]*\\]", "$1");
	}

	@Test
	void quemColideEntraNoFimDaLista() {
		HashTable t = tabela(8, 18, 27, 26, 34);
		assertEquals("18 -> 26 -> 34", linha(t, 2));
		assertEquals("27", linha(t, 3));
		assertEquals("vazia", linha(t, 4));
		assertEquals(ELEMENT_REPEATED, t.insert(e(34)));
		assertEquals(4, t.getQty());
	}

	@Test
	void removePrimeiroMeioEUltimoDaLista() {
		HashTable t = tabela(8, 18, 26, 34, 42);
		assertEquals("e26", t.remove(26).getName());
		assertEquals("18 -> 34 -> 42", linha(t, 2));
		t.remove(18); // estava no vetor: o 34 assume
		assertEquals("34 -> 42", linha(t, 2));
		t.remove(42);
		assertEquals("34", linha(t, 2));
		assertNull(t.remove(42));
		t.remove(34);
		assertEquals("vazia", linha(t, 2));
		assertEquals(0, t.getQty());
	}

	@Test
	void fatorDeCargaPodePassarDe1() {
		assertEquals(0.625, tabela(8, 1, 2, 3, 4, 5).loadFactor());
		assertEquals(2.0, tabela(2, 1, 2, 3, 4).loadFactor());
	}

	@Test
	void rehashingRecalculaOsIndices() {
		HashTable t = tabela(8, 18, 27, 13, 26, 40, 48, 55);
		t.rehash();
		assertEquals(17, t.getSize());
		assertEquals("18", linha(t, 1));
		assertEquals("55", linha(t, 4));
		assertEquals("26", linha(t, 9));
		assertEquals("48", linha(t, 14));
		assertEquals(7, t.getQty());
	}

	@ParameterizedTest
	@ValueSource(doubles = { 0, 1 })
	void seComportaComoOMapaDoJava(double limite) {
		Random random = new Random(1);
		HashTable t = new HashTable(8, limite);
		Map<Integer, Element> esperada = new HashMap<>();
		for (int i = 0; i < 20000; i++) {
			int value = random.nextInt(-200, 200);
			if (random.nextInt(100) < 55) {
				Element novo = e(value);
				boolean entrou = esperada.putIfAbsent(value, novo) == null;
				assertEquals(entrou ? SUCCESS : ELEMENT_REPEATED, t.insert(novo));
			} else {
				assertSame(esperada.remove(value), t.remove(value));
			}
			assertSame(esperada.get(value), t.findElement(value));
			assertEquals(esperada.size(), t.getQty());
			assertTrue(limite == 0 || t.loadFactor() <= limite);
		}
	}
}
