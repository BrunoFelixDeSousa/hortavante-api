# Contrato REST — Hortavante API

O cadastro em `POST /api/v1/auth/signup` está disponível. As demais rotas abaixo descrevem a proposta para a API Quarkus. O [contrato da API](API_CONTRACT.md) descreve as convenções e responsabilidades do backend próprio. As [histórias](USER_STORIES.md), as [regras de negócio](BUSINESS_RULES.md) e o [modelo de dados](DATA_MODEL.md) dão contexto às operações.

---

## Convenções

- As rotas nas tabelas são relativas a `/api/v1`. Os blocos de payload usam valores descritivos para indicar o tipo de cada campo.
- Rotas autenticadas usam `Authorization: Bearer <JWT>`, salvo as exceções da tabela de autenticação e do webhook. `Todos` indica qualquer membro autorizado no tenant ou, para ações pessoais, a identidade autenticada.
- Em rotas de empresa, a sessão validada determina o tenant. As consultas e mutações restringem os registros a esse tenant e aplicam os papéis do vínculo ativo. Os [fluxos de autenticação](AUTH_FLOWS.md) descrevem as condições de acesso e o escopo global do CMS.
- Listagens paginadas aceitam `?page=0&size=20&sort=createdAt,desc`, conforme o recurso.
- Os exemplos de erro usam `{ "error": "mensagem", "code": "ERRO_CODE" }` com o status HTTP correspondente.

---

## 1. Autenticação (`/api/v1/auth`)

| Método | Endpoint | Auth | Descrição |
| -------- | ---------- | ------ | ----------- |
| POST | `/auth/signup` | Público | Cria conta pendente, perfil, tenant e vínculo do primeiro administrador |
| POST | `/auth/verify-email` | Credencial de verificação | Verifica o e-mail e ativa a conta |
| POST | `/auth/login` | Público | Valida credenciais e emite uma sessão no contexto autorizado |
| POST | `/auth/refresh` | Refresh token | Gira o refresh token e renova o token de acesso |
| POST | `/auth/logout` | Bearer | Revoga a sessão atual |
| POST | `/auth/forgot-password` | Público | Recebe e-mail e responde de forma uniforme |
| POST | `/auth/reset-password` | Token de recuperação | Recebe o token de uso único e a nova senha no corpo |
| POST | `/auth/change-password` | Bearer | Recebe a senha atual e a nova senha no corpo |

### POST `/auth/signup`

**Requisição**

```json
{
  "email": "string (max 255, formato email)",
  "password": "string (6–128 caracteres)",
  "fullName": "string (2-100 chars)",
  "companyName": "string (2-100 chars)"
}
```

**Resposta HTTP `201`**

```json
{ "message": "Conta criada com sucesso!" }
```

**Resposta HTTP `400` por campos inválidos**

```json
{ "error": "Dados de cadastro inválidos.", "code": "INVALID_SIGNUP" }
```

**Resposta HTTP `409`**

```json
{ "error": "Este e-mail já está cadastrado.", "code": "EMAIL_IN_USE" }
```

### POST `/auth/login`

**Requisição**

```json
{ "email": "string", "password": "string" }
```

**Resposta HTTP `200`**

```json
{
  "accessToken": "string",
  "refreshToken": "string",
  "user": {
    "id": "uuid",
    "email": "string",
    "fullName": "string",
    "tenantId": "uuid",
    "roles": ["admin"]
  }
}
```

O exemplo representa uma sessão de tenant já selecionado. A seleção entre múltiplos vínculos e o formato final da credencial de verificação de e-mail estão em aberto. A política de senha do cadastro é a referência proposta para troca e recuperação.

---

## 2. Perfil (`/api/v1/profile`)

| Método | Endpoint | Roles | Descrição |
|--------|----------|-------|-----------|
| GET | `/profile` | Todos | Retorna perfil do usuário autenticado |
| PUT | `/profile` | Todos | Atualiza nome do perfil |

### PUT `/profile`

**Requisição**

```json
{ "fullName": "string" }
```

**Resposta HTTP `200`**

```json
{ "userId": "uuid", "fullName": "string", "avatarUrl": "string?" }
```

---

## 3. Tenant / Empresa (`/api/v1/tenant`)

| Método | Endpoint | Roles | Descrição |
|--------|----------|-------|-----------|
| GET | `/tenant` | Todos | Retorna dados do tenant do usuário |
| PUT | `/tenant` | Admin | Atualiza dados do tenant |

### PUT `/tenant`

**Requisição**

```json
{
  "name": "string",
  "document": "string?",
  "email": "string?",
  "phone": "string?",
  "street": "string?",
  "addressNumber": "string?",
  "city": "string?",
  "state": "string?",
  "zipCode": "string?"
}
```

---

## 4. Usuários do Tenant (`/api/v1/users`)

| Método | Endpoint | Roles | Descrição |
|--------|----------|-------|-----------|
| GET | `/users` | Admin | Lista usuários do tenant com roles |
| POST | `/users/invite` | Admin | Convida novo usuário |
| PUT | `/users/{userId}/role` | Admin | Altera role do usuário |
| DELETE | `/users/{userId}` | Admin | Desativa o vínculo do usuário com o tenant e revoga suas sessões nesse contexto |

### POST `/users/invite`

**Requisição**

```json
{ "email": "string", "fullName": "string", "role": "admin | operator | financial" }
```

**Resposta proposta**

```json
{ "message": "Convite registrado" }
```

O formato de entrega e aceite do convite ainda depende do desenho de convites para contas novas e existentes. O cadastro inicial atribui `admin`, e a mudança de papel deve manter pelo menos um administrador ativo no tenant.

### PUT `/users/{userId}/role`

**Requisição**

```json
{ "role": "admin | operator | financial" }
```

### DELETE `/users/{userId}`

- O alvo deve ter vínculo com o tenant. O administrador só pode remover outro usuário e deve preservar pelo menos um administrador ativo.
- Conflito ao remover o último administrador: `409` com `{ "error": "Não é possível remover o último administrador", "code": "LAST_TENANT_ADMIN" }`.

---

## 5. Produtos (`/api/v1/products`)

| Método | Endpoint | Roles | Descrição |
|--------|----------|-------|-----------|
| GET | `/products` | Admin, Operator | Lista produtos do tenant |
| GET | `/products/{id}` | Admin, Operator | Detalhe do produto |
| POST | `/products` | Admin, Operator | Cria produto (verifica limite do plano) |
| PUT | `/products/{id}` | Admin, Operator | Atualiza produto |
| DELETE | `/products/{id}` | Admin, Operator | Exclui produto elegível, preservando referências de compras, vendas, produção e estoque |

### GET `/products`

Query params: `?active=true&sort=createdAt,desc&page=0&size=50`

### POST `/products`

**Requisição**

```json
{
  "name": "string (obrigatório)",
  "sku": "string? (único por tenant)",
  "unit": "string (default: 'un')",
  "costPrice": "number (>= 0)",
  "salePrice": "number (>= 0)",
  "minStock": "number (>= 0)",
  "categoryId": "uuid?"
}
```

**Resposta HTTP `409` por limite do plano**

```json
{ "error": "Limite de produtos do plano atingido", "code": "PRODUCT_LIMIT_REACHED" }
```

**Resposta HTTP `409` por SKU duplicado**

```json
{ "error": "SKU já cadastrado", "code": "SKU_IN_USE" }
```

O SKU fornecido é normalizado e único por tenant. Lote e validade pertencem ao inventário. A consulta de produto pode trazer `currentStock` calculado pela soma dos lotes.

---

## 6. Categorias de Produto (`/api/v1/product-categories`)

| Método | Endpoint | Roles | Descrição |
|--------|----------|-------|-----------|
| GET | `/product-categories` | Admin, Operator | Lista categorias |
| POST | `/product-categories` | Admin, Operator | Cria categoria |
| DELETE | `/product-categories/{id}` | Admin | Exclui (verifica refs em products) |

---

## 7. Clientes (`/api/v1/customers`)

| Método | Endpoint | Roles | Descrição |
|--------|----------|-------|-----------|
| GET | `/customers` | Admin, Operator | Lista clientes por nome |
| GET | `/customers/{id}` | Admin, Operator | Detalhe |
| POST | `/customers` | Admin, Operator | Cria (document único por tenant) |
| PUT | `/customers/{id}` | Admin, Operator | Atualiza |
| DELETE | `/customers/{id}` | Admin, Operator | Exclui cliente sem vendas vinculadas |

### POST `/customers`

```json
{
  "name": "string (obrigatório)",
  "document": "string?",
  "email": "string?",
  "phone": "string?",
  "address": "string?",
  "city": "string?",
  "state": "string?",
  "notes": "string?"
}
```

---

## 8. Fornecedores (`/api/v1/suppliers`)

| Método | Endpoint | Roles | Descrição |
|--------|----------|-------|-----------|
| GET | `/suppliers` | Admin, Operator | Lista fornecedores por nome |
| GET | `/suppliers/{id}` | Admin, Operator | Detalhe |
| POST | `/suppliers` | Admin, Operator | Cria (document único por tenant) |
| PUT | `/suppliers/{id}` | Admin, Operator | Atualiza |
| DELETE | `/suppliers/{id}` | Admin, Operator | Exclui fornecedor sem compras vinculadas |

---

## 9. Vendas (`/api/v1/sales`)

| Método | Endpoint | Roles | Descrição |
|--------|----------|-------|-----------|
| GET | `/sales` | Admin, Operator | Lista vendas com nome do cliente |
| GET | `/sales/{id}` | Admin, Operator | Detalhe da venda |
| GET | `/sales/{id}/items` | Admin, Operator | Itens da venda com dados do produto |
| POST | `/sales` | Admin, Operator | Cria venda completa (transacional) |
| POST | `/sales/{id}/cancel` | Admin, Operator | Cancela venda, estorna os movimentos de estoque e cancela a conta a receber pendente |

### POST `/sales`

**Requisição**

```json
{
  "customerId": "uuid?",
  "paymentMethod": "string? (dinheiro, pix, cartao_credito, cartao_debito, boleto)",
  "discount": "number (>= 0, default 0)",
  "notes": "string?",
  "items": [
    {
      "productId": "uuid",
      "quantity": "number (> 0)",
      "unitPrice": "number (>= 0)"
    }
  ]
}
```

O backend valida os itens, calcula os subtotais com arredondamento de duas casas e valida o total após o desconto. Gravar a venda `completed`, os itens, as saídas nos lotes e a conta a receber exige uma única transação. Boleto gera conta `pending` e pagamentos imediatos geram `paid` com data de pagamento. A política de alocação de lotes, o vencimento do boleto e o tratamento de forma de pagamento ausente ainda precisam ser definidos.

### POST `/sales/{id}/cancel`

A transação registra um estorno por saída original, cancela a conta pendente ligada por `sale_id` e marca a venda como `cancelled`. Repetir o comando não pode duplicar efeitos. Uma venda com conta já paga requer uma política de devolução financeira antes do cancelamento.

---

## 10. Compras (`/api/v1/purchases`)

| Método | Endpoint | Roles | Descrição |
|--------|----------|-------|-----------|
| GET | `/purchases` | Todos | Lista compras com nome do fornecedor |
| GET | `/purchases/{id}` | Todos | Detalhe |
| GET | `/purchases/{id}/items` | Todos | Itens da compra |
| POST | `/purchases` | Todos | Registra o recebimento da compra em uma transação |
| POST | `/purchases/{id}/cancel` | Todos | Cancela compra, estorna movimentos de estoque e cancela a conta a pagar pendente |

### POST `/purchases`

```json
{
  "supplierId": "uuid?",
  "invoiceNumber": "string?",
  "notes": "string?",
  "items": [
    {
      "productId": "uuid",
      "quantity": "number (> 0)",
      "unitPrice": "number (>= 0)"
    }
  ]
}
```

Gravar a compra `received`, os itens, as entradas nos lotes e a conta a pagar `pending` exige uma única transação. A representação das alocações por lote e o vencimento da conta ainda precisam ser definidos no contrato final. O fluxo de compras também precisa de uma consulta limitada de produtos e fornecedores para o comprador com papel `financial`.

O cancelamento usa `purchase_id` para localizar a conta pendente e estorna as entradas nos lotes originais. A transação inteira falha se o estorno deixaria saldo negativo. Uma conta já paga exige política de devolução. Vendas e compras aceitam `open` no modelo de dados, mas o contrato atual de criação direta não especifica um fluxo de rascunho.

---

## 11. Estoque (`/api/v1/stock`)

| Método | Endpoint | Roles | Descrição |
|--------|----------|-------|-----------|
| GET | `/stock/products` | Admin, Operator | Lista produtos ativos com saldo agregado dos lotes |
| GET | `/stock/products/{productId}/lots` | Admin, Operator | Lista lotes, validades e saldos do produto |
| POST | `/stock/products/{productId}/lots` | Admin, Operator | Registra lote físico com saldo inicial zero |
| GET | `/stock/movements` | Admin, Operator | Lista movimentos por produto ou lote |
| POST | `/stock/movements` | Admin, Operator | Movimentação manual de estoque |

### POST `/stock/movements`

```json
{
  "productId": "uuid",
  "lotId": "uuid",
  "quantity": "number",
  "type": "entry | exit | adjustment",
  "notes": "string (obrigatório)"
}
```

Entradas e saídas recebem quantidade positiva. A entrada usa delta positivo e a saída usa delta negativo. Ajuste recebe o saldo final do lote, inclusive zero. O delta é a diferença calculada na transação e pode ser positivo ou negativo. Um ajuste sem diferença mantém o saldo sem inserir movimento. O backend grava o saldo e o movimento juntos, preserva o histórico e rejeita saldo negativo. A proposta de SQL usa uma chave de operação para deduplicar efeitos de tentativas repetidas. A forma de envio dessa chave pela API ainda está em aberto.

---

## 12. Financeiro (`/api/v1/financial`)

| Método | Endpoint | Roles | Descrição |
|--------|----------|-------|-----------|
| GET | `/financial` | Admin, Financial | Lista transações financeiras |
| POST | `/financial` | Admin, Financial | Cria transação manual |
| POST | `/financial/{id}/pay` | Admin, Financial | Marca como pago |
| POST | `/financial/{id}/cancel` | Admin, Financial | Cancela lançamento manual pendente |
| GET | `/financial/summary` | Admin, Financial | Retorna contas abertas, saldos e fluxo de caixa dos últimos seis meses |

### POST `/financial`

```json
{
  "type": "receivable | payable",
  "description": "string",
  "amount": "number (> 0)",
  "dueDate": "date"
}
```

### POST `/financial/{id}/pay`

```json
{ "paidDate": "date (default: hoje)" }
```
- **Validação:** Status atual deve ser `pending`
- Atualiza `status` → `paid`, `paid_date` → data informada

### POST `/financial/{id}/cancel`

- **Validação:** Status atual deve ser `pending`
- Atualiza `status` → `cancelled`

`overdue` é uma condição de uma conta `pending` com vencimento anterior à data de referência. As referências a venda ou compra são controladas pelos fluxos que criam as contas vinculadas. O cancelamento da origem coordena o cancelamento do lançamento vinculado.

---

## 13. Produção (`/api/v1/production`)

### 13.1 Culturas

| Método | Endpoint | Roles | Descrição |
|--------|----------|-------|-----------|
| GET | `/production/crops` | Admin, Operator | Lista culturas |
| POST | `/production/crops` | Admin, Operator | Cria cultura |
| DELETE | `/production/crops/{id}` | Admin, Operator | Exclui cultura sem lotes de produção |

### POST `/production/crops`

```json
{
  "name": "string",
  "productId": "uuid (produto existente do tenant — rastreabilidade com estoque)",
  "variety": "string?",
  "cycleDays": "integer? (> 0)",
  "estimatedYield": "number? (> 0)",
  "yieldUnit": "string? (default: 'kg')",
  "notes": "string?"
}
```

### 13.2 Lotes de Produção

| Método | Endpoint | Roles | Descrição |
|--------|----------|-------|-----------|
| GET | `/production/batches` | Admin, Operator | Lista lotes com dados da cultura e do produto |
| GET | `/production/batches/next-code` | Admin, Operator | Mostra uma prévia do código `LOT-YYYYMM-NNN`, sem reserva |
| POST | `/production/batches` | Admin, Operator | Cria lote e gera código único por tenant |
| PUT | `/production/batches/{id}` | Admin, Operator | Atualiza lote (somente status `growing`) |
| POST | `/production/batches/{id}/harvest` | Admin, Operator | Colhe e dá entrada no estoque |
| POST | `/production/batches/{id}/cancel` | Admin, Operator | Cancela lote em cultivo |
| GET | `/production/cmv` | Admin, Financial | Custo unitário de produção e perdas por cultura (ciclos colhidos) |

### POST `/production/batches`

```json
{
  "cropId": "uuid",
  "startDate": "date",
  "expectedHarvest": "date?",
  "quantityPlanted": "number > 0",
  "costSeedlings": "number >= 0",
  "costInputs": "number >= 0",
  "costLabor": "number >= 0",
  "costOther": "number >= 0",
  "notes": "string?"
}
```

### POST `/production/batches/{id}/harvest`

```json
{
  "quantityHarvested": "number > 0",
  "germinationLoss": "number entre 0 e 1 (fração)",
  "lossQuantity": "number entre 0 e a quantidade plantada",
  "actualHarvest": "date >= startDate (default: hoje)",
  "notes": "string?"
}
```
Somente um lote `growing` pode ser colhido ou cancelado. A colheita registra data e quantidades, altera o estado para `harvested`, cria o lote físico e registra uma entrada vinculada ao lote de produção. A entrada usa o produto e a unidade de saída preservados no plantio. Uma falha mantém a operação inteira sem efeito. O custo unitário é a soma dos quatro custos dividida pela quantidade colhida. A fração de perda na germinação e a quantidade perdida na colheita são medidas separadas. Conversões entre unidades e o método para agregar percentuais de perda ainda precisam ser definidos.

---

## 14. Leituras Técnicas (`/api/v1/readings`)

| Método | Endpoint | Roles | Descrição |
|--------|----------|-------|-----------|
| GET | `/readings` | Admin, Operator | Lista leituras com código do lote e cultura |
| POST | `/readings` | Admin, Operator | Registra leitura em lote em cultivo |
| DELETE | `/readings/{id}` | Admin, Operator | Exclui leitura |

### POST `/readings`

```json
{
  "batchId": "uuid",
  "ph": "number?",
  "ec": "number?",
  "temperature": "number?",
  "notes": "string?"
}
```

O backend exige pelo menos uma medição, registra autor e horário e valida os valores segundo as [regras de leituras técnicas](BUSINESS_RULES.md#13-leituras-técnicas).

---

## 15. Dashboard (`/api/v1/dashboard`)

| Método | Endpoint | Roles | Descrição |
|--------|----------|-------|-----------|
| GET | `/dashboard/summary` | Todos | Retorna indicadores do tenant nos limites do papel do usuário |

### GET `/dashboard/summary`

**Resposta HTTP `200`**

```json
{
  "monthlyCompletedSales": "number",
  "monthlyRevenue": "number",
  "monthlySales": [{ "month": "string", "total": "number" }],
  "totalProducts": "number",
  "totalCustomers": "number",
  "activeBatches": "number",
  "lowStockProducts": "number",
  "financialSummary": {
    "cashBalance": "number",
    "pendingReceivables": "number",
    "pendingPayables": "number",
    "overdueReceivables": "number",
    "overduePayables": "number"
  }
}
```

O exemplo exibe os indicadores disponíveis a um administrador. Admin e Financial veem a série de receita dos últimos seis meses e o resumo financeiro. Admin e Operator veem alertas de estoque baixo e lotes em cultivo. Os demais totais e dados detalhados seguem as permissões dos respectivos módulos.

---

## 16. Relatórios (`/api/v1/reports`)

| Método | Endpoint | Roles | Descrição |
|--------|----------|-------|-----------|
| GET | `/reports/sales` | Admin, Financial | Vendas por período, produtos com maior receita e curva ABC |
| GET | `/reports/purchases` | Admin, Financial | Relatório de compras por período |
| GET | `/reports/financial` | Admin, Financial | DRE simplificado e evolução mensal de receita e custo |
| GET | `/reports/stock` | Admin, Financial | Estoque atual e produtos abaixo do mínimo |
| GET | `/reports/production` | Admin, Financial | Relatório de produção |

Relatórios por período aceitam `startDate` e `endDate`. A proposta de consulta inclui `format=csv` para exportar o mesmo resultado filtrado. O formato das colunas e a origem do custo histórico para DRE e CMV de venda ainda precisam de definição.

---

## 17. Planos (`/api/v1/plans`)

| Método | Endpoint | Auth | Descrição |
|--------|----------|------|-----------|
| GET | `/plans` | Público | Lista planos ativos |

---

## 18. Billing / Stripe (`/api/v1/billing`)

| Método | Endpoint | Roles | Descrição |
|--------|----------|-------|-----------|
| POST | `/billing/checkout` | Admin | Cria sessão de checkout Stripe |
| GET | `/billing/subscription` | Todos | Consulta a assinatura do tenant da sessão |
| POST | `/billing/portal` | Admin | Cria sessão do portal de billing |

### POST `/billing/checkout`

**Requisição**

```json
{ "priceId": "string (preço disponível no catálogo do ambiente)" }
```

**Resposta HTTP `200`**

```json
{ "url": "string (Stripe checkout URL)" }
```

### GET `/billing/subscription`

**Resposta HTTP `200`**

```json
{
  "subscribed": "boolean",
  "productId": "string?",
  "priceId": "string?",
  "planLabel": "string?",
  "subscriptionEnd": "datetime?"
}
```

---

## 19. Stripe Webhook (`/api/v1/webhooks/stripe`)

| Método | Endpoint | Auth | Descrição |
|--------|----------|------|-----------|
| POST | `/webhooks/stripe` | Stripe Signature | Recebe eventos do Stripe |

Os eventos `customer.subscription.created`, `customer.subscription.updated` e `customer.subscription.deleted` sincronizam a assinatura e o plano. O encerramento registra assinatura inativa e regressa ao plano básico. O webhook preserva o estado administrativo de ativação do tenant.

O [guia de integrações](INTEGRATIONS.md) descreve a configuração por ambiente e as pendências para associar o Stripe ao tenant.

---

## 20. Admin / Super Admin (`/api/v1/admin`)

Todas as rotas exigem sessão global e privilégio verificado em `super_admins`.

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/admin/verify` | Verifica se é super admin |
| GET | `/admin/dashboard` | KPIs globais (tenants, users, MRR) |
| GET | `/admin/tenants` | Lista todos os tenants com contagem de users |
| POST | `/admin/tenants/{id}/toggle` | Ativa/desativa tenant |
| PUT | `/admin/tenants/{id}/plan` | Altera plano do tenant |
| GET | `/admin/users` | Lista todos os usuários do sistema |
| PUT | `/admin/tenants/{tenantId}/users/{userId}/role` | Altera papel no vínculo indicado e preserva o último administrador ativo |
| DELETE | `/admin/users/{id}` | Propõe desativar a conta global e revogar suas sessões, preservando a autoria e o último administrador de cada tenant |
| GET | `/admin/plans` | Lista todos os planos |
| PUT | `/admin/plans/{id}` | Edita plano |
| GET | `/admin/financial` | Resumo financeiro (MRR, ARR, despesas) |
| GET | `/admin/expenses` | Lista despesas do SaaS |
| POST | `/admin/expenses` | Adiciona despesa |
| PUT | `/admin/expenses/{id}` | Atualiza despesa |
| DELETE | `/admin/expenses/{id}` | Remove despesa |

### PUT `/admin/tenants/{id}/plan`

```json
{ "plan": "basico | profissional" }
```

### POST `/admin/expenses`

```json
{
  "description": "string",
  "amount": "number",
  "category": "hosting | marketing | salary | tools | other",
  "expenseDate": "date",
  "recurring": "boolean",
  "notes": "string?"
}
```

As rotas de despesas representam as histórias do CMS. A persistência ainda precisa ser modelada. A política de exclusão definitiva de contas também continua em aberto.
