# Modelo de dados da Hortavante

O modelo relacional alvo está no [SQL](../schema-db/schema.db.sql), com representação em [DBML](../schema-db/schema.dbml) e [diagramas por domínio](../schema-db/diagrams.md). O SQL usa PostgreSQL 18. A [migração Flyway inicial](../../src/main/resources/db/migration/V1__identity_and_tenancy.sql) cria as tabelas de identidade e empresas usadas no cadastro. As tabelas de sessões e dos demais módulos fazem parte do modelo alvo.

## Identidade, tenants e acesso

| Tabela | Função e relacionamentos |
| --- | --- |
| `users` | Identidade global com e-mail normalizado e único, hash de senha, estado da conta, estado da confirmação do e-mail e data do último login. |
| `profiles` | Um perfil por usuário, com nome obrigatório e avatar opcional. |
| `plans` | Catálogo comercial em reais. As sementes definem Básico (`basico`), com 50 produtos e 2 usuários, e Profissional (`profissional`), com limites nulos para indicar uso ilimitado. |
| `tenants` | Empresa com dados de contato, plano e indicadores distintos de ativação da empresa e da assinatura. |
| `tenant_memberships` | Vínculo único por `(tenant_id, user_id)`. A desativação preserva autoria e sessões históricas. |
| `membership_roles` | Papéis do vínculo, com chave `(membership_id, role)` e valores `admin`, `operator` e `financial`. |
| `super_admins` | Privilégio global associado a uma conta. As operações com escopo de tenant continuam sujeitas às regras do respectivo vínculo. |
| `auth_sessions` | Sessão do usuário em um tenant ou em escopo global. Para escopo de tenant, uma chave estrangeira garante o vínculo para o par usuário–tenant. |
| `refresh_tokens` | Hash do token opaco e histórico de rotação. Cada token aponta para a sessão, e cada sucessor pertence à mesma sessão do seu predecessor. |
| `password_reset_tokens` | Hash de token opaco, com expiração e registro de consumo ou revogação. |

Os estados de conta são `PENDING`, `ACTIVE`, `BLOCKED` e `DISABLED`. O estado da confirmação de e-mail pode ser `PENDING`, `VERIFIED` ou `FAILED`. O modelo usa UUID v7 para novos objetos. No domínio Java, `Profile` é identificado por `userId` e `Membership` pelo par `tenantId` e `userId`. As chaves substitutas dessas tabelas ficam na persistência. Veja as [decisões de arquitetura](../ARCHITECTURE_DECISIONS.md) e os [fluxos de autenticação](AUTH_FLOWS.md).

## Catálogo, operação comercial e financeiro

| Tabela | Função e relacionamentos |
| --- | --- |
| `product_categories` | Categorias com nome único por tenant. Produtos podem existir sem categoria. |
| `products` | Cadastro com SKU opcional, único por tenant quando informado. Guarda unidade, preços, estoque mínimo e situação do produto. O saldo e a validade ficam nos lotes de estoque. |
| `customers`, `suppliers` | Parceiros por tenant. CPF ou CNPJ opcional, normalizado para dígitos e único no respectivo cadastro do tenant. |
| `sales`, `sale_items` | Vendas com status `open`, `completed` ou `cancelled`. Os itens preservam nome, unidade e preço e registram cada produto uma vez por venda. |
| `purchases`, `purchase_items` | Compras com status `open`, `received` ou `cancelled`. Os itens preservam nome, unidade e preço e registram cada produto uma vez por compra. |
| `financial_transactions` | Contas manuais, recebíveis de vendas ou pagáveis de compras. Cada venda ou compra pode originar no máximo uma conta. |

Quantidades usam até três casas decimais, preços unitários até quatro e totais monetários duas. O total de cada item é arredondado a duas casas. Uma venda concluída ou compra recebida exige total positivo. O cálculo do total do documento e a validação de itens e descontos ficam no caso de uso.

Contas persistem estados `pending`, `paid` ou `cancelled`. `overdue` é calculado na consulta quando uma conta pendente já venceu. No escopo atual, uma conta é quitada integralmente.

## Produção, estoque e leituras

| Tabela | Função e relacionamentos |
| --- | --- |
| `crops` | Cultura vinculada ao produto que entra no estoque após a colheita. Ciclo e rendimento estimado devem ser positivos quando informados. |
| `production_batches` | Ciclo com código único por tenant e estados `growing`, `harvested` ou `cancelled`. Registra o produto e a unidade de saída do plantio, datas, quantidades, perdas e custos. |
| `inventory_lots` | Lote físico por tenant e produto, com código, validade opcional, saldo e origem em lote de produção quando aplicável. O saldo do produto é a soma dos saldos dos seus lotes. |
| `stock_movements` | Razão imutável de entradas, saídas, ajustes e estornos. Registra delta assinado, autoria, lote, chave de operação e origem quando houver. |
| `technical_readings` | Medições vinculadas a lote de produção e autor. Ao menos uma medição é exigida. Quando presentes, pH deve estar entre 0 e 14, EC deve ser maior ou igual a zero e temperatura deve estar entre −50 e 80 °C. |

`germination_loss` é uma fração entre 0 e 1. `loss_quantity` é a quantidade perdida na colheita, limitada à quantidade plantada pelo esquema. Os campos representam medidas distintas. Uma colheita final registra data, quantidade positiva, entrada no estoque e saldo em uma única transação. O CMV unitário de produção é a soma dos custos do lote dividida pela quantidade colhida. Os custos do lote têm finalidade gerencial.

## Garantias do banco e dos casos de uso

- As chaves estrangeiras compostas com `tenant_id` protegem vínculos entre registros operacionais do mesmo tenant. A aplicação ainda deve filtrar as consultas pelo tenant autorizado e verificar vínculo, papel, situação da empresa e acesso comercial.
- Os gatilhos do SQL atualizam `updated_at` e impedem alteração ou exclusão de movimentos de estoque. Uma correção gera novo registro com referência ao movimento original.
- A chave de operação do estoque é única por tenant. A aplicação deve manter saldo e movimento na mesma transação e proteger disputas pelo saldo.
- Os índices parciais limitam o refresh a uma cadeia com um token aberto por sessão e a recuperação de senha a um token aberto por usuário. A aplicação controla expiração, consumo, revogação e duração da sessão.
- Limites de plano, preservação do último administrador ativo, total de documentos, magnitude do estorno e consistência das transições dependem dos casos de uso transacionais.

## Pontos em aberto no modelo alvo

A verificação de e-mail e os convites precisam de um desenho para emissão e consumo de credenciais. O esquema já registra o estado de verificação da conta. Billing precisa de vínculos com os identificadores Stripe e controle de eventos processados para atualizar, com idempotência, a projeção de plano e assinatura de cada empresa. Despesas globais do SaaS também aguardam persistência própria. Consulte as [regras de negócio](BUSINESS_RULES.md), as [integrações](INTEGRATIONS.md) e o [guia de implementação](MIGRATION_GUIDE.md).

O CMV histórico de vendas para o DRE exige uma regra de valorização do estoque e o registro do custo aplicado a cada saída. O preço de custo atual do produto pode mudar, e o item de venda guarda o preço praticado na venda.
