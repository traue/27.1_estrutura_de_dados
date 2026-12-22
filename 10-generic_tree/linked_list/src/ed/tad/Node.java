package ed.tad;

/** Nó da árvore: os dados, o nível em que está (0 é o da raiz) e o próximo da lista. */
public class Node {

	private final String nodeId;
	private String nodeName;
	int level;
	Node next;

	public Node(String nodeId, String nodeName) {
		this.nodeId = nodeId;
		this.nodeName = nodeName;
	}

	public String getNodeId() {
		return nodeId;
	}

	public String getNodeName() {
		return nodeName;
	}

	public void setNodeName(String nodeName) {
		this.nodeName = nodeName;
	}

	public int getLevel() {
		return level;
	}

	public Node getNext() {
		return next;
	}

	@Override
	public String toString() {
		return nodeId + " | " + nodeName;
	}
}
