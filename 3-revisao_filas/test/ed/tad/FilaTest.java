package ed.tad;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.Random;

import org.junit.jupiter.api.Test;

class FilaTest {

	@Test
	void oPrimeiroAEntrarEOPrimeiroASair() {
		Fila f = new Fila(3);
		f.enqueue(12);
		f.enqueue(45);
		assertEquals(12, f.peek());
		assertEquals(12, f.dequeue());
		assertEquals(45, f.dequeue());
		assertNull(f.dequeue());
		assertNull(f.peek());
	}

	@Test
	void fimDaAVoltaNoVetor() {
		Fila f = new Fila(3);
		f.enqueue(1);
		f.enqueue(2);
		f.enqueue(3);
		assertEquals(0, f.getFim());
		assertTrue(f.isFull());
		assertEquals("OPS...: a fila já está cheia", f.enqueue(4));
		f.dequeue();
		f.enqueue(4);
		assertEquals("2 3 4 ", f.print());
		assertEquals(1, f.getInicio());
		assertEquals(1, f.getFim());
	}

	@Test
	void seComportaComoAFilaDoJava() {
		Random random = new Random(1);
		for (int capacidade = 1; capacidade <= 7; capacidade++) {
			Fila f = new Fila(capacidade);
			Queue<Integer> esperada = new ArrayDeque<>();
			for (int i = 0; i < 2000; i++) {
				if (random.nextInt(100) < 55) {
					f.enqueue(i);
					if (esperada.size() < capacidade) {
						esperada.add(i);
					}
				} else {
					assertEquals(esperada.poll(), f.dequeue());
				}
				assertEquals(esperada.size(), f.size());
				assertEquals(esperada.isEmpty(), f.isEmpty());
				assertEquals(esperada.size() == capacidade, f.isFull());
				assertEquals(esperada.peek(), f.peek());
			}
		}
	}
}
