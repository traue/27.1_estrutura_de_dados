package ed.tad;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class BPlusTreeTest {

	private static final int[] FIGURA_1 = { 10, 20, 30, 35, 40, 50 };

	private static BPlusTree arvore(int ordem, int... chaves) {
		BPlusTree t = new BPlusTree(ordem);
		for (int chave : chaves) {
			assertTrue(t.insert(new Element(chave, "e" + chave)));
		}
		return t;
	}

	private static BPlusTree figura2() {
		BPlusTree t = arvore(5, 10, 20, 30, 35, 45, 50, 60, 62, 70, 75, 80, 90, 95, 40, 55);
		t.remove(95);
		return t;
	}

	/** Escreve a árvore como [30]{[10, 20] [30, 35, 40]}. */
	private static String texto(Page p) {
		if (p.isLeaf()) {
			return p.toString();
		}
		List<String> filhos = new ArrayList<>();
		for (Page filho : p.children) {
			filhos.add(texto(filho));
		}
		return p + "{" + String.join(" ", filhos) + "}";
	}

	private static int menor(Page p) {
		while (!p.isLeaf()) {
			p = p.children.get(0);
		}
		return p.keys.get(0);
	}

	/** Confere lotação, sinalizadores e nível das folhas. Devolve a altura. */
	private static int confere(Page p, boolean raiz, int ordem, List<Page> folhas) {
		int k = ordem - 1;
		assertTrue(p.keys.size() <= k, "página acima da lotação: " + p);
		assertTrue(p.keys.size() >= (raiz ? 1 : k / 2), "página abaixo do mínimo: " + p);
		if (p.isLeaf()) {
			assertEquals(p.keys.size(), p.elements.size());
			folhas.add(p);
			return 1;
		}
		assertTrue(p.elements.isEmpty(), "sinalizador não guarda dados");
		assertEquals(p.keys.size() + 1, p.children.size());
		int altura = confere(p.children.get(0), false, ordem, folhas);
		for (int i = 0; i < p.keys.size(); i++) {
			Page direita = p.children.get(i + 1);
			assertEquals(menor(direita), p.keys.get(i), "o sinalizador repete o menor valor à direita dele");
			assertEquals(altura, confere(direita, false, ordem, folhas), "folhas em níveis diferentes");
		}
		return altura + 1;
	}

	private static void confere(TreeMap<Integer, Element> esperada, BPlusTree t, int ordem) {
		List<Page> folhas = new ArrayList<>();
		if (t.getRoot() != null) {
			confere(t.getRoot(), true, ordem, folhas);
		}
		for (int i = 0; i < folhas.size(); i++) {
			assertSame(i + 1 < folhas.size() ? folhas.get(i + 1) : null, folhas.get(i).next);
		}
		List<Element> elementos = new ArrayList<>();
		for (Page folha : folhas) {
			elementos.addAll(folha.elements);
		}
		assertEquals(new ArrayList<>(esperada.values()), elementos);
		assertEquals(esperada.size(), t.getQty());
	}

	private static List<Integer> chaves(List<Element> elementos) {
		List<Integer> chaves = new ArrayList<>();
		for (Element e : elementos) {
			chaves.add(e.getValue());
		}
		return chaves;
	}

	@Test
	void naDivisaoOCentralFicaTambemNaFolhaDaDireita() {
		assertEquals("[30]{[10, 20] [30, 35, 40, 50]}", texto(arvore(5, FIGURA_1).getRoot()));
		BPlusTree t = arvore(5, FIGURA_1);
		t.insert(new Element(45, ""));
		assertEquals("[30, 40]{[10, 20] [30, 35] [40, 45, 50]}", texto(t.getRoot()));
	}

	@Test
	void entreSinalizadoresNaoHaRepeticao() {
		assertEquals("[60]{[30, 45]{[10, 20] [30, 35, 40] [45, 50, 55]} [70, 80]{[60, 62] [70, 75] [80, 90]}}",
				texto(figura2().getRoot()));
	}

	@Test
	void removerOMenorDaFolhaTrocaOSinalizador() {
		BPlusTree t = figura2();
		assertEquals("e45", t.remove(45).getName());
		assertEquals("[30, 50]{[10, 20] [30, 35, 40] [50, 55]}", texto(t.getRoot().children.get(0)));
	}

	@Test
	void emprestaDaEsquerdaEDaDireita() {
		BPlusTree t = arvore(5, 10, 20, 30, 40, 50, 15);
		assertEquals("[30]{[10, 15, 20] [30, 40, 50]}", texto(t.getRoot()));
		t.remove(50);
		t.remove(40);
		assertEquals("[20]{[10, 15] [20, 30]}", texto(t.getRoot()));
		t = arvore(5, 10, 20, 30, 40, 50);
		t.remove(10);
		assertEquals("[40]{[20, 30] [40, 50]}", texto(t.getRoot()));
	}

	@Test
	void juncaoPodeChegarARaiz() {
		BPlusTree t = figura2();
		t.remove(60);
		assertEquals("[30, 45, 62, 80]{[10, 20] [30, 35, 40] [45, 50, 55] [62, 70, 75] [80, 90]}",
				texto(t.getRoot()));
	}

	@Test
	void listaIntervaloPelasFolhas() {
		BPlusTree t = figura2();
		assertEquals(List.of(35, 40, 45, 50, 55, 60, 62), chaves(t.range(35, 62)));
		assertEquals(List.of(10, 20), chaves(t.range(0, 29)));
		assertEquals(List.of(), chaves(t.range(63, 69)));
		assertEquals(List.of(), chaves(t.range(91, 200)));
		assertEquals(List.of(), chaves(new BPlusTree(3).range(1, 9)));
	}

	@Test
	void buscaVaiAteAFolha() {
		BPlusTree t = figura2();
		assertEquals("e60", t.find(60).getName());
		assertEquals("e10", t.find(10).getName());
		assertNull(t.find(61));
		assertNull(new BPlusTree(3).find(1));
	}

	@Test
	void recusaChaveRepetidaERemocaoDeAusente() {
		BPlusTree t = figura2();
		assertFalse(t.insert(new Element(60, "outro")));
		assertEquals("e60", t.find(60).getName());
		assertNull(t.remove(61));
		assertNull(new BPlusTree(3).remove(1));
		assertEquals(14, t.getQty());
		assertThrows(IllegalArgumentException.class, () -> new BPlusTree(2));
	}

	@ParameterizedTest
	@ValueSource(ints = { 3, 4, 5, 6, 7, 8, 11 })
	void seComportaComoOMapaOrdenadoDoJava(int ordem) {
		Random random = new Random(ordem);
		BPlusTree t = new BPlusTree(ordem);
		TreeMap<Integer, Element> esperada = new TreeMap<>();
		for (int i = 0; i < 12000; i++) {
			int chave = random.nextInt(200);
			// alterna fases em que a árvore cresce e fases em que ela encolhe
			boolean insere = random.nextInt(100) < (i / 2000 % 2 == 0 ? 70 : 30);
			if (insere) {
				Element e = new Element(chave, "e" + i);
				assertEquals(esperada.putIfAbsent(chave, e) == null, t.insert(e));
			} else {
				assertSame(esperada.remove(chave), t.remove(chave));
			}
			assertSame(esperada.get(chave), t.find(chave));
			confere(esperada, t, ordem);
			if (i % 50 == 0) {
				int ate = chave + random.nextInt(60);
				assertEquals(new ArrayList<>(esperada.subMap(chave, true, ate, true).values()), t.range(chave, ate));
			}
		}
		for (int chave : new ArrayList<>(esperada.keySet())) {
			assertNotNull(t.remove(chave));
		}
		assertNull(t.getRoot());
		assertEquals(0, t.getQty());
	}
}
