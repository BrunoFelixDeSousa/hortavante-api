# Integrações

O Hortavante API implementa identidade, sessões e autorização no Quarkus e mantém seus dados no PostgreSQL. As integrações externas planejadas atendem cobrança e transporte de e-mail.

## Stripe para cobrança

| Operação | Comportamento planejado |
| ---------- | ------------------------- |
| Checkout | Um administrador do tenant abre a sessão de assinatura para um preço disponível no catálogo do ambiente. O backend escolhe URLs de retorno autorizadas e devolve a URL do checkout. |
| Status | Membros consultam a assinatura da empresa no Hortavante API. O acesso usa o estado do tenant, inclusive quando o membro não é titular no Stripe. |
| Portal | Um administrador acessa o portal do cliente vinculado ao seu tenant para gerenciar a assinatura. |
| Webhook | O backend valida a assinatura do Stripe sobre o corpo recebido e processa eventos de criação, atualização e exclusão de assinatura. |
| Indicadores do SaaS | O CMS combina o catálogo e os tenants assinantes com dados do Stripe para exibir receita, taxas e evolução mensal. As despesas globais ainda não têm tabela no modelo alvo. |

O Hortavante API mantém a projeção comercial em `tenants.plan` e `tenants.subscription_active`. A ativação local da assinatura exige tenant ativo. Após reativar a empresa, o acesso comercial depende da conciliação com o Stripe. O encerramento da assinatura bloqueia as rotas operacionais e retorna a projeção ao plano Básico.

A integração precisa de configuração por ambiente para produtos, preços e credenciais, de uma associação persistente entre cada tenant e seu cliente e assinatura Stripe e de controle dos eventos já processados. Veja as rotas de [cobrança](REST_ENDPOINTS.md#18-billing--stripe-apiv1billing) e de [webhook](REST_ENDPOINTS.md#19-stripe-webhook-apiv1webhooksstripe).

## Entrega de e-mail

O Hortavante API emite e valida as credenciais de confirmação de e-mail e recuperação de senha. O transporte entrega os links gerados pelo backend. O esquema prevê tokens de recuperação. A forma de persistir a credencial de verificação, o transporte de e-mail e o canal de aceite do convite ainda estão em aberto. Veja os [fluxos de autenticação](AUTH_FLOWS.md) e o [modelo de dados](DATA_MODEL.md).
