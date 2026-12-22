package ed.tad;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;

class AvlTreeTest {

	private static AvlTree arvore(int... ids) {
		AvlTree t = new AvlTree();
		for (int id : ids) {
			assertTrue(t.insert(no(id)));
		}
		return t;
	}

	private static AvlNode no(int id) {
		return new AvlNode(id, new Element(id, "e" + id));
	}

	/** Escreve a árvore como 44(17 62(50 78)). */
	private static String texto(AvlNode n) {
		if (n == null) {
			return "-";
		}
		if (n.getLeft() == null && n.getRight() == null) {
			return String.valueOf(n.getNodeId());
		}
		return n.getNodeId() + "(" + texto(n.getLeft()) + " " + texto(n.getRight()) + ")";
	}

	/** Percorre em ordem e confere, em cada nó, as profundidades e o balanço. */
	private static int profundidade(AvlNode n, List<Integer> ids) {
		if (n == null) {
			return 0;
		}
		int esquerda = profundidade(n.getLeft(), ids);
		ids.add(n.getNodeId());
		int direita = profundidade(n.getRight(), ids);
		assertEquals(esquerda, n.getLeftDepth());
		assertEquals(direita, n.getRightDepth());
		assertTrue(Math.abs(direita - esquerda) <= 1, "nó " + n.getNodeId() + " desbalanceado");
		return 1 + Math.max(esquerda, direita);
	}

	private static void confere(TreeSet<Integer> esperada, AvlTree t) {
		List<Integer> ids = new ArrayList<>();
		assertEquals(profundidade(t.getRoot(), ids), t.levels());
		assertEquals(new ArrayList<>(esperada), ids);
		assertEquals(esperada.size(), t.getQty());
	}

	@Test
	void estudoDeCasoCom62PedeRotacaoDupla() {
		AvlTree t = arvore(44, 17, 78, 50, 88);
		assertTrue(t.getRotations().isEmpty());
		t.insert(no(62));
		assertEquals(List.of("rotação dupla à esquerda no nó 44"), t.getRotations());
		assertEquals("50(44(17 -) 78(62 88))", texto(t.getRoot()));
	}

	@Test
	void estudoDeCasoCom92PedeRotacaoSimples() {
		AvlTree t = arvore(44, 17, 78, 50, 88);
		t.insert(no(92));
		assertEquals(List.of("rotação simples à esquerda no nó 44"), t.getRotations());
		assertEquals("78(44(17 50) 88(- 92))", texto(t.getRoot()));
	}

	@Test
	void rotacoesADireita() {
		AvlTree t = arvore(30, 20, 10);
		assertEquals(List.of("rotação simples à direita no nó 30"), t.getRotations());
		assertEquals("20(10 30)", texto(t.getRoot()));
		t = arvore(30, 10, 20);
		assertEquals(List.of("rotação dupla à direita no nó 30"), t.getRotations());
		assertEquals("20(10 30)", texto(t.getRoot()));
	}

	@Test
	void valoresDaFigura1FicamBalanceados() {
		AvlTree t = arvore(10, 12, 16, 7, 19, 5, 22, 8, 20);
		TreeSet<Integer> esperada = new TreeSet<>(List.of(10, 12, 16, 7, 19, 5, 22, 8, 20));
		confere(esperada, t);
		assertEquals(4, t.levels());
	}

	@Test
	void recusaIdRepetido() {
		AvlTree t = arvore(44, 17, 78);
		assertFalse(t.insert(no(17)));
		assertEquals(3, t.getQty());
	}

	@Test
	void removeARaizComDoisFilhos() {
		AvlTree t = arvore(20, 10, 30);
		AvlNode removido = t.deleteNodeById(20);
		assertEquals(20, removido.getNodeId());
		assertNull(removido.getLeft());
		assertNull(removido.getRight());
		assertEquals("10(- 30)", texto(t.getRoot()));
		assertEquals(2, t.getQty());
	}

	@Test
	void remocaoPodePedirMaisDeUmaRotacao() {
		AvlTree t = arvore(50, 25, 75, 10, 30, 60, 80, 5, 15, 27, 55, 1);
		t.deleteNodeById(80);
		assertEquals(2, t.getRotations().size());
		confere(new TreeSet<>(List.of(50, 25, 75, 10, 30, 60, 5, 15, 27, 55, 1)), t);
	}

	@Test
	void esvaziaEVoltaAInserir() {
		AvlTree t = arvore(1, 2, 3);
		t.deleteNodeById(2);
		t.deleteNodeById(1);
		t.deleteNodeById(3);
		confere(new TreeSet<>(), t);
		assertNull(t.deleteNodeById(3));
		assertNull(t.smallerValue());
		t.insert(no(9));
		assertEquals(9, t.biggerValue().getNodeId());
	}

	@Test
	void ordemCrescenteNaoDegeneraAArvore() {
		AvlTree t = new AvlTree();
		for (int i = 1; i <= 1023; i++) {
			t.insert(no(i));
		}
		assertEquals(10, t.levels());
	}

	@Test
	void seComportaComoOConjuntoOrdenadoDoJava() {
		Random random = new Random(1);
		for (int faixa : new int[] { 12, 60, 300 }) {
			AvlTree t = new AvlTree();
			TreeSet<Integer> esperada = new TreeSet<>();
			for (int i = 0; i < 10000; i++) {
				int id = random.nextInt(faixa);
				if (random.nextBoolean()) {
					assertEquals(esperada.add(id), t.insert(no(id)));
					assertTrue(t.getRotations().size() <= 1);
				} else {
					AvlNode removido = t.deleteNodeById(id);
					assertEquals(esperada.remove(id), removido != null);
				}
				assertEquals(esperada.contains(id), t.findNodeById(id)[1] != null);
				confere(esperada, t);
			}
		}
	}
}
