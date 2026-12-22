package ed.view;

import java.util.Deque;
import java.util.Iterator;
import java.util.Scanner;
import java.util.concurrent.LinkedBlockingDeque;

/** Deque com as classes prontas do Java. */
public class Principal {

	private static final Scanner sc = new Scanner(System.in);
	static int tamanhoMax;
	static Deque<Integer> deque;

	public static void main(String[] args) {
		int tamanho = leInteiro("Tamanho máximo do deque: ");
		while (tamanho <= 0) {
			tamanho = leInteiro("O tamanho precisa ser maior que zero: ");
		}
		cria(tamanho);
		int opc;
		do {
			System.out.println("""

					DEQUE
					[1] - Inserir elemento no início
					[2] - Inserir elemento no final
					[3] - Remover elemento do início
					[4] - Remover elemento do final
					[5] - Ler elemento de uma posição
					[6] - Imprimir o deque
					[7] - Verificar se um texto é palíndromo
					[0] - Sair""");
			opc = leInteiro("Opção: ");

			switch (opc) {
			case 1 -> avisa(inserirNoInicio(leInteiro("Elemento: ")));
			case 2 -> avisa(inserirNoFim(leInteiro("Elemento: ")));
			case 3 -> mostra(removerDoInicio());
			case 4 -> mostra(removerDoFim());
			case 5 -> mostra(lerPosicao(leInteiro("Posição, a partir de 1: ")));
			case 6 -> System.out.println(deque);
			case 7 -> {
				System.out.print("Texto: ");
				sc.nextLine();
				System.out.println(Palindromo.palindromo(sc.nextLine()) ? "É palíndromo." : "Não é palíndromo.");
			}
			}
		} while (opc != 0);
	}

	static void cria(int tamanho) {
		tamanhoMax = tamanho;
		deque = new LinkedBlockingDeque<>(tamanho); // ArrayDeque também serve, mas não tem limite
	}

	static boolean inserirNoInicio(int v) {
		if (deque.size() == tamanhoMax) {
			return false;
		}
		deque.addFirst(v);
		return true;
	}

	static boolean inserirNoFim(int v) {
		if (deque.size() == tamanhoMax) {
			return false;
		}
		deque.addLast(v);
		return true;
	}

	static Integer removerDoInicio() {
		if (deque.isEmpty()) {
			return null;
		}
		return deque.removeFirst();
	}

	static Integer removerDoFim() {
		if (deque.isEmpty()) {
			return null;
		}
		return deque.removeLast();
	}

	// o deque não tem acesso por posição: é preciso percorrer
	static Integer lerPosicao(int posDesejada) {
		Iterator<Integer> it = deque.iterator();
		int posAtual = 0;
		while (it.hasNext()) {
			int v = it.next();
			posAtual++;
			if (posAtual == posDesejada) {
				return v;
			}
		}
		return null;
	}

	private static void avisa(boolean inseriu) {
		System.out.println(inseriu ? deque.toString() : "O deque já está cheio!");
	}

	private static void mostra(Integer v) {
		System.out.println(v == null ? "Não há elemento nessa posição." : "Elemento: " + v);
	}

	private static int leInteiro(String pergunta) {
		System.out.print(pergunta);
		while (!sc.hasNextInt()) {
			sc.next();
			System.out.print("Digite um número inteiro: ");
		}
		return sc.nextInt();
	}
}
