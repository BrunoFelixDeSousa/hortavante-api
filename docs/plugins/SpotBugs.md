# SpotBugs

O SpotBugs analisa o bytecode Java de produção em `target/classes` para detectar padrões de erro. O projeto executa o objetivo `spotbugs:check` na fase `verify`, com esforço máximo (`Max`) e limiar de alta confiança (`High`). Esse limiar determina a confiança da ferramenta no achado. O build falha se a checagem encontrar problemas dentro desse limiar. [Configuração no POM](../../pom.xml)

## Comando Maven

```bash
./mvnw -B compile spotbugs:check
```

## Referência

[Documentação do plugin Maven SpotBugs](https://spotbugs.github.io/spotbugs-maven-plugin/)
