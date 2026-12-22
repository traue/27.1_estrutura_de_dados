package ed.tad;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GenericTreeTest {

	private GenericTree t;

	/** A árvore da apostila. Cada filho entra antes dos irmãos. */
	@BeforeEach
	void monta() {
		t = new GenericTree(new Node("Raiz", ""));
		String[][] linhas = { { "Raiz", "3" }, { "3", "3.2" }, { "3", "3.1" }, { "Raiz", "2" }, { "2", "2.1" },
				{ "Raiz", "1" }, { "1", "1.2" }, { "1", "1.1" } };
		for (String[] l : linhas) {
			assertTrue(t.insert(l[0], new Node(l[1], "")));
		}
	}

	private String lista() {
		String s = "";
		int n = 0;
		for (Node e = t.getRoot(); e != null; e = e.next) {
			s += e.getNodeId() + ":" + e.level + " ";
			n++;
		}
		assertEquals(n, t.getQty());
		return s.trim();
	}

	private static String ids(Iterable<Node> nodes) {
		String s = "";
		for (Node n : nodes) {
			s += n.getNodeId() + " ";
		}
		return s.trim();
	}

	@Test
	void listaFicaNaOrdemDeImpressao() {
		assertEquals("Raiz:0 1:1 1.1:2 1.2:2 2:1 2.1:2 3:1 3.1:2 3.2:2", lista());
	}

	@Test
	void consultas() {
		assertEquals("1 2 3", ids(t.children(t.getRoot())));
		assertEquals("3.1 3.2", ids(t.children(t.findNode("3"))));
		assertEquals("", ids(t.children(t.findNode("3.2"))));
		assertEquals("3", t.parent(t.findNode("3.2")).getNodeId());
		assertEquals("Raiz", t.parent(t.findNode("3")).getNodeId());
		assertNull(t.parent(t.getRoot()));
		assertEquals(2, t.subtreeDepth(t.getRoot()));
		assertEquals(1, t.subtreeDepth(t.findNode("2")));
		assertEquals(0, t.subtreeDepth(t.findNode("2.1")));
		assertNull(t.findNode("9"));
	}

	@Test
	void recusaPaiInexistenteEIdRepetido() {
		assertFalse(t.insert("9", new Node("9.1", "")));
		assertFalse(t.insert("2", new Node("1.1", "")));
		assertEquals(9, t.getQty());
	}

	@Test
	void removeASubarvoreInteira() {
		t.insert("1.1", new Node("1.1.1", ""));
		assertTrue(t.remove("1"));
		assertEquals("Raiz:0 2:1 2.1:2 3:1 3.1:2 3.2:2", lista());
		assertTrue(t.remove("3.2"));
		assertTrue(t.remove("3"));
		assertEquals("Raiz:0 2:1 2.1:2", lista());
		assertFalse(t.remove("Raiz"));
		assertFalse(t.remove("9"));
	}

	@Test
	void moveAjustaOsNiveisEEvitaCiclo() {
		assertTrue(t.move("3", "1.1"));
		assertEquals("Raiz:0 1:1 1.1:2 3:3 3.1:4 3.2:4 1.2:2 2:1 2.1:2", lista());
		assertTrue(t.move("3", "Raiz"));
		assertEquals("Raiz:0 3:1 3.1:2 3.2:2 1:1 1.1:2 1.2:2 2:1 2.1:2", lista());
		assertFalse(t.move("1", "1.2"));
		assertFalse(t.move("1", "1"));
		assertFalse(t.move("1", "9"));
		assertFalse(t.move("Raiz", "2"));
		assertEquals("Raiz:0 3:1 3.1:2 3.2:2 1:1 1.1:2 1.2:2 2:1 2.1:2", lista());
	}

	@Test
	void imprimeUmaSubarvoreSemOsIrmaos() {
		PrintStream console = System.out;
		ByteArrayOutputStream saida = new ByteArrayOutputStream();
		System.setOut(new PrintStream(saida));
		try {
			t.print(t.findNode("2"));
		} finally {
			System.setOut(console);
		}
		assertEquals("2 | \n    2.1 | \n", saida.toString().replace("\r", ""));
	}
}
