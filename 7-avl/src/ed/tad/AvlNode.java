package ed.tad;

/**
 * Nó da AVL. Além dos filhos, guarda as profundidades dos dois ramos: um ramo
 * vazio tem profundidade 0 e um filho folha conta 1.
 */
public class AvlNode {

	private final int nodeId;
	private final Element data;
	private AvlNode left;
	private AvlNode right;
	private int leftDepth;
	private int rightDepth;

	public AvlNode(int id, Element data) {
		this.nodeId = id;
		this.data = data;
	}

	/** Fator de balanço: profundidade da direita menos a da esquerda. */
	public int getBalance() {
		return rightDepth - leftDepth;
	}

	public int maxDepth() {
		return Math.max(leftDepth, rightDepth);
	}

	public int getNodeId() {
		return nodeId;
	}

	public Element getData() {
		return data;
	}

	public AvlNode getLeft() {
		return left;
	}

	public void setLeft(AvlNode left) {
		this.left = left;
	}

	public AvlNode getRight() {
		return right;
	}

	public void setRight(AvlNode right) {
		this.right = right;
	}

	public int getLeftDepth() {
		return leftDepth;
	}

	public void setLeftDepth(int leftDepth) {
		this.leftDepth = leftDepth;
	}

	public int getRightDepth() {
		return rightDepth;
	}

	public void setRightDepth(int rightDepth) {
		this.rightDepth = rightDepth;
	}
}
