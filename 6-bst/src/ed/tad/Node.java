package ed.tad;

public class Node {

	private final int id;
	private final Element data;
	private Node left;
	private Node right;

	public Node(int id, Element data) {
		this.id = id;
		this.data = data;
	}

	public int getId() {
		return id;
	}

	public Element getData() {
		return data;
	}

	public Node getLeft() {
		return left;
	}

	public void setLeft(Node left) {
		this.left = left;
	}

	public Node getRight() {
		return right;
	}

	public void setRight(Node right) {
		this.right = right;
	}
}
