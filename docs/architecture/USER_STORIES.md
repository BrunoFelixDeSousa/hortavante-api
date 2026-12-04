# Histórias de usuário — Hortavante

Estas histórias descrevem o comportamento esperado do produto.

| Status | Símbolo |
| --- | --- |
| Concluído | ✅ |
| Não concluído | ⬜ |
| Com pendência | ⚠️ |

## 1. Autenticação e onboarding

| Concluído | ID | História | Critérios de aceite |
| --- | --- | --- | --- |
| ⬜ | AUTH-01 | Como visitante, quero cadastrar meu nome, e-mail, senha e nome da empresa para criar minha conta e minha organização. | Cria usuário, perfil, tenant e vínculo administrativo em uma transação. O tenant nasce ativo no plano Básico com assinatura inativa. A conta aguarda verificação de e-mail. |
| ⬜ | AUTH-02 | Como usuário cadastrado, quero entrar com e-mail e senha para acessar minha empresa. | Valida credenciais, conta ativa e e-mail verificado. Abre sessão no tenant do vínculo ativo selecionado e verifica acesso comercial antes de abrir os módulos operacionais. |
| ⬜ | AUTH-03 | Como usuário, quero solicitar recuperação de senha por e-mail para recuperar o acesso à minha conta. | Solicitações recebem a mesma resposta pública independentemente da existência da conta. A conta existente recebe um link de recuperação com prazo de validade. |
| ⬜ | AUTH-04 | Como usuário com um link de recuperação, quero redefinir minha senha para voltar a acessar minha conta. | Aceita token válido de uso único e uma senha que cumpra a política aplicável. |
| ⬜ | AUTH-05 | Como administrador de uma nova empresa, quero preencher CNPJ, telefone e endereço no onboarding para completar o cadastro da organização. | Permite salvar os campos opcionais pela mesma operação de edição da empresa, inclusive antes da ativação da assinatura. |
| ⬜ | AUTH-06 | Como administrador de uma nova empresa, quero pular o onboarding para continuar sem preencher dados opcionais. | Encaminha para a escolha do plano se a assinatura estiver inativa. Com assinatura ativa, abre o dashboard. |
| ⬜ | AUTH-07 | Como administrador, quero convidar pessoas por e-mail, nome e papel para montar minha equipe. | Valida papel, tenant e limite de usuários. O convite cria acesso ao tenant de destino após a aceitação. O mecanismo de convite está em aberto. |
| ⬜ | AUTH-08 | Como convidado, quero aceitar o convite para acessar a empresa com o papel recebido. | Permite vincular uma conta existente após comprovar controle sobre o e-mail convidado ou concluir o cadastro de uma nova identidade. |
| ⬜ | AUTH-09 | Como administrador, quero remover um integrante para revogar o acesso dele à minha empresa. | Desativa o vínculo e revoga as sessões daquele tenant, preservando outros vínculos e a autoria dos registros. Preserva o último administrador ativo e bloqueia a remoção do próprio vínculo. |
| ⬜ | AUTH-10 | Como administrador, quero alterar o papel de um integrante para adequar seu acesso às funções que exerce. | Altera o papel do vínculo escolhido. A empresa mantém ao menos um administrador ativo. |
| ⬜ | AUTH-11 | Como usuário recém-cadastrado, quero verificar meu e-mail para poder entrar. | A verificação comprova posse do endereço e ativa a conta pendente. |
| ⬜ | AUTH-12 | Como usuário autenticado, quero trocar minha senha para proteger minha conta. | Confere a senha atual antes de registrar o hash da nova senha. |
| ⬜ | AUTH-13 | Como usuário autenticado, quero encerrar minha sessão para proteger meu acesso em um dispositivo compartilhado. | Revoga a sessão atual e impede seu uso em novas requisições. |
| ⬜ | AUTH-14 | Como usuário com acesso a mais de uma empresa, quero escolher qual empresa acessar para trabalhar no contexto correto. | A empresa escolhida deve corresponder a um vínculo ativo. A sessão fica associada a um único tenant. |

## 2. Assinatura

| Concluído | ID | História | Critérios de aceite |
| --- | --- | --- | --- |
| ⬜ | BILL-01 | Como usuário de uma empresa sem assinatura ativa, quero saber como ativar o acesso para poder usar os módulos operacionais. | Em um tenant ativo, o administrador acessa os planos. Os demais membros recebem orientação para procurar um administrador. |
| ⬜ | BILL-02 | Como administrador, quero comparar os planos Básico e Profissional antes de assinar. | Exibe preços e limites do catálogo comercial. Os valores iniciais do esquema são R$ 99,99/mês para o Básico e R$ 199,99/mês para o Profissional. |
| ⬜ | BILL-03 | Como administrador, quero abrir o checkout do Stripe em uma nova aba para concluir o pagamento. | O backend autoriza a empresa e valida o preço conforme o catálogo antes de criar a sessão de checkout. |
| ⬜ | BILL-04 | Como administrador de uma empresa assinante, quero acessar o portal do Stripe para cancelar a assinatura ou trocar o método de pagamento. | Abre o portal do cliente Stripe associado ao tenant da sessão. |
| ⬜ | BILL-05 | Como usuário, quero que o status da assinatura seja atualizado automaticamente para que meu acesso acompanhe o status da empresa. | As notificações do Stripe atualizam a situação da assinatura. O frontend consulta o estado no login e ao revalidar a sessão. |
| ⬜ | BILL-06 | Como integrante de uma empresa assinante, quero usar o sistema com a assinatura da empresa. | O vínculo ativo recebe o acesso correspondente ao plano do tenant, respeitando os papéis do membro. |

## 3. Dashboard

| Concluído | ID | História | Critérios de aceite |
| --- | --- | --- | --- |
| ⬜ | DASH-01 | Como usuário, quero acompanhar os indicadores do mês para entender a operação da empresa. | Mostra totais de vendas concluídas e contagens de produtos ativos e clientes conforme as permissões do usuário. |
| ⬜ | DASH-02 | Como administrador ou financeiro, quero ver a receita dos últimos seis meses para acompanhar a evolução das vendas. | Agrupa por mês a receita de vendas concluídas do tenant e identifica o período exibido. |
| ⬜ | DASH-03 | Como administrador ou operador, quero ver alertas de estoque baixo para repor produtos antes que faltem. | Destaca produtos ativos com saldo consolidado inferior ao estoque mínimo. |
| ⬜ | DASH-04 | Como administrador ou financeiro, quero ver o resumo financeiro para acompanhar o caixa. | Exibe saldo do período, contas a receber, contas a pagar e vencidas. |
| ⬜ | DASH-05 | Como administrador ou operador, quero ver os lotes em cultivo para acompanhar a produção. | Considera lotes do tenant com status `growing`. |

## 4. Produtos

| Concluído | ID | História | Critérios de aceite |
| --- | --- | --- | --- |
| ⬜ | PROD-01 | Como administrador ou operador, quero cadastrar produtos para disponibilizá-los no catálogo. | Valida nome, unidade, preços e estoque mínimo. Aceita SKU e categoria opcionais. |
| ⬜ | PROD-02 | Como administrador ou operador, quero editar produtos para manter o catálogo atualizado. | Revalida os dados do cadastro e preserva a unidade de produtos com movimentações. |
| ⬜ | PROD-03 | Como administrador ou operador, quero excluir um produto sem histórico para manter o cadastro organizado. | Bloqueia a exclusão quando houver vínculo com vendas, compras, culturas, lotes ou outros registros que exijam a preservação do produto. |
| ⬜ | PROD-04 | Como administrador ou operador, quero receber um aviso de que atingi o limite do plano antes de tentar adicionar um produto. | O backend aplica o limite aos produtos ativos em criações e reativações. O Básico começa com limite de 50 produtos ativos. |
| ⬜ | PROD-05 | Como administrador ou operador, quero ser alertado quando o preço de venda ficar abaixo do custo para avaliar a margem. | Apresenta o alerta e permite salvar valores válidos. |
| ⬜ | PROD-06 | Como administrador ou operador, quero que cada SKU identifique um único produto na minha empresa. | Normaliza SKUs informados e impede duplicidade dentro do tenant. |
| ⬜ | PROD-07 | Como administrador ou operador, quero organizar os produtos em categorias para encontrá-los no catálogo. | Permite criar e associar categorias do mesmo tenant. O administrador exclui categorias sem produtos vinculados. |

## 5. Clientes

| Concluído | ID | História | Critérios de aceite |
| --- | --- | --- | --- |
| ⬜ | CLI-01 | Como administrador ou operador, quero cadastrar clientes para associá-los a vendas. | Exige nome e aceita e-mail, telefone e CPF/CNPJ opcionais. |
| ⬜ | CLI-02 | Como administrador ou operador, quero editar os dados de um cliente para mantê-los atualizados. | Limita a edição a clientes do tenant e revalida o cadastro. |
| ⬜ | CLI-03 | Como administrador ou operador, quero excluir um cliente sem vendas para manter o cadastro organizado. | Preserva os clientes com vendas vinculadas. |
| ⬜ | CLI-04 | Como administrador ou operador, quero que o CPF/CNPJ cadastrado identifique um único cliente da minha empresa. | Normaliza o documento, quando informado, e impede duplicidade na mesma empresa. |

## 6. Fornecedores

| Concluído | ID | História | Critérios de aceite |
| --- | --- | --- | --- |
| ⬜ | FORN-01 | Como administrador ou operador, quero cadastrar fornecedores para associá-los às compras. | Exige nome e aceita e-mail, telefone e CPF/CNPJ opcionais. |
| ⬜ | FORN-02 | Como administrador ou operador, quero editar os dados de um fornecedor para mantê-los atualizados. | Limita a edição a fornecedores do tenant e revalida o cadastro. |
| ⬜ | FORN-03 | Como administrador ou operador, quero excluir um fornecedor sem compras para manter o cadastro organizado. | Preserva os fornecedores com compras vinculadas. |
| ⬜ | FORN-04 | Como administrador ou operador, quero que o CPF/CNPJ cadastrado identifique um único fornecedor da minha empresa. | Normaliza o documento, quando informado, e impede duplicidade na mesma empresa. |

## 7. Estoque

| Concluído | ID | História | Critérios de aceite |
| --- | --- | --- | --- |
| ⬜ | EST-01 | Como administrador ou operador, quero registrar entradas manuais para incluir recebimentos fora do fluxo de compras. | Registra produto, lote, quantidade positiva e justificativa. Atualiza saldo e histórico na mesma transação. |
| ⬜ | EST-02 | Como administrador ou operador, quero registrar saídas manuais para registrar perdas ou devoluções. | Exige lote, quantidade positiva e justificativa. A saída respeita o saldo disponível. |
| ⬜ | EST-03 | Como administrador ou operador, quero ajustar o saldo de um lote após um inventário para corrigir divergências. | Aceita um saldo final não negativo, inclusive zero, e registra a diferença quando houver mudança. |
| ⬜ | EST-04 | Como administrador ou operador, quero consultar o histórico de estoque para auditar alterações. | Identifica lote, data, autor e origem de cada movimentação. Um estorno preserva o movimento original. |
| ⬜ | EST-05 | Como administrador ou operador, quero consultar saldo consolidado e validade dos lotes para saber o que está disponível. | Exibe o saldo por lote e a soma por produto. A validade, quando informada, pertence ao lote. |

## 8. Vendas

| Concluído | ID | História | Critérios de aceite |
| --- | --- | --- | --- |
| ⬜ | VEND-01 | Como administrador ou operador, quero registrar uma venda para atualizar estoque e contas a receber. | Exige itens válidos, aceita cliente, forma de pagamento e desconto e calcula o total no servidor. Conclui venda, baixa por lote e gera conta a receber em uma transação. |
| ⬜ | VEND-02 | Como administrador ou operador, quero cancelar uma venda para reverter seus efeitos. | Estorna as baixas dos lotes originais e cancela o recebível pendente em uma transação. O cancelamento após recebimento depende da política de estorno financeiro. |
| ⬜ | VEND-03 | Como administrador ou operador, quero ver os itens de uma venda para conferir o que foi vendido. | Apresenta nome, unidade, quantidade e preço registrados na venda. |

## 9. Compras

| Concluído | ID | História | Critérios de aceite |
| --- | --- | --- | --- |
| ⬜ | COMP-01 | Como administrador, operador ou financeiro, quero registrar uma compra para atualizar estoque e contas a pagar. | Exige itens válidos e aceita fornecedor e referência da nota fiscal opcionais. Registra recebimento, entradas por lote e uma conta a pagar pendente em uma transação. O financeiro consulta os dados de produto e fornecedor necessários ao lançamento. |
| ⬜ | COMP-02 | Como administrador, operador ou financeiro, quero cancelar uma compra para reverter seus efeitos. | Estorna as entradas dos lotes originais e cancela a conta a pagar pendente na mesma transação. O estorno respeita o saldo disponível. O cancelamento após pagamento depende da política de estorno financeiro. |
| ⬜ | COMP-03 | Como administrador, operador ou financeiro, quero consultar os itens de uma compra para conferir o recebimento. | Apresenta nome, unidade, quantidade e preço registrados na compra. |

## 10. Financeiro

| Concluído | ID | História | Critérios de aceite |
| --- | --- | --- | --- |
| ⬜ | FIN-01 | Como administrador ou financeiro, quero criar contas a pagar e a receber manualmente para registrar despesas e receitas avulsas. | Exige tipo, descrição, valor positivo e vencimento. O lançamento nasce pendente. |
| ⬜ | FIN-02 | Como administrador ou financeiro, quero marcar uma conta como paga para atualizar o fluxo de caixa. | Registra a data do pagamento integral em uma conta pendente, inclusive vencida. |
| ⬜ | FIN-03 | Como administrador ou financeiro, quero cancelar um lançamento manual pendente para que ele deixe de afetar as projeções. | Preserva o lançamento com status cancelado. Contas ligadas a vendas e compras seguem o cancelamento do documento de origem. |
| ⬜ | FIN-04 | Como administrador ou financeiro, quero acompanhar o saldo do período e as contas abertas para entender a situação financeira. | Separa valores realizados, pendentes e vencidos, excluindo cancelamentos dos totais. |
| ⬜ | FIN-05 | Como administrador ou financeiro, quero ver o fluxo de caixa dos últimos seis meses para identificar tendências. | Agrupa entradas e saídas realizadas pela data do pagamento. |

## 11. Produção hidropônica

| Concluído | ID | História | Critérios de aceite |
| --- | --- | --- | --- |
| ⬜ | PROD-H-01 | Como administrador ou operador, quero cadastrar culturas vinculadas a um produto do catálogo para rastrear a produção. | Exige nome e produto do mesmo tenant. Aceita variedade, duração do ciclo e rendimento estimado. |
| ⬜ | PROD-H-02 | Como administrador ou operador, quero excluir uma cultura sem histórico para manter o cadastro organizado. | Preserva culturas com lotes de produção vinculados. |
| ⬜ | PROD-H-03 | Como administrador ou operador, quero criar lotes para acompanhar as quantidades e os custos do ciclo. | Gera código único mensal no formato `LOT-YYYYMM-NNN` por tenant. Registra data de início, quantidade plantada e custos. Preserva produto e unidade de saída no lote. |
| ⬜ | PROD-H-04 | Como administrador ou operador, quero registrar o rendimento e as perdas da colheita para avaliar o ciclo. | Registra quantidade colhida positiva, data e perdas separadas por fase. Encerra um lote em cultivo em uma única colheita final. |
| ⬜ | PROD-H-05 | Como administrador ou operador, quero que a colheita atualize o estoque para disponibilizar o produto colhido. | A colheita cria um lote físico e sua entrada para o produto registrado no plantio. A falha na entrada mantém o lote de produção em cultivo. |
| ⬜ | PROD-H-06 | Como administrador ou financeiro, quero conhecer o custo unitário por cultura e as perdas dos ciclos para avaliar a produção. | Exibe o histórico de ciclos colhidos com custo unitário calculado por ciclo e indicadores de perda por fase. A média de perda por cultura depende da definição da agregação. |
| ⬜ | PROD-H-07 | Como administrador ou operador, quero cancelar um lote em cultivo para registrar a interrupção do ciclo. | Preserva a trilha do lote cancelado. O lote fica fora dos indicadores de colheita e de custo unitário. |

## 12. Leituras técnicas

| Concluído | ID | História | Critérios de aceite |
| --- | --- | --- | --- |
| ⬜ | LEIT-01 | Como administrador ou operador, quero registrar leituras técnicas para acompanhar as condições de um lote. | Registra pelo menos um valor entre pH, condutividade elétrica (EC) e temperatura para um lote em cultivo do tenant. Identifica data e responsável. |
| ⬜ | LEIT-02 | Como administrador ou operador, quero excluir uma leitura incorreta para corrigir o histórico do lote. | Limita a exclusão a uma leitura do tenant autorizado. |

## 13. Relatórios

| Concluído | ID | História | Critérios de aceite |
| --- | --- | --- | --- |
| ⬜ | REL-01 | Como administrador ou financeiro, quero ver um DRE simplificado para avaliar a rentabilidade. | Exibe receita bruta, descontos, CMV e resultado do período. O cálculo do custo das vendas depende da política de valoração de estoque. |
| ⬜ | REL-02 | Como administrador ou financeiro, quero comparar receita e custo por mês para acompanhar a evolução do resultado. | Aplica a mesma base de competência usada no DRE, com meses e período identificados. |
| ⬜ | REL-03 | Como administrador ou financeiro, quero ver os dez produtos com maior receita para saber quais mais contribuem para o faturamento. | Ordena produtos pela receita atribuída às vendas concluídas no período, conforme a metodologia do relatório. |
| ⬜ | REL-04 | Como administrador ou financeiro, quero ver a curva ABC de produtos para priorizar os itens de maior impacto nas vendas. | Ordena os produtos e mostra participação individual e acumulada. Os critérios de valor e as faixas das classes precisam ser definidos. |
| ⬜ | REL-05 | Como administrador ou financeiro, quero consultar produtos com estoque baixo para planejar ações de reposição. | Aplica o mesmo critério de saldo abaixo do mínimo do dashboard. |
| ⬜ | REL-06 | Como administrador ou financeiro, quero exportar relatórios em CSV para analisar os dados em planilhas. | Preserva o período, os filtros e as permissões do relatório. O formato final da exportação está em aberto. |

## 14. Configurações

| Concluído | ID | História | Critérios de aceite |
| --- | --- | --- | --- |
| ⬜ | CONF-01 | Como administrador, quero editar os dados da empresa para mantê-los atualizados. | Permite alterar nome, documento e dados de contato do tenant da sessão. |
| ⬜ | CONF-02 | Como usuário, quero editar meu nome de perfil para manter minha identificação atualizada. | Valida o nome e atualiza o perfil da conta autenticada em todos os seus contextos. |
| ⬜ | CONF-03 | Como administrador, quero listar os integrantes da empresa e seus papéis para gerenciar o acesso da equipe. | Lista vínculos ativos e seus papéis no tenant da sessão. |
| ⬜ | CONF-04 | Como usuário, quero alternar entre os temas claro e escuro para escolher como a interface é exibida. | A interface mantém a preferência no navegador. |

## 15. Administração global

| Concluído | ID | História | Critérios de aceite |
| --- | --- | --- | --- |
| ⬜ | ADM-01 | Como super admin, quero entrar no painel administrativo para gerenciar o SaaS. | Usa a mesma conta de identidade e exige privilégio global para abrir a sessão administrativa. |
| ⬜ | ADM-02 | Como super admin, quero ver indicadores de crescimento para acompanhar o SaaS. | Mostra tenants totais e ativos, usuários e distribuição por plano. |
| ⬜ | ADM-03 | Como super admin, quero ativar ou desativar tenants para controlar o acesso de empresas. | Desativar o tenant bloqueia acesso operacional e desativa sua assinatura no domínio. Reativar a empresa exige verificar a situação comercial para liberar o acesso. |
| ⬜ | ADM-04 | Como super admin, quero ajustar o plano atribuído a um tenant quando necessário. | Aceita planos do catálogo. A relação entre o ajuste manual e a assinatura Stripe está em aberto. |
| ⬜ | ADM-05 | Como super admin, quero consultar usuários, empresas e papéis para entender os acessos do sistema. | Lista o usuário e seus vínculos com os papéis correspondentes em cada tenant. |
| ⬜ | ADM-06 | Como super admin, quero corrigir o papel de um usuário em uma empresa. | Identifica o vínculo entre usuário e tenant e preserva o último administrador ativo de cada empresa. |
| ⬜ | ADM-07 | Como super admin, quero revogar o acesso global de uma conta quando necessário. | Desativa a conta e revoga suas sessões, preservando histórico. Bloqueia a desativação da própria conta e operações que retirem o último administrador ativo de algum tenant. |
| ⬜ | ADM-08 | Como super admin, quero editar preço, limites e descrição dos planos para atualizar a oferta. | Aplica os limites a novas criações/reativações e mantém a oferta apresentada alinhada ao checkout. A sincronização de preço com Stripe precisa ser definida. |
| ⬜ | ADM-09 | Como super admin, quero ver MRR e ARR brutos e líquidos para acompanhar a receita recorrente. | Distingue receita recorrente estimada, receita realizada e taxas Stripe. As fórmulas ficam explícitas no relatório. |
| ⬜ | ADM-10 | Como super admin, quero registrar despesas operacionais para acompanhar o resultado do SaaS. | Permite cadastrar, consultar, editar e excluir despesas. Define valor, categoria, data e recorrência. |
| ⬜ | ADM-11 | Como super admin, quero comparar receita e despesas mensais para acompanhar o resultado do SaaS. | Agrupa receitas realizadas, taxas e despesas por mês com critérios explícitos para recorrências. |
