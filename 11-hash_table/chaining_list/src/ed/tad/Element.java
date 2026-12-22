package ed.tad;

/** Elemento guardado na tabela. O value é o identificador e não se repete. */
public class Element {

	private final int value;
	private String name;
	private String data;

	public Element(int value, String name, String data) {
		this.value = value;
		this.name = name;
		this.data = data;
	}

	public int getValue() {
		return value;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getData() {
		return data;
	}

	public void setData(String data) {
		this.data = data;
	}

	@Override
	public String toString() {
		String ret = value + " | " + name;
		if (data != null && !data.isEmpty()) {
			ret += " | " + data;
		}
		return ret;
	}
}
