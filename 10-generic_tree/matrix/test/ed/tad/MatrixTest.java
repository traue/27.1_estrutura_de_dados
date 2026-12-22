package ed.tad;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MatrixTest {

	private Matrix t;

	/** A tabela da apostila. */
	@BeforeEach
	void monta() {
		t = new Matrix();
		t.insert("Raiz", "1");
		t.insert("Raiz", "2");
		t.insert("Raiz", "3");
		t.insert("1", "1.1");
		t.insert("1", "1.2");
		t.insert("2", "2.1");
		t.insert("3", "3.1");
		t.insert("3", "3.2");
	}

	/** Escreve a lista de impressão como Raiz:0 1:1 1.1:2. */
	private String lista() {
		String s = "";
		for (Node n = t.toList(); n != null; n = n.next) {
			s += n.nodeId + ":" + n.level + " ";
		}
		return s.trim();
	}

	@Test
	void montaAListaNaOrdemDeImpressao() {
		assertEquals("Raiz:0 1:1 1.1:2 1.2:2 2:1 2.1:2 3:1 3.1:2 3.2:2", lista());
	}

	@Test
	void consultas() {
		assertEquals("Raiz", t.findRoot());
		assertEquals(List.of("1", "2", "3"), t.childrenOf("Raiz"));
		assertEquals(List.of(), t.childrenOf("3.2"));
		assertEquals("3", t.parentOf("3.2"));
		assertNull(t.parentOf("Raiz"));
		assertEquals(0, t.depth("Raiz"));
		assertEquals(2, t.depth("3.2"));
		assertEquals(-1, t.depth("9"));
		assertEquals(2, t.subtreeDepth("Raiz"));
		assertEquals(1, t.subtreeDepth("3"));
		assertEquals(0, t.subtreeDepth("3.2"));
		assertEquals(3, t.find("1.1"));
		assertEquals(-1, t.find("Raiz"));
	}

	@Test
	void recusaPaiInexistenteEFilhoRepetido() {
		assertFalse(t.insert("9", "9.1"));
		assertFalse(t.insert("2", "1.1"));
		assertFalse(t.insert("2", "Raiz"));
		assertFalse(t.insert("2", "2"));
		assertTrue(t.insert("2.1", "2.1.1"));
		assertEquals(3, t.depth("2.1.1"));
	}

	@Test
	void removeASubarvoreInteira() {
		t.insert("1.1", "1.1.1");
		assertTrue(t.remove("1"));
		assertEquals("Raiz:0 2:1 2.1:2 3:1 3.1:2 3.2:2", lista());
		assertFalse(t.contains("1.1.1"));
		assertFalse(t.remove("Raiz"));
		assertFalse(t.remove("9"));
	}

	@Test
	void moveLevandoOsFilhosEEvitaCiclo() {
		assertTrue(t.move("3", "1.1"));
		assertEquals("Raiz:0 1:1 1.1:2 3:3 3.1:4 3.2:4 1.2:2 2:1 2.1:2", lista());
		assertFalse(t.move("1", "3.1"));
		assertFalse(t.move("1", "1"));
		assertFalse(t.move("1", "9"));
		assertFalse(t.move("Raiz", "2"));
		assertEquals("1.1", t.parentOf("3"));
	}

	@Test
	void tabelaVazia() {
		Matrix vazia = new Matrix();
		assertNull(vazia.findRoot());
		assertNull(vazia.toList());
		assertFalse(vazia.contains("Raiz"));
		vazia.print();
		assertTrue(vazia.insert("A", "B"));
		assertEquals("A", vazia.findRoot());
	}
}
