# 27.1_estrutura_de_dados

Código Java das estruturas estudadas em Estrutura de Dados II.

Prof. Thiago G. Traue

## Pastas

| Pasta | Estrutura | Apostila |
|---|---|---|
| [`1-revisao_vetores`](1-revisao_vetores) | Vetor | 0.1 |
| [`2-revisao_pilhas`](2-revisao_pilhas) | Pilha estática e pilha encadeada | 0.1 |
| [`3-revisao_filas`](3-revisao_filas) | Fila circular | 0.1 |
| [`4-revisao-deque`](4-revisao-deque) | Deque, com a interface `Deque` do Java | 0.1 |
| [`5-revisao_listas_ligadas`](5-revisao_listas_ligadas) | Lista ligada (duas implementações), duplamente ligada e duplamente ligada circular | 0.2 |
| [`6-bst`](6-bst) | Árvore binária de busca | 1 |
| [`7-avl`](7-avl) | Árvore AVL | 2 |
| [`8-b_tree`](8-b_tree) | Árvore B | 3 |
| [`9-b_plus_tree`](9-b_plus_tree) | Árvore B+ | 4 |
| [`10-generic_tree`](10-generic_tree) | Árvore genérica em vetor bidimensional, em lista encadeada e em grafo de listas | 5 |
| [`11-hash_table`](11-hash_table) | Tabela de dispersão com endereçamento aberto, com listas e com árvores | 6 |

Cada estrutura é um projeto independente, sempre com a mesma organização:

- `src/ed/tad`: a estrutura de dados;
- `src/ed/view`: a classe `Principal`, um menu no console para experimentar a estrutura;
- `test`: os testes, que também servem de exemplo de uso.

O deque não tem `src/ed/tad`, porque a estrutura vem pronta do Java.

## Como executar

É necessário o JDK 17 ou mais recente.

**Na IDE.** Importe a pasta do repositório como projeto Maven, abra a classe `Principal` da estrutura
desejada e execute.

**Só com o JDK.** Entre na pasta da estrutura, compile e execute:

```
cd 6-bst
javac -encoding UTF-8 -d bin -sourcepath src src/ed/view/Principal.java
java -cp bin ed.view.Principal
```

**Testes.** Com o Maven instalado, use `mvn test` na raiz do repositório para rodar todos, ou dentro da
pasta de uma estrutura para rodar só os dela.

## Convenções

Alguns detalhes mudam de um livro para outro. Aqui eles seguem as apostilas:

- **Fila circular:** `fim` guarda a próxima posição livre, e não a do último elemento.
- **AVL:** o fator de balanço é a profundidade da subárvore direita menos a da esquerda.
- **Árvores B e B+:** a ordem é o número máximo de filhos de uma página. Uma página de ordem 5 tem no
  máximo 4 chaves e, se não for a raiz, no mínimo 2.
- **Tabela de dispersão:** a posição é o resto da divisão do valor pelo tamanho da tabela. No
  endereçamento aberto, a posição de um elemento removido fica marcada como `REMOVIDO`, para não
  interromper as buscas.
