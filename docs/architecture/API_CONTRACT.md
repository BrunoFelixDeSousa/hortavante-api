# Contrato da API Hortavante

A API Quarkus é a interface do Hortavante para identidade, empresas e operação. O backend implementa os casos de uso Java e acessa o PostgreSQL por adaptadores. A [referência REST](REST_ENDPOINTS.md) define as rotas e os payloads propostos. As [regras de negócio](BUSINESS_RULES.md) definem os estados e as permissões de cada operação.

## Identidade e escopo

| Contexto | Responsabilidade do backend |
| ---------- | ----------------------------- |
| Público | Receber cadastro e login, iniciar recuperação de senha e validar as credenciais de confirmação e redefinição. |
| Conta autenticada | Validar a sessão e permitir operações sobre a própria conta, como edição de perfil, troca de senha e saída. |
| Tenant | Resolver a empresa pela sessão, confirmar o vínculo ativo e verificar os papéis antes de consultar ou alterar os dados. |
| Administração global | Exigir sessão global e privilégio de super admin para administrar o SaaS. |
| Webhook | Validar a assinatura do provedor de cobrança e aplicar os eventos ao tenant associado. |

O backend controla emissão, renovação e revogação de sessões. O [fluxo de autenticação](AUTH_FLOWS.md) descreve a diferença entre as operações já disponíveis no serviço Java e os pontos de entrada planejados.

## Dados e operações

- O frontend lê e altera dados pela API. O backend valida identificadores, aplica o isolamento por tenant e responde apenas com os campos previstos pelo contrato.
- Vendas, compras, colheitas e seus efeitos sobre estoque e contas são coordenados pelos casos de uso transacionais. As respostas refletem o resultado confirmado da operação.
- A política para repetição de comandos deve preservar saldo e histórico. O esquema prevê chaves de operação para movimentos de estoque. O transporte dessas chaves pela API ainda precisa ser definido.
- O backend calcula totais e estados derivados, como vencimento de contas e saldo consolidado dos lotes. O [modelo de dados](DATA_MODEL.md) descreve as restrições de persistência.
