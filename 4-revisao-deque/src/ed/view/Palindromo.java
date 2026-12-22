package ed.view;

import java.text.Normalizer;
import java.util.ArrayDeque;
import java.util.Deque;

/** Exemplo de uso do deque: compara as letras das duas pontas até o meio. */
public class Palindromo {

	/** Ignora maiúsculas, espaços, pontuação e acentos. */
	public static boolean palindromo(String texto) {
		Deque<Character> deque = new ArrayDeque<>();
		// separa cada acento da letra dele; o isLetterOrDigit descarta os acentos
		String separado = Normalizer.normalize(texto.toLowerCase(), Normalizer.Form.NFD);
		for (char c : separado.toCharArray()) {
			if (Character.isLetterOrDigit(c)) {
				deque.addLast(c);
			}
		}
		while (deque.size() > 1) {
			char a = deque.removeFirst();
			char b = deque.removeLast();
			if (a != b) {
				return false;
			}
		}
		return true;
	}
}
