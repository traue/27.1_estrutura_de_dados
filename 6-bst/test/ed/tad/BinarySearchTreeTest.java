package ed.tad;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;

class BinarySearchTreeTest {

	private static final int[] FIGURA_1 = { 45, 31, 67, 22, 33, 53, 78, 12, 32, 37, 49, 57, 80, 42, 47, 51, 64, 40 };

	private static BinarySearchTree arvore(int... ids) {
		BinarySearchTree t = new BinarySearchTree();
		for (int id : ids) {
			assertTrue(t.insert(no(id)));
		}
		return t;
	}

	private static Node no(int id) {
		return new Node(id, new Element(id, "e" + id));
	}

	private static Node no(char letra, Node esquerdo, Node direito) {
		Node n = no(letra);
		n.setLeft(esquerdo);
		n.setRight(direito);
		return n;
	}

	/** Captura o que um percurso escreve no console. */
	private static List<Integer> percurso(Consumer<Node> metodo, Node raiz) {
		PrintStream console = System.out;
		ByteArrayOutputStream saida = new ByteArrayOutputStream();
		System.setOut(new PrintStream(saida));
		try {
			metodo.accept(raiz);
		} finally {
			System.setOut(console);
		}
		List<Integer> ids = new ArrayList<>();
		for (String s : saida.toString().trim().split(" ")) {
			if (!s.isEmpty()) {
				ids.add(Integer.valueOf(s));
			}
		}
		return ids;
	}

	private static String letras(List<Integer> ids) {
		String s = "";
		for (int id : ids) {
			s += (char) id;
		}
		return s;
	}

	private static void emOrdem(Node n, List<Integer> ids) {
		if (n != null) {
			emOrdem(n.getLeft(), ids);
			ids.add(n.getId());
			emOrdem(n.getRight(), ids);
		}
	}

	/** Em ordem crescente e com a quantidade certa, a árvore continua sendo de busca. */
	private static void confere(TreeSet<Integer> esperada, BinarySearchTree t) {
		List<Integer> ids = new ArrayList<>();
		emOrdem(t.getRoot(), ids);
		assertEquals(new ArrayList<>(esperada), ids);
		assertEquals(esperada.size(), t.getQty());
	}

	private static TreeSet<Integer> ids(int... ids) {
		TreeSet<Integer> s = new TreeSet<>();
		for (int id : ids) {
			s.add(id);
		}
		return s;
	}

	@Test
	void montaEBuscaNaArvoreDaFigura1() {
		BinarySearchTree t = arvore(FIGURA_1);
		confere(ids(FIGURA_1), t);
		assertEquals(6, t.levels(t.getRoot()));
		assertEquals(67, t.findNodeById(53)[0].getId());
		assertEquals(53, t.findNodeById(53)[1].getId());
		assertNull(t.findNodeById(45)[0]);
		assertNull(t.findNodeById(100)[1]);
		assertEquals(12, t.smallerValue().getId());
		assertEquals(80, t.biggerValue().getId());
	}

	@Test
	void insereOs36EO38DaFigura3() {
		BinarySearchTree t = arvore(FIGURA_1);
		assertTrue(t.insert(no(36)));
		assertTrue(t.insertRecursive(no(38)));
		assertEquals(37, t.findNodeById(36)[0].getId());
		assertEquals(40, t.findNodeById(38)[0].getId());
		assertFalse(t.insert(no(36)));
		assertFalse(t.insertRecursive(no(38)));
		assertEquals(20, t.getQty());
	}

	@Test
	void caso1RemoveFolha() {
		BinarySearchTree t = arvore(FIGURA_1);
		assertEquals("e12", t.remove(12).getData().getName());
		assertNull(t.findNodeById(22)[1].getLeft());
		assertEquals(17, t.getQty());
	}

	@Test
	void caso2OFilhoFicaNoLugar() {
		BinarySearchTree t = arvore(FIGURA_1);
		t.remove(42);
		assertEquals(40, t.findNodeById(37)[1].getRight().getId());
		assertEquals(17, t.getQty());
	}

	@Test
	void caso3NoFilhoDireitoEntraOPredecessor() {
		BinarySearchTree t = arvore(FIGURA_1);
		t.remove(67);
		assertEquals(64, t.getRoot().getRight().getId());
		assertEquals(17, t.getQty());
	}

	@Test
	void caso3ConservaOFilhoDoSubstituto() {
		BinarySearchTree t = arvore(FIGURA_1);
		t.insert(no(60)); // fica à esquerda do 64, que vai substituir o 67
		Node removido = t.remove(67);
		assertNull(removido.getLeft());
		assertNull(removido.getRight());
		TreeSet<Integer> esperada = ids(FIGURA_1);
		esperada.add(60);
		esperada.remove(67);
		confere(esperada, t);
	}

	@Test
	void caso3NoFilhoEsquerdoEntraOSucessor() {
		BinarySearchTree t = arvore(50, 30, 70, 20, 40, 35, 37);
		t.remove(30);
		assertEquals(35, t.getRoot().getLeft().getId());
		confere(ids(50, 70, 20, 40, 35, 37), t);
	}

	@Test
	void caso4RemoveARaiz() {
		BinarySearchTree t = arvore(FIGURA_1);
		t.remove(45);
		assertEquals(42, t.getRoot().getId());
		assertEquals(17, t.getQty());

		t = arvore(50, 70);
		t.remove(50);
		assertEquals(70, t.getRoot().getId());
		t.remove(70);
		assertNull(t.getRoot());
		assertEquals(0, t.getQty());
		assertNull(t.remove(70));
	}

	@Test
	void percorreAArvoreDaFigura7() {
		Node raiz = no('A',
				no('B', no('D', null, null), null),
				no('C',
						no('E', null, no('G', null, null)),
						no('F', no('H', null, null), no('I', null, null))));
		BinarySearchTree t = new BinarySearchTree();
		assertEquals("ABDCEGFHI", letras(percurso(t::preOrderRecursive, raiz)));
		assertEquals("ABDCEGFHI", letras(percurso(t::preOrderIterative, raiz)));
		assertEquals("DBAEGCHFI", letras(percurso(t::inOrderRecursive, raiz)));
		assertEquals("DBAEGCHFI", letras(percurso(t::inOrderIterative, raiz)));
		assertEquals("DBGEHIFCA", letras(percurso(t::postOrderRecursive, raiz)));
		assertEquals("DBGEHIFCA", letras(percurso(t::postOrderIterative, raiz)));
	}

	@Test
	void percursosIterativosIguaisAosRecursivos() {
		Random random = new Random(1);
		for (int i = 0; i < 200; i++) {
			BinarySearchTree t = new BinarySearchTree();
			for (int j = random.nextInt(20); j > 0; j--) {
				t.insert(no(random.nextInt(50)));
			}
			Node raiz = t.getRoot();
			assertEquals(percurso(t::preOrderRecursive, raiz), percurso(t::preOrderIterative, raiz));
			assertEquals(percurso(t::inOrderRecursive, raiz), percurso(t::inOrderIterative, raiz));
			assertEquals(percurso(t::postOrderRecursive, raiz), percurso(t::postOrderIterative, raiz));
		}
	}

	@Test
	void seComportaComoOConjuntoOrdenadoDoJava() {
		Random random = new Random(1);
		BinarySearchTree t = new BinarySearchTree();
		TreeSet<Integer> esperada = new TreeSet<>();
		for (int i = 0; i < 20000; i++) {
			int id = random.nextInt(60);
			switch (random.nextInt(3)) {
			case 0 -> assertEquals(esperada.add(id), t.insert(no(id)));
			case 1 -> assertEquals(esperada.add(id), t.insertRecursive(no(id)));
			case 2 -> {
				Node removido = t.remove(id);
				assertEquals(esperada.remove(id), removido != null);
				if (removido != null) {
					assertEquals(id, removido.getId());
				}
			}
			}
			confere(esperada, t);
		}
	}
}
