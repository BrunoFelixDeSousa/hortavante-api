# Guia de implementação do Hortavante API

O Hortavante API usa Java 25 e Quarkus 4.0.1. O cadastro inicial já usa a interface REST e os adaptadores PostgreSQL 18. O frontend consumirá os casos de uso pela API.

## Ponto de partida

O [Maven](../../pom.xml) configura Java, Quarkus REST JSON, CDI e Hibernate ORM com Panache. O código Java começa em `src/main/java/dev/brunofelix`.

| Pacote | O que existe hoje |
| --- | --- |
| [`identity`](../../src/main/java/dev/brunofelix/identity) | Domínio de usuário e perfil, portas específicas de entrada e saída, `AuthService` transacional, adaptadores Panache e recurso REST com DTOs separados. |
| [`tenancy`](../../src/main/java/dev/brunofelix/tenancy) | Domínio de empresa e vínculo, `RegisterTenantUseCase`, portas de persistência e adaptadores Panache. |
| [`shared`](../../src/main/java/dev/brunofelix/shared) | `Name`, a interface `IdGenerator` e uma implementação de UUID v7. |

O cadastro grava em uma transação a conta pendente, o perfil, a empresa ativa no plano Básico sem assinatura e o vínculo ativo com papel `admin`. Os [testes](../../src/test/java/dev/brunofelix) cobrem o domínio e o fluxo HTTP do cadastro com PostgreSQL. A emissão de sessões e as rotas de primeiro acesso estão planejadas.

Os demais módulos descritos no modelo de negócio são planejados e ainda não possuem pacotes implementados. Cada módulo é organizado por funcionalidade em domínio, aplicação, infraestrutura e apresentação, conforme necessário.

## Preparação do PostgreSQL

O Flyway aplica a [migração inicial](../../src/main/resources/db/migration/V1__identity_and_tenancy.sql) ao iniciar a aplicação; a geração de esquema pelo Hibernate está desativada. A migração cria as tabelas usadas no cadastro e os planos iniciais. Adicione migrações versionadas à medida que os módulos do [modelo relacional](../schema-db/schema.db.sql) forem implementados. Valide restrições, isolamento por tenant e rollback em PostgreSQL 18.

Se houver dados existentes a importar, faça o ensaio sobre uma cópia. Preserve autoria e referências, confira o mapeamento de usuários e vínculos, normalize documentos e SKUs e concilie os totais financeiros e os saldos por produto e lote antes de aplicar a carga.

## Implementação por dependência

1. **Identidade e empresas.** A partir do cadastro disponível, implementar confirmação de e-mail, login por empresa, emissão e revogação de sessões, recuperação de senha e autorização. Testar o isolamento e a proteção do último administrador ativo.
2. **Catálogo e parceiros.** Entregar categorias, produtos, clientes e fornecedores com normalização e validação no backend. Aplicar o limite comercial na criação ou reativação e restringir as consultas à empresa autorizada.
3. **Estoque, compras, vendas e financeiro.** Entregar lotes, ajustes e histórico de movimentos antes de implementar os fluxos comerciais. Cada operação final grava o documento, os movimentos de estoque e a conta na mesma transação. Testar estornos, concorrência pelo saldo e repetição de comandos.
4. **Produção e leituras.** Entregar culturas, lotes, leituras e custo unitário de produção. Na colheita, gravar o estado do lote, o saldo e a entrada de estoque em conjunto. Verificar rollback, repetição e conciliação com o estoque.
5. **Cobrança, administração e relatórios.** Sincronizar a assinatura por empresa, garantir a idempotência dos webhooks, isolar a administração global e produzir indicadores sobre os dados consolidados.

Use as [histórias](USER_STORIES.md) e as [regras de negócio](BUSINESS_RULES.md) como critérios de entrega. Consulte a [referência REST](REST_ENDPOINTS.md) para integrar o cliente, o [modelo de dados](DATA_MODEL.md) para persistência e as [integrações](INTEGRATIONS.md) para cobrança e entrega de e-mail.

## Frontend e homologação

A proposta para o frontend é Next.js com App Router em projeto próprio. O cliente usa a API para autenticação e operação de empresas. A interface apresenta os resultados das regras aplicadas no backend e pode validar entradas antecipadamente.

A homologação deve cobrir cadastro e recuperação, encerramento de sessões, isolamento entre empresas, acesso por papel, limites de plano, movimentos de estoque, conciliação financeira e colheita. Verifique também o fluxo de assinatura, o painel administrativo e os relatórios. Em ambiente de teste, confira tempos de resposta de consultas e relatórios, registros de falhas em autenticação, estoque e webhooks e a restauração do PostgreSQL.
