package ed.tad;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GenericTreeTest {

	private GenericTree t;

	/** A árvore da apostila. */
	@BeforeEach
	void monta() {
		t = new GenericTree(new Node("Raiz", ""));
		String[][] linhas = { { "Raiz", "1" }, { "Raiz", "2" }, { "Raiz", "3" }, { "1", "1.1" }, { "1", "1.2" },
				{ "2", "2.1" }, { "3", "3.1" }, { "3", "3.2" } };
		for (String[] l : linhas) {
			assertTrue(t.insert(l[0], new Node(l[1], "")));
		}
	}

	/** Escreve a árvore como Raiz(1(1.1 1.2) 2) e confere o ponteiro para o pai. */
	private String texto(Node n) {
		if (n.child == null) {
			return n.getNodeId();
		}
		List<String> filhos = new ArrayList<>();
		for (Node filho : t.children(n)) {
			assertSame(n, filho.parent);
			filhos.add(texto(filho));
		}
		return n.getNodeId() + "(" + String.join(" ", filhos) + ")";
	}

	@Test
	void filhosFicamNaOrdemDeChegada() {
		assertEquals("Raiz(1(1.1 1.2) 2(2.1) 3(3.1 3.2))", texto(t.getRoot()));
	}

	@Test
	void consultas() {
		assertEquals("3", t.findNode("3.2").getParent().getNodeId());
		assertEquals(0, t.depth(t.getRoot()));
		assertEquals(2, t.depth(t.findNode("3.2")));
		assertEquals(2, t.subtreeDepth(t.getRoot()));
		assertEquals(1, t.subtreeDepth(t.findNode("2")));
		assertEquals(0, t.subtreeDepth(t.findNode("2.1")));
		assertNull(t.findNode("9"));
	}

	@Test
	void recusaPaiInexistenteEIdRepetido() {
		assertFalse(t.insert("9", new Node("9.1", "")));
		assertFalse(t.insert("2", new Node("1.1", "")));
		assertFalse(t.insert("2", new Node("Raiz", "")));
	}

	@Test
	void removePrimeiroMeioEUltimoIrmao() {
		assertTrue(t.remove("2"));
		assertEquals("Raiz(1(1.1 1.2) 3(3.1 3.2))", texto(t.getRoot()));
		assertTrue(t.remove("1"));
		assertEquals("Raiz(3(3.1 3.2))", texto(t.getRoot()));
		assertTrue(t.remove("3.2"));
		assertTrue(t.remove("3.1"));
		assertEquals("Raiz(3)", texto(t.getRoot()));
		assertFalse(t.remove("Raiz"));
		assertFalse(t.remove("9"));
	}

	@Test
	void moveLevandoOsFilhosEEvitaCiclo() {
		assertTrue(t.move("3", "1.1"));
		assertEquals("Raiz(1(1.1(3(3.1 3.2)) 1.2) 2(2.1))", texto(t.getRoot()));
		assertEquals(4, t.depth(t.findNode("3.2")));
		assertFalse(t.move("1", "3.1"));
		assertFalse(t.move("1", "1"));
		assertFalse(t.move("1", "9"));
		assertFalse(t.move("Raiz", "2"));
		assertEquals("Raiz(1(1.1(3(3.1 3.2)) 1.2) 2(2.1))", texto(t.getRoot()));
	}

	@Test
	void muitasMudancasNaoPerdemNenhumNo() {
		Random random = new Random(1);
		for (int i = 0; i < 40; i++) {
			t.insert("Raiz", new Node("n" + i, ""));
		}
		for (int i = 0; i < 3000; i++) {
			t.move("n" + random.nextInt(40), "n" + random.nextInt(40));
		}
		for (int i = 0; i < 40; i++) {
			assertNotNull(t.findNode("n" + i));
		}
		assertEquals(49, texto(t.getRoot()).split("[() ]+").length);
	}
}
