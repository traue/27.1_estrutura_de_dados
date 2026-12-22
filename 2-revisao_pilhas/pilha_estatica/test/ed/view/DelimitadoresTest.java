package ed.view;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DelimitadoresTest {

	@ParameterizedTest
	@ValueSource(strings = { "", "a+b", "{[a+b]*(c-d)}", "((a+b)*c)" })
	void aceitaOQueFechaNaOrdem(String expressao) {
		assertTrue(Delimitadores.confere(expressao));
	}

	@ParameterizedTest
	@ValueSource(strings = { "(a+[b*c)-d]", "((a+b)*c", "(a+b)*c)", ")", "[" })
	void recusaOQueNaoFecha(String expressao) {
		assertFalse(Delimitadores.confere(expressao));
	}
}
