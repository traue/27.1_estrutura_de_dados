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

	private static String linha(HashTable t, int i) {
		String l = t.printTable().lines().skip(i).findFirst().get();
		return l.substring(l.indexOf("---") + 4);
	}

	@Test
	void quemColideEntraNaArvoreDaPosicao() {
		HashTable t = tabela(8, 34, 18, 50, 26, 42, 27);
		assertEquals("34 (18 (-, 26), 50 (42, -))", linha(t, 2));
		assertEquals("27", linha(t, 3));
		assertEquals("vazia", linha(t, 4));
		assertEquals(ELEMENT_REPEATED, t.insert(e(42)));
		assertEquals(6, t.getQty());
	}

	@Test
	void removeComDoisFilhosUmENenhum() {
		HashTable t = tabela(8, 34, 18, 50, 26, 42);
		assertEquals("e34", t.remove(34).getName());
		assertEquals("26 (18, 50 (42, -))", linha(t, 2));
		assertEquals("e50", t.remove(50).getName());
		assertEquals("26 (18, 42)", linha(t, 2));
		t.remove(18);
		t.remove(26);
		t.remove(42);
		assertEquals("vazia", linha(t, 2));
		assertNull(t.remove(42));
		assertEquals(0, t.getQty());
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
