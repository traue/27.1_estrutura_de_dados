package ed.tad;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class BTreeTest {

	private static final int[] FIGURA_7 = { 10, 20, 30, 35, 40, 60, 62, 65, 70, 72, 75, 80, 85, 90, 45, 50 };

	private static BTree arvore(int ordem, int... chaves) {
		BTree t = new BTree(ordem);
		for (int chave : chaves) {
			assertTrue(t.insert(chave));
		}
		return t;
	}

	/** Escreve a árvore como [30]{[10, 20] [35, 40]}. */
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

	/** Confere lotação, quantidade de filhos e nível das folhas. Devolve a altura. */
	private static int confere(Page p, boolean raiz, int ordem, List<Integer> chaves) {
		int k = ordem - 1;
		assertTrue(p.keys.size() <= k, "página acima da lotação: " + p);
		assertTrue(p.keys.size() >= (raiz ? 1 : k / 2), "página abaixo do mínimo: " + p);
		if (p.isLeaf()) {
			chaves.addAll(p.keys);
			return 1;
		}
		assertEquals(p.keys.size() + 1, p.children.size());
		int altura = 0;
		for (int i = 0; i < p.children.size(); i++) {
			int a = confere(p.children.get(i), false, ordem, chaves);
			assertTrue(i == 0 || a == altura, "folhas em níveis diferentes");
			altura = a;
			if (i < p.keys.size()) {
				chaves.add(p.keys.get(i));
			}
		}
		return altura + 1;
	}

	private static void confere(TreeSet<Integer> esperada, BTree t, int ordem) {
		List<Integer> chaves = new ArrayList<>();
		if (t.getRoot() != null) {
			confere(t.getRoot(), true, ordem, chaves);
		}
		assertEquals(new ArrayList<>(esperada), chaves);
		assertEquals(esperada.size(), t.getQty());
	}

	@Test
	void figura3ComKImparSobeOCentralDosQueJaEstavam() {
		BTree t = arvore(6, 10, 20, 30, 40, 50);
		t.insert(35);
		assertEquals("[30]{[10, 20] [35, 40, 50]}", texto(t.getRoot()));
	}

	@Test
	void figuras4E5ComKParAChaveNovaParticipaDaEscolha() {
		BTree t = arvore(5, 10, 20, 30, 40);
		t.insert(35);
		assertEquals("[30]{[10, 20] [35, 40]}", texto(t.getRoot()));
		t = arvore(5, 10, 20, 30, 40);
		t.insert(25);
		assertEquals("[25]{[10, 20] [30, 40]}", texto(t.getRoot()));
	}

	@Test
	void figura6DivideAFolhaEOPaiRecebeAChave() {
		BTree t = arvore(5, 10, 20, 30, 35, 40, 45, 50);
		assertEquals("[30]{[10, 20] [35, 40, 45, 50]}", texto(t.getRoot()));
		t.insert(55);
		assertEquals("[30, 45]{[10, 20] [35, 40] [50, 55]}", texto(t.getRoot()));
	}

	@Test
	void figura8PropagaADivisaoAteARaiz() {
		BTree t = arvore(5, FIGURA_7);
		assertEquals("[30, 60, 70, 80]{[10, 20] [35, 40, 45, 50] [62, 65] [72, 75] [85, 90]}", texto(t.getRoot()));
		t.insert(55);
		assertEquals("[60]{[30, 45]{[10, 20] [35, 40] [50, 55]} [70, 80]{[62, 65] [72, 75] [85, 90]}}",
				texto(t.getRoot()));
	}

	@Test
	void figura10JuntaDuasPaginas() {
		BTree t = arvore(5, 10, 20, 30, 35, 40, 45, 50, 55);
		assertTrue(t.remove(40));
		assertEquals("[30]{[10, 20] [35, 45, 50, 55]}", texto(t.getRoot()));
	}

	@Test
	void figuras12E13TrocaPeloAntecessorEFazRotacao() {
		BTree t = arvore(5, 10, 20, 30, 35, 45, 50, 55, 25);
		assertEquals("[30]{[10, 20, 25] [35, 45, 50, 55]}", texto(t.getRoot()));
		t.remove(30);
		assertEquals("[25]{[10, 20] [35, 45, 50, 55]}", texto(t.getRoot()));
		t.remove(25);
		assertEquals("[35]{[10, 20] [45, 50, 55]}", texto(t.getRoot()));
	}

	@Test
	void buscaDevolveAPaginaDaChave() {
		BTree t = arvore(5, FIGURA_7);
		assertEquals("[62, 65]", t.find(65).toString());
		assertSame(t.getRoot(), t.find(70));
		assertNull(t.find(71));
		assertNull(new BTree(3).find(1));
	}

	@Test
	void recusaChaveRepetidaERemocaoDeAusente() {
		BTree t = arvore(5, FIGURA_7);
		assertFalse(t.insert(60));
		assertFalse(t.insert(45));
		assertFalse(t.remove(46));
		assertFalse(new BTree(3).remove(1));
		assertEquals(FIGURA_7.length, t.getQty());
	}

	@Test
	void ordemMinimaETres() {
		assertThrows(IllegalArgumentException.class, () -> new BTree(2));
	}

	@ParameterizedTest
	@ValueSource(ints = { 3, 4, 5, 6, 7, 8, 11 })
	void seComportaComoOConjuntoOrdenadoDoJava(int ordem) {
		Random random = new Random(ordem);
		BTree t = new BTree(ordem);
		TreeSet<Integer> esperada = new TreeSet<>();
		for (int i = 0; i < 12000; i++) {
			int chave = random.nextInt(200);
			// alterna fases em que a árvore cresce e fases em que ela encolhe
			boolean insere = random.nextInt(100) < (i / 2000 % 2 == 0 ? 70 : 30);
			if (insere) {
				assertEquals(esperada.add(chave), t.insert(chave));
			} else {
				assertEquals(esperada.remove(chave), t.remove(chave));
			}
			assertEquals(esperada.contains(chave), t.find(chave) != null);
			confere(esperada, t, ordem);
		}
		for (int chave : new ArrayList<>(esperada)) {
			assertTrue(t.remove(chave));
		}
		assertNull(t.getRoot());
		assertEquals(0, t.getQty());
	}
}
