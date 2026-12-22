package ed.tad;

/** Dado guardado em cada nó. */
public class Element {

	private int value;
	private String name;

	public Element(int value, String name) {
		this.value = value;
		this.name = name;
	}

	public int getValue() {
		return value;
	}

	public void setValue(int value) {
		this.value = value;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Override
	public String toString() {
		return value + " | " + name;
	}
}
