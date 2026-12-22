package ed.view;

import ed.tad.Pilha;

/**
 * Exemplo de uso da pilha: confere se parênteses, colchetes e chaves fecham na
 * ordem certa, como faz um compilador.
 */
public class Delimitadores {

	public static boolean confere(String expressao) {
		Pilha pilha = new Pilha(expressao.length());
		for (int i = 0; i < expressao.length(); i++) {
			char c = expressao.charAt(i);
			if (abre(c)) {
				pilha.push(c);
			} else if (fecha(c)) {
				// quem fecha precisa combinar com o último que abriu
				if (pilha.estaVazia() || !combina(pilha.pop(), c)) {
					return false;
				}
			}
		}
		return pilha.estaVazia();
	}

	private static boolean abre(char c) {
		return c == '(' || c == '[' || c == '{';
	}

	private static boolean fecha(char c) {
		return c == ')' || c == ']' || c == '}';
	}

	private static boolean combina(int a, char f) {
		return a == '(' && f == ')' || a == '[' && f == ']' || a == '{' && f == '}';
	}
}
