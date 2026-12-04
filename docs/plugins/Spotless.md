# Spotless

O Spotless padroniza a formatação dos arquivos Java em `src/main/java` e `src/test/java`. O projeto usa o Google Java Format com o estilo `GOOGLE` e remove imports não utilizados. A opção `toggleOffOn` preserva trechos delimitados por `// spotless:off` e `// spotless:on`. [Configuração no POM](../../pom.xml)

## Comandos Maven

Execute na raiz do projeto.

```bash
# Verifica a formatação.
./mvnw -B spotless:check

# Corrige os arquivos fora do padrão.
./mvnw -B spotless:apply
```

Se a verificação indicar violações, execute `spotless:apply`, revise as alterações e repita `spotless:check`.

## Referência

[Documentação do Spotless para Maven](https://github.com/diffplug/spotless/tree/main/plugin-maven)
