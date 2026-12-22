package ed.tad;

/** Nó da lista usada para imprimir a árvore: o identificador, o nível e o próximo. */
public class Node {

	final String nodeId;
	final int level; // 0 é o nível da raiz
	Node next;

	Node(String nodeId, int level) {
		this.nodeId = nodeId;
		this.level = level;
	}

	public String getNodeId() {
		return nodeId;
	}

	public int getLevel() {
		return level;
	}

	public Node getNext() {
		return next;
	}
}
