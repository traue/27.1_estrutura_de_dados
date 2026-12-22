package ed.tad;

/** Nó com três ponteiros: o pai, o primeiro filho e o próximo irmão. */
public class Node {

	private final String nodeId;
	private String nodeName;
	Node parent;
	Node child;
	Node sibling;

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

	public Node getParent() {
		return parent;
	}

	public Node getChild() {
		return child;
	}

	public Node getSibling() {
		return sibling;
	}

	@Override
	public String toString() {
		return nodeId + " | " + nodeName;
	}
}
