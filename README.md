# Academia FitMove

Projeto de Programação Orientada a Objetos em Java 17, desenvolvido nas etapas E1 a E4 pela equipe de Pedro André Aguirre e Yann Taveira.

O FitMove reúne o cadastro dos alunos, as matrículas, a cobrança de parcelas e as vendas de produtos de uma academia. A E4 liga essas operações a uma interface Swing e mantém os dados entre execuções. O projeto usa apenas a biblioteca padrão do Java.

## Divisão de tarefas

| Integrante | Etapas desenvolvidas |
| --- | --- |
| Pedro André Aguirre | E2 (Núcleo do domínio) e E4 (GUI e refatoração) |
| Yann Taveira | E1 (Proposta) e E3 (Persistência e organização) |

## Abrir no Windows

1. Clique com o botão direito no ZIP, escolha **Extrair tudo** e abra a pasta **FitMove_E4**.
2. Dê dois cliques em **Iniciar_FitMove.bat**. Se o Windows ocultar as extensões, o nome mostrado será **Iniciar_FitMove**.
3. A janela abre na aba **Alunos**. A base de exemplo da E3 tem 11 alunos, três planos, três produtos e uma matrícula de Ana Lima. A venda de um produto ou a inclusão de um aluno é salva automaticamente.

Para abrir o programa pronto, basta que o comando `java` esteja disponível em versão 17 ou superior. Para recompilar o código, use o JDK 17. No Prompt de Comando, veja a versão digitando `java -version` e, para o compilador, `javac -version`.

Em Linux ou macOS, abra o terminal **na pasta FitMove_E4** e execute `java -jar FitMove.jar`. O mesmo comando funciona no Windows.

## Teste rápido para o checkpoint

1. Em **Alunos**, clique em **Novo aluno**. Use o nome **Teste E4**, CPF **00000000099**, telefone **62999990099** e nascimento **05/04/2003**. Clique em **Salvar aluno**. Na base original, a lista passa de 11 para 12.
2. Busque **teste e4**. Selecione a linha para editar o telefone. O CPF identifica o aluno e fica bloqueado durante a edição.
3. Em **Matrículas e parcelas**, escolha **Teste E4** e o plano **Trimestral** de exemplo. Clique em **Matricular**. Na tabela inferior aparecem **três parcelas de R$ 90,00**. Selecione a primeira e clique em **Registrar pagamento**. Marque **Somente em aberto** para ver as duas restantes.
4. Em **Vendas**, escolha **Água**, clique em **Adicionar unidade** duas vezes e depois em **Concluir venda**. A venda aparece por **R$ 10,00**. Em **Produtos**, o estoque de água passa de **20 para 18**.
5. Feche e abra o FitMove. Busque o aluno, selecione sua matrícula e confira a parcela paga. A venda e o novo estoque também reaparecem. As quantidades e os valores deste roteiro consideram a primeira execução com a amostra original.

Para demonstrar a exceção personalizada, tente cadastrar outro aluno com o mesmo CPF. O aviso aparece no rodapé e o cadastro é recusado.

## Requisitos do domínio e telas

| Requisito | Onde demonstrar |
| --- | --- |
| RF01 · Cadastrar aluno | **Alunos** coleta nome, CPF, telefone e nascimento. |
| RF02 · Consultar e manter alunos | A busca aceita parte do nome. Selecione uma linha para alterar ou excluir. Alunos com histórico de matrícula são protegidos. |
| RF03 e RF04 · Tipos e gestão de planos | **Planos** cadastra planos mensais, trimestrais e diários. Selecione uma linha para reajustar o preço ou excluir um plano sem histórico. |
| RF05 e RF06 · Matrícula e geração de parcelas | **Matrículas e parcelas** associa aluno, plano e data. A matrícula gera os vencimentos e os valores. |
| RF07 · Calcular o valor por tipo | **Planos** exibe base, quantidade de parcelas e total calculado por cada subclasse de `Plano`. |
| RF08 · Registrar e consultar pagamentos | Selecione a matrícula e a parcela, registre o pagamento e filtre as parcelas em aberto. |
| RF09 · Produtos e vendas | **Produtos** cadastra preço e estoque. **Vendas** permite incluir várias unidades e produtos e registra a baixa em estoque. |
| RF10 · Relatórios | Consulte os alunos em ordem alfabética, as matrículas ativas em uma data, as parcelas em aberto de uma matrícula e o histórico de vendas. |

## Refatoração da E3 para a E4

### SRP — princípio da responsabilidade única

Na E3, `Principal` continha os cadastros de exemplo, coordenava a leitura e a gravação e imprimia a demonstração. Na E4, `DadosIniciais` monta a amostra e `SessaoFitMove` coordena o salvamento após cada operação válida. As telas coletam a entrada e atualizam as tabelas. As regras de CPF duplicado, pagamento e estoque continuam no domínio e nos serviços.

Por exemplo, o evento do botão de pagamento, na linha 108 de `src/fitmove/ui/PainelMatriculas.java`, usa o serviço da academia. A classe `Mensalidade` verifica se a parcela já foi paga.

```java
if (m != null && parcela != null && tela.alterar("Pagamento registrado.", () ->
        academia.registrarPagamento(m.getId(), parcela.getNumero()))) atualizarParcelas();
```

### DIP — princípio da inversão de dependência

Na E3, a coordenação da execução estava ligada diretamente à classe de CSV. Extraímos o contrato `RepositorioFitMove`. A sessão recebe esse contrato pelo construtor, e `Principal` escolhe a implementação `PersistenciaFitMove`. Para usar outra forma de armazenamento, uma nova classe pode implementar as mesmas operações.

Em `src/fitmove/aplicacao/SessaoFitMove.java`, a linha 16 declara o contrato e o método da linha 34 usa esse contrato para salvar.

```java
private final RepositorioFitMove repositorio;
```

```java
public void salvar() throws ErroPersistenciaException {
    repositorio.salvar(academia, caixa);
    pendente = false;
}
```

As linhas 26 e 28 de `src/fitmove/Principal.java` ligam a implementação à sessão.

```java
PersistenciaFitMove arquivo = new PersistenciaFitMove(ARQUIVO);
```

```java
SessaoFitMove sessao = new SessaoFitMove(arquivo);
```

## Decisões de projeto

### Por que `Plano` é uma classe abstrata

Os três tipos de plano compartilham código (id, tipo, duração, valor base e a regra de alterar o preço) e diferem em duas coisas, o número de parcelas e o cálculo do valor total. A classe abstrata guarda o que é comum e obriga cada subclasse a implementar `calcularValor()`. `PlanoMensal` e `PlanoDiaria` devolvem o valor base. `PlanoTrimestral` multiplica o valor base por três parcelas. Um plano novo entra como mais uma subclasse, sem mudar `Academia` nem `Matricula`.

### Por que `Cobravel` é uma interface

`Plano` e `Produto` não têm relação de herança, mas os dois podem ser cobrados. Uma classe abstrata comum não serviria, porque o plano tem duração e parcelas e o produto tem estoque. A interface expõe só o que a cobrança precisa, que é `calcularValor()`. Assim `Caixa.calcularTotal` soma qualquer lista de `Cobravel` com a chamada polimórfica, sem `instanceof` e sem conhecer a classe concreta.

### Por que `TipoPlano` é um enum com fábrica

A tela escolhe o tipo em uma lista e `TipoPlano.criar()` decide qual subclasse instanciar. Com isso a interface gráfica não contém `new PlanoMensal(...)` nem `switch` de tipos, e a regra de qual classe nasce de qual tipo fica no modelo.

### Por que `Matricula` guarda o valor contratado

Se o preço de um plano muda de R$ 90,00 para R$ 95,00, as matrículas já feitas continuam com o valor combinado na época. `Matricula` copia o total do plano no momento da criação e gera as parcelas a partir dessa cópia. O reajuste vale apenas para matrículas novas.

### Por que `Mensalidade` é composição de `Matricula`

A parcela não existe sem a matrícula. O construtor de `Mensalidade` é restrito ao pacote `modelo`, então só `Matricula` cria parcelas, e elas são geradas junto com a matrícula. No diagrama, essa relação aparece como composição. A relação entre `Academia` e `Aluno`, `Plano` e `Matricula` é agregação, porque a academia mantém as coleções, mas cada objeto tem sentido por si.

### Por que o dinheiro usa `BigDecimal`

Valores monetários em `double` acumulam erro de arredondamento. `BigDecimal` com duas casas, validado em `Validacao.preco`, mantém os centavos exatos. Na divisão em parcelas, a última recebe os centavos que sobram, e a soma das parcelas fecha sempre com o total.

### Por que existem duas exceções

`RegraNegocioException` é uma exceção verificada. O compilador obriga quem chama a tratar, e a interface gráfica captura todas em `PainelFitMove` e mostra a mensagem no rodapé, sem encerrar o programa. `ErroPersistenciaException` é separada porque uma falha de arquivo tem outro tratamento, com o botão de tentar salvar de novo e o aviso ao sair com pendências.

### Outras decisões

- `Validacao` é uma classe utilitária do pacote `modelo`. Ela concentra as checagens de código, nome e preço que várias entidades repetiam.
- Aluno e plano com histórico de matrícula não podem ser excluídos. A regra protege os registros que as parcelas e os relatórios usam.
- Em `Caixa.registrarVenda`, todos os itens e o estoque são validados antes de qualquer alteração. Uma venda inválida não deixa o estoque pela metade.
- A gravação do CSV usa um arquivo temporário que depois substitui o original. Se a gravação falhar no meio, a base anterior continua íntegra.

### Outros exemplos de orientação a objetos

| Conceito | Exemplo no código |
| --- | --- |
| Abstração, herança e sobrescrita | A linha 7 de `modelo/Plano.java` declara a classe abstrata. `PlanoMensal`, `PlanoTrimestral` e `PlanoDiaria` sobrescrevem `calcularValor()`. |
| Sobrecarga | Em `servico/Academia.java`, `buscarAluno(int)` busca por código na linha 39 e `buscarAluno(String)` busca por nome na linha 48. |
| Interface e polimorfismo | `Plano` e `Produto` implementam a interface da linha 5 de `modelo/Cobravel.java`. A linha 54 de `servico/Caixa.java` chama `item.calcularValor()` para cada item. |
| Exceções | A linha 32 de `servico/Academia.java` lança `RegraNegocioException` para CPF duplicado. A linha 74 de `ui/PainelFitMove.java` trata essa exceção. `ErroPersistenciaException` comunica falhas no arquivo. |

## Compilar e executar o código-fonte

Abra o terminal na pasta que contém `src` e `dados`. Execute **uma linha por vez**.

```text
javac --release 17 -encoding UTF-8 -d out -sourcepath src src/fitmove/Principal.java
java -cp out fitmove.Principal
```

Para consultar os totais pelo console, execute `java -jar FitMove.jar --console`. Para recriar o JAR depois da compilação, execute `jar --create --file FitMove.jar --main-class fitmove.Principal -C out .`.

## Arquivos e persistência

- `src/fitmove/modelo` contém as entidades. `servico` contém `Academia` e `Caixa`. Os pacotes `aplicacao`, `ui`, `persistencia` e `excecao` contêm a sessão, as telas, o acesso ao arquivo e as exceções.
- `diagrama/FitMove_E4.pdf` apresenta o UML em três páginas. `diagrama/FitMove_E4.puml` é a fonte editável em PlantUML.
- `dados/fitmove.csv` é um arquivo de texto UTF-8 com campos separados por ponto e vírgula. A letra inicial identifica aluno (`A`), plano (`P`), matrícula (`M`), produto (`R`) ou venda (`V`). Os textos dos cadastros usam Base64 URL-safe. As datas usam `aaaa-mm-dd` e os valores decimais usam ponto.
- A E4 lê a versão 1 da E3. Ao salvar, grava a versão 2, que acrescenta o total contratado ao registro de matrícula. Assim, se um plano passar de R$ 90,00 para R$ 95,00 por mês, as parcelas das matrículas antigas continuam com o preço contratado, inclusive após reabrir. Em registros da E3, o valor inicial é recuperado do plano que acompanha o arquivo.
- Se o arquivo estiver ausente, a aplicação cria a amostra inicial. Um arquivo inválido gera aviso e fica preservado. Se uma gravação falhar, o botão **Tentar salvar** grava a alteração pendente. A janela avisa se houver pendências ao sair.
- O FitMove grava em um arquivo temporário antes de substituir o CSV e reserva a base enquanto está aberta. Feche a janela antes de abrir outra instância sobre a mesma pasta.

## Entrega no repositório

Para a entrega final, a dupla deve informar o endereço do próprio repositório. Os commits e o envio no ambiente institucional fazem parte da entrega da equipe.
