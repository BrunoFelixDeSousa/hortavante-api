# JaCoCo

O JaCoCo (Java Code Coverage) mede quais partes do código Java são executadas durante os testes e gera relatórios de cobertura.

## Execução no projeto

O Maven prepara o agente JaCoCo antes da execução dos testes, e o Surefire recebe os argumentos do agente por meio de `@{argLine}`. A extensão `quarkus-jacoco` está disponível para testes Quarkus e configurada para compartilhar o arquivo `target/jacoco.exec` com o agente. O Maven gera o relatório na fase `verify`. [Configuração no POM](../../pom.xml)

```bash
# Compila, executa os testes, gera o relatório e roda as validações do build.
./mvnw -B clean verify

# Gera novamente o relatório com os dados de uma execução anterior.
./mvnw -B jacoco:report@report
```

O percentual de cobertura é informativo. A execução de `jacoco:check` está comentada no POM.

## Arquivos gerados

| Arquivo | Descrição |
| --- | --- |
| `target/jacoco.exec` | Dados de execução coletados pelos testes. |
| `target/site/jacoco/index.html` | Relatório navegável por pacote, classe e método. |
| `target/site/jacoco/jacoco.xml` | Relatório em XML para importação por outras ferramentas. |
| `target/site/jacoco/jacoco.csv` | Contadores de cobertura em CSV. |

O relatório exclui classes em diretórios `dto`, `config` e `generated`, além de classes cujos nomes terminam em `Mapper` ou `Config`. Como o agente acumula dados, use `clean verify` para medir somente a execução atual.

## Métricas de cobertura

| Métrica | O que mede |
| --- | --- |
| Instructions | Instruções de bytecode executadas. |
| Branches | Caminhos percorridos em decisões como `if` e `switch`. |
| Lines | Linhas com pelo menos uma instrução executada. |
| Methods | Métodos com pelo menos uma instrução executada. |
| Classes | Classes com pelo menos um método executado. |
| Complexity | Caminhos independentes cobertos, estimados pela complexidade ciclomática. |

Se o relatório estiver ausente, confira se o Maven chegou à fase `verify` e se os testes produziram `target/jacoco.exec`. O comando `./mvnw -B test` coleta os dados dos testes. A geração automática do relatório ocorre em `verify`.

## Referência

[Documentação do JaCoCo para Maven](https://www.jacoco.org/jacoco/trunk/doc/maven.html)
