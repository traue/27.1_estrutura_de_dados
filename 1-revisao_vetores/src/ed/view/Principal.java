package ed.view;

import java.util.Random;
import java.util.Scanner;

import ed.tad.Vetor;

public class Principal {

	private static final Scanner sc = new Scanner(System.in);
	private static int minimo;
	private static int maximo;
	private static int vaga;

	public static void main(String[] args) {
		Vetor vetor = configura();
		int opc;
		do {
			System.out.println("""

					OPERAÇÕES NO VETOR
					[1] - Atribuir um valor a uma posição
					[2] - Alterar o valor de uma posição
					[3] - Remover o valor de uma posição
					[4] - Ler o conteúdo de uma posição
					[5] - Localizar um valor
					[6] - Inserir na primeira posição vaga
					[7] - Remover da última posição ocupada
					[8] - Imprimir o vetor
					[9] - Preencher com valores sorteados
					[0] - Encerrar""");
			opc = leInteiro("Opção: ");

			switch (opc) {
			case 1 -> {
				int valor = leInteiro("Valor: ");
				System.out.println(vetor.armazenar(valor, leInteiro("Posição: ")).msg);
			}
			case 2 -> {
				int valor = leInteiro("Novo valor: ");
				System.out.println(vetor.alterar(valor, leInteiro("Posição: ")).msg);
			}
			case 3 -> System.out.println(vetor.excluir(leInteiro("Posição a remover: ")).msg);
			case 4 -> {
				int posicao = leInteiro("Posição a ler: ");
				if (posicao < 0 || posicao >= vetor.getTamanho()) {
					System.out.println("O vetor vai da posição 0 à " + (vetor.getTamanho() - 1) + ".");
				} else {
					System.out.println("A posição " + posicao + " contém " + texto(vetor.ler(posicao)));
				}
			}
			case 5 -> localiza(vetor, leInteiro("Valor a localizar: "));
			case 6 -> System.out.println(vetor.armazenar1Vaga(leInteiro("Valor a inserir: ")).msg);
			case 7 -> System.out.println(vetor.removerUltima().msg);
			case 8 -> imprime(vetor);
			case 9 -> {
				sorteia(vetor);
				imprime(vetor);
			}
			}
		} while (opc != 0);
	}

	private static Vetor configura() {
		System.out.println("CONFIGURAÇÃO DO VETOR");
		int tamanho = leInteiro("Tamanho: ");
		while (tamanho <= 0) {
			tamanho = leInteiro("O tamanho precisa ser maior que zero: ");
		}
		minimo = leInteiro("Valor mínimo: ");
		maximo = leInteiro("Valor máximo: ");
		while (maximo < minimo) {
			maximo = leInteiro("O máximo não pode ser menor que " + minimo + ": ");
		}
		vaga = leInteiro("Valor que indica posição vaga: ");
		while (vaga >= minimo && vaga <= maximo) {
			vaga = leInteiro("Precisa ficar fora do intervalo de " + minimo + " a " + maximo + ": ");
		}
		int repete = leInteiro("Pode repetir valores? [1] sim [0] não: ");
		return new Vetor(tamanho, minimo, maximo, vaga, repete == 1 ? 1 : 0);
	}

	private static void localiza(Vetor vetor, int valor) {
		int[] res = vetor.localizar(valor, 0);
		if (res[0] == 0) {
			System.out.println("Valor não localizado.");
			return;
		}
		System.out.print(res[0] + " ocorrência(s). Posições: ");
		for (int i = 1; i <= res[0]; i++) {
			System.out.print(res[i] + " ");
		}
		System.out.println();
	}

	private static void imprime(Vetor vetor) {
		for (int i = 0; i < vetor.getTamanho(); i++) {
			System.out.println(i + " = " + texto(vetor.ler(i)));
		}
	}

	private static String texto(int valor) {
		return valor == vaga ? valor + " (vaga)" : String.valueOf(valor);
	}

	// sem repetição, um valor sorteado de novo deixa a posição vaga
	private static void sorteia(Vetor vetor) {
		Random random = new Random();
		vetor.limparVetor();
		for (int i = 0; i < vetor.getTamanho(); i++) {
			vetor.armazenar(random.nextInt(minimo, maximo + 1), i);
		}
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
