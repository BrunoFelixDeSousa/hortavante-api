# Regras de negócio — Hortavante

Estas regras detalham os critérios das [histórias de usuário](USER_STORIES.md). As seções descrevem
o comportamento alvo. O estado do código e as decisões pendentes constam no fim do documento.
O [modelo de dados](DATA_MODEL.md) descreve quais restrições o esquema consegue impor. Invariantes
que envolvem vários registros, como limites do plano e preservação do último administrador,
precisam ser garantidas pelo caso de uso.

## 1. Empresas e isolamento de dados

| Regra | Comportamento esperado |
| --- | --- | --- |
| MT-01 | Todo registro operacional pertence a um tenant. O backend valida o tenant da sessão, o vínculo ativo e a permissão para cada operação. As referências entre registros operacionais preservam o mesmo tenant. |
| MT-02 | A identidade e o perfil são globais. `tenant_memberships` vincula a conta a uma ou mais empresas. Cada sessão operacional tem um único tenant e o backend confirma que o vínculo continua autorizado. |
| MT-03 | O cadastro inicial cria usuário, perfil, tenant e vínculo em uma operação atômica. O tenant começa ativo no plano Básico e com assinatura inativa. |
| MT-04 | A remoção de integrante desativa somente o vínculo escolhido e revoga as sessões daquele tenant. O vínculo histórico e a autoria de operações permanecem registrados. |

## 2. Autenticação e acesso inicial

| Regra | Comportamento esperado |
| --- | --- | --- |
| AUT-01 | O e-mail é normalizado, único globalmente, válido e limitado a 255 caracteres. Nome e nome da empresa têm de 2 a 100 caracteres. O cadastro aceita senhas de 6 a 128 caracteres com pelo menos um caractere que não seja espaço em branco. |
| AUT-02 | A conta nova começa como `PENDING`, com e-mail pendente de verificação. A verificação confirma a posse do endereço e ativa a conta pendente. O login exige conta ativa, e-mail verificado e senha válida. |
| AUT-03 | Falha em uma etapa do cadastro reverte todas as gravações da operação. O hash da senha é produzido por um adaptador de `PasswordHasher`. |
| AUT-04 | O criador da empresa recebe o papel `admin` no vínculo criado no cadastro. |
| AUT-05 | O convite é restrito a administradores do tenant e respeita o limite do plano. A aceitação exige comprovar controle sobre o endereço convidado. Uma identidade existente pode ganhar um novo vínculo. |
| AUT-06 | A solicitação de recuperação tem resposta pública uniforme. O token opaco de redefinição é armazenado como hash, vale por uma hora e tem uso único. Novo pedido invalida o token anterior. |
| AUT-07 | Cada login cria uma sessão revogável no escopo autorizado. O logout revoga a sessão atual. O usuário autenticado precisa validar a senha atual para trocá-la. |
| AUT-08 | O onboarding é opcional e usa a edição da empresa. A conclusão ou o salto do onboarding levam à escolha do plano quando a assinatura estiver inativa, ou ao dashboard quando o acesso comercial estiver ativo. |

Os fluxos com sessão, confirmação, recuperação e convite estão descritos em [Autenticação](AUTH_FLOWS.md).

## 3. Papéis e permissões

| Regra | Comportamento esperado |
| --- | --- | --- |
| RBAC-01 | Os papéis de um vínculo são `admin`, `operator` e `financial`. O privilégio de super admin é global e tem escopo próprio. |
| RBAC-02 | Administradores têm acesso a todos os módulos operacionais da própria empresa. |
| RBAC-03 | Operadores acessam dashboard, produtos, clientes, fornecedores, estoque, vendas, compras, produção e leituras. Podem excluir produtos, clientes, fornecedores e culturas quando as regras do histórico permitirem. |
| RBAC-04 | Financeiros acessam dashboard, compras, financeiro, CMV de produção e relatórios. O fluxo de compra permite consultar os campos necessários de produtos e fornecedores. |
| RBAC-05 | O backend aplica permissões em leitura e escrita. Os indicadores do dashboard seguem as permissões dos módulos de origem e dos critérios definidos para o painel. |
| RBAC-06 | Todo membro ativo pode atualizar seu próprio perfil. Configurações da empresa e administração da equipe exigem papel `admin`. |
| RBAC-07 | Administradores da empresa gerenciam convites, vínculos e papéis do próprio tenant. Super admins gerenciam vínculos específicos no escopo administrativo global. |
| RBAC-08 | Remoção de vínculo, alteração de papéis ou desativação de conta não podem deixar um tenant sem administrador ativo. Validação e gravação ocorrem na mesma operação, com proteção contra alterações concorrentes. |
| RBAC-09 | Um administrador do tenant não pode remover o próprio vínculo. |
| RBAC-10 | A entrada de papéis aceita somente os valores previstos em RBAC-01 para vínculos. |

| Área | Admin | Operator | Financial |
| --- | --- | --- | --- |
| Dashboard | Sim | Sim | Sim |
| Produtos, clientes, fornecedores, estoque e vendas | Sim | Sim | |
| Compras | Sim | Sim | Sim |
| Culturas, lotes e leituras | Sim | Sim | |
| Financeiro, relatórios e CMV | Sim | | Sim |
| Próprio perfil e consulta da assinatura | Sim | Sim | Sim |
| Empresa, equipe, checkout e portal Stripe | Sim | | |

O dashboard filtra indicadores conforme as histórias de acesso. A área de compras permite
consultas limitadas ao comprador financeiro. A exclusão de categorias exige papel `admin`.

## 4. Assinatura e Stripe

| Regra | Comportamento esperado |
| --- | --- | --- |
| BILL-01 | Tenant ativo com assinatura inativa bloqueia os módulos operacionais. Administradores podem completar o onboarding e contratar um plano. Os demais membros recebem orientação para procurar um administrador. |
| BILL-02 | Os preços e limites apresentados no catálogo acompanham a oferta válida do Stripe. O seed do esquema contém o Básico por R$ 99,99/mês e o Profissional por R$ 199,99/mês. |
| BILL-03 | Somente administradores do tenant abrem checkout e portal do cliente. A sessão Stripe deve corresponder ao tenant autorizado. |
| BILL-04 | O backend valida se o identificador de preço pertence a um plano ofertado antes de iniciar o checkout. |
| BILL-05 | A interface abre a URL do checkout do Stripe em nova aba. |
| BILL-06 | URLs de retorno usam origens autorizadas pelo backend. |
| BILL-07 | Webhooks verificados sincronizam a projeção de plano e assinatura do tenant. A repetição de um evento mantém o resultado consistente. |
| BILL-08 | A integração trata `customer.subscription.created`, `customer.subscription.updated` e `customer.subscription.deleted`. |
| BILL-09 | A assinatura encerrada coloca o tenant sem acesso comercial e a projeção de plano volta ao Básico. |
| BILL-10 | A assinatura pertence ao tenant. Os membros autorizados compartilham o acesso comercial da empresa. |
| BILL-11 | No login e na revalidação da sessão, a interface consulta o estado comercial da empresa. |

Veja as [integrações](INTEGRATIONS.md) para o vínculo com o Stripe e as decisões ainda abertas.

## 5. Limites de plano

| Regra | Comportamento esperado |
| --- | --- | --- |
| LIM-01 | `plans.product_limit` limita a quantidade de produtos ativos. `NULL` representa ausência de limite. |
| LIM-02 | `plans.user_limit` limita os vínculos ativos por tenant, incluindo o administrador inicial. `NULL` representa ausência de limite. |
| LIM-03 | A interface informa a capacidade restante quando os dados do plano estiverem disponíveis. |
| LIM-04 | O backend valida o limite de produtos ao criar ou reativar um produto, com proteção contra operações concorrentes. |
| LIM-05 | O backend valida o limite de usuários no fluxo de convite e na ativação do vínculo. |
| LIM-06 | O seed inicial prevê 50 produtos ativos e 2 vínculos ativos para o Básico, com limites ilimitados no Profissional. |

## 6. Produtos e categorias

| Regra | Comportamento esperado |
| --- | --- | --- |
| PRD-01 | O nome é obrigatório. |
| PRD-02 | Preços de custo e venda são não negativos. |
| PRD-03 | O estoque mínimo é não negativo. |
| PRD-04 | O SKU é opcional. O valor informado é normalizado para maiúsculas, sem espaços nas pontas, e deve ser único no tenant. |
| PRD-05 | Preço de venda inferior ao custo gera aviso e permite salvar valores válidos. |
| PRD-06 | A exclusão de produto só é permitida sem referências a vendas, compras, culturas, lotes ou movimentações que requeiram a preservação do cadastro. |
| PRD-07 | A unidade padrão é `un`. Unidades previstas no esquema são `un`, `kg`, `g`, `L`, `mL` e `cx`. A unidade permanece fixa após a primeira movimentação. |
| PRD-08 | Uma categoria opcional deve pertencer ao mesmo tenant do produto. O nome da categoria é obrigatório e único na empresa. Somente administradores excluem categorias sem produtos associados. |

## 7. Clientes e fornecedores

| Regra | Comportamento esperado |
| --- | --- | --- |
| CLI-01 / FOR-01 | O nome é obrigatório. Dados de contato e CPF/CNPJ são opcionais. |
| CLI-02 / FOR-02 | O documento informado é normalizado para 11 ou 14 dígitos e deve ser único por tipo de cadastro dentro do tenant. |
| CLI-03 / FOR-03 | Clientes com vendas vinculadas e fornecedores com compras vinculadas permanecem cadastrados. |

## 8. Vendas

| Regra | Comportamento esperado |
| --- | --- | --- |
| VND-01 | Uma venda concluída tem pelo menos um item. |
| VND-02 | Cada item tem produto do mesmo tenant, quantidade positiva e preço unitário não negativo. |
| VND-03 | Cada produto aparece uma vez por venda. As quantidades podem ser baixadas de vários lotes físicos. |
| VND-04 | O backend calcula os totais dos itens e o total da venda. Cada item mantém nome, unidade e preço unitário da operação. |
| VND-05 | O desconto é não negativo e não excede o subtotal. |
| VND-06 | O total de uma venda concluída deve ser positivo. |
| VND-07 | Ao registrar uma venda, o fluxo a conclui como `completed`. O esquema também admite `open`, sem fluxo de rascunho especificado. |
| VND-08 | A conclusão atualiza venda, itens, baixas de estoque por lote e financeiro em uma transação. Quantidades insuficientes bloqueiam a conclusão. |
| VND-09 | Uma venda concluída gera uma conta a receber `receivable`. |
| VND-10 | A regra prevista para pagamentos imediatos é criar a conta como `paid`, com data de pagamento. Boleto gera `pending`. |
| VND-11 | O cancelamento cria estornos nos lotes das saídas originais e cancela o recebível pendente em uma transação. |
| VND-12 | A venda cancelada permanece no histórico. Novos pedidos para cancelar a mesma venda não repetem os efeitos. |

## 9. Compras

| Regra | Comportamento esperado |
| --- | --- | --- |
| CMP-01 | Uma compra recebida tem pelo menos um item. |
| CMP-02 | Cada item tem produto do tenant, quantidade positiva e preço unitário não negativo. |
| CMP-03 | Cada produto aparece uma vez por compra. O recebimento pode distribuir um item entre vários lotes. |
| CMP-04 | O backend calcula os totais dos itens e o total da compra. Cada item preserva nome, unidade e preço unitário da operação. |
| CMP-05 | Ao registrar uma compra, o fluxo a recebe como `received` com total positivo. O esquema também admite `open`, sem fluxo de rascunho especificado. |
| CMP-06 | O recebimento atualiza compra, itens, entradas por lote e financeiro em uma transação. |
| CMP-07 | A compra recebida gera uma conta a pagar `payable` com status `pending`. |
| CMP-08 | O cancelamento estorna cada entrada no lote de origem e cancela a conta a pagar pendente em uma transação. Saldo insuficiente em um lote impede o cancelamento. |
| CMP-09 | A compra cancelada permanece no histórico. Novos pedidos para cancelar a mesma compra não repetem os efeitos. |

## 10. Estoque

| Regra | Comportamento esperado |
| --- | --- | --- |
| STK-01 | Entradas e saídas manuais registram quantidade positiva, lote e justificativa. Lotes guardam código, data de recebimento e validade opcional. Produtos sem lote comercial usam um lote interno. |
| STK-02 | O saldo disponível do produto é a soma dos saldos de seus lotes. Estoque baixo é saldo consolidado abaixo do mínimo em um produto ativo. |
| STK-03 | O ajuste de inventário informa o saldo final do lote, maior ou igual a zero. O movimento registra a diferença entre saldo novo e atual quando ela é diferente de zero. |
| STK-04 | O saldo de um lote é atualizado na mesma transação que registra o movimento imutável. A operação identifica autor, origem e chave de operação para evitar repetição de efeitos. |
| STK-05 | Saldos por lote permanecem não negativos. Baixas e estornos respeitam a disponibilidade durante a transação. |
| STK-06 | Um estorno registra o delta oposto ao movimento original e mantém referência a ele. O original permanece no histórico e só pode ser estornado uma vez. |

## 11. Financeiro e relatórios

| Regra | Comportamento esperado |
| --- | --- | --- |
| FIN-01 | Uma conta manual nasce pendente e requer tipo e descrição. |
| FIN-02 | O valor de uma conta deve ser positivo. |
| FIN-03 | A data de vencimento é obrigatória. |
| FIN-04 | `overdue` é uma classificação derivada de `pending` com vencimento anterior à data de referência. |
| FIN-05 | Uma conta pendente, inclusive vencida, aceita pagamento integral com data de pagamento. |
| FIN-06 | Uma conta cancelada permanece no histórico e não aceita pagamento. |
| FIN-07 | O cancelamento manual é reservado a contas manuais pendentes. Contas de venda ou compra são canceladas pela operação de origem. A reversão de um valor pago depende da política de estorno financeiro. |
| FIN-08 | Datas de vencimento e pagamento usam o formato de calendário `yyyy-MM-dd` no contrato. |
| FIN-09 | O esquema persiste `pending`, `paid` e `cancelled`. Apenas contas pagas apresentam data de pagamento. |
| FIN-10 | Fluxo de caixa usa pagamentos realizados pela data de pagamento. Pendências, vencidas e cancelamentos aparecem separadamente dos valores realizados. |
| REL-R01 | Relatórios operacionais excluem documentos cancelados e deixam explícitos o tenant, o período e o critério de totalização. O DRE requer valoração histórica de custo. Receita por produto e curva ABC requerem critérios de totalização e rateio de desconto. |

## 12. Produção

| Regra | Comportamento esperado |
| --- | --- | --- |
| PRH-01 | A cultura exige nome e produto do mesmo tenant. O lote preserva o produto e a unidade de saída registrados no início do ciclo. |
| PRH-02 | A duração estimada do ciclo é positiva quando informada. |
| PRH-03 | O rendimento estimado é positivo quando informado. |
| PRH-04 | Culturas com lotes vinculados permanecem cadastradas. |
| PRH-05 | O caso de uso gera `LOT-YYYYMM-NNN` com sequência mensal por tenant. O código persistido é obrigatório e único dentro da empresa. |
| PRH-06 | A data de início é obrigatória. |
| PRH-07 | A data esperada de colheita não pode ser anterior ao início. |
| PRH-08 | A quantidade plantada é positiva. Custos de mudas, insumos, mão de obra e outros são não negativos. |
| PRH-09 | Somente lotes em cultivo admitem colheita ou cancelamento. Cada lote admite uma única colheita final. |
| PRH-10 | A data real de colheita deve ser igual ou posterior à de início. A quantidade colhida é positiva. |
| PRH-11 | O lote nasce `growing`, conclui como `harvested` ou é encerrado como `cancelled`. |
| PRH-12 | A colheita registra data e perdas, cria um lote físico para o produto e lança a entrada de estoque na mesma transação. |
| PRH-13 | O custo unitário de cada ciclo colhido é a soma dos custos dividida pela quantidade colhida. O CMV por cultura considera ciclos colhidos. Custos de produção têm finalidade gerencial. |
| PRH-14 | A perda de germinação é fração de 0 a 1. A perda na colheita é quantidade não negativa, que o esquema limita à quantidade plantada. Comparações entre quantidades exigem unidades compatíveis. |

## 13. Leituras técnicas

| Regra | Comportamento esperado |
| --- | --- | --- |
| LT-01 | O registro pertence a um lote em cultivo do tenant e exige pelo menos uma medição. Registra data e responsável. |
| LT-02 | A faixa de pH aceita vai de 0 a 14. |
| LT-03 | A condutividade elétrica (EC) é não negativa. |
| LT-04 | A faixa de temperatura aceita vai de −50 a 80 °C. |
| LT-05 | Administradores e operadores do tenant podem excluir uma leitura incorreta. |

## 14. Tenant desativado e configurações

| Regra | Comportamento esperado |
| --- | --- | --- |
| TD-01 | Tenant desativado perde acesso operacional e tem a projeção de assinatura desativada. Uma assinatura só pode ser ativada para um tenant ativo. |
| TD-02 | Apenas super admins podem ativar ou desativar um tenant. Reativar a empresa deixa a liberação comercial sujeita à verificação da assinatura. |
| CONF-R01 | Administradores editam nome da empresa, documento, e-mail, telefone e endereço. Plano, atividade do tenant e atividade da assinatura são tratados por operações administrativas ou de assinatura. |
| CONF-R02 | O próprio usuário edita seu perfil global. No domínio Java, `Name` normaliza os nomes, `Phone` exige 11 dígitos e `Address` exige duas letras para a UF quando informada. |

## 15. Administração global e segurança

| Regra | Comportamento esperado |
| --- | --- | --- |
| SA-01 | A área administrativa exige sessão de escopo global e privilégio registrado em `super_admins`. |
| SA-03 | O super admin pode desativar contas e revogar sessões de terceiros. |
| SA-04 | O CMS aplica a regra do último administrador para cada vínculo atingido. |
| SA-05 | Alterações manuais de plano só aceitam códigos do catálogo. Mudanças nos limites afetam novas criações e reativações. |
| SA-06 | As categorias previstas para despesas globais são `hosting`, `tools`, `marketing`, `salary` e `other`. |
| SA-07 | O resumo mensal contabiliza despesas recorrentes a partir da data da despesa. |
| SA-08 | A projeção de MRR bruto soma os preços mensais dos tenants ativos com assinatura ativa. O ARR projeta doze meses de MRR. |
| SA-09 | Receita realizada, taxas Stripe e receita líquida realizada são métricas distintas da projeção de MRR/ARR. |
| SEC-01 | Respostas públicas retornam erros apropriados ao contrato, sem expor detalhes internos. |
| SEC-02 | Identificadores são validados na entrada. Todas as operações sobre entidades operacionais são autorizadas no tenant da sessão. |

## Cobertura no código Java

| Área | Comportamento disponível |
| --- | --- | --- |
| Cadastro | `POST /api/v1/auth/signup` normaliza o e-mail, valida os campos e rejeita duplicidade. `AuthService.signup` grava usuário, empresa, perfil e vínculo com papel `admin` em uma transação PostgreSQL. |
| Identidade | `AuthService.verifyEmail` chama a transição de domínio. `AuthService.authenticate` confere senha por `PasswordHasher`, valida o estado por `User`, grava a data do login e retorna o ID. `AuthService.changePassword` exige a senha atual. Esses métodos têm testes de unidade. |
| Tenant e vínculo | `Tenant` mantém dados cadastrais, plano, atividade e assinatura. `Membership` mantém o vínculo e seu estado ativo. As entidades têm testes de unidade. |
| Perfil | `Profile` permite alterar nome e avatar no domínio. O fluxo de autorização e atualização por API permanece pendente. |
| Outros módulos | Estoque, vendas, compras, financeiro, relatórios, produção, leituras, administração global e Stripe constam como requisitos. |

Hoje, `User.verifyEmail` muda o status da conta para `ACTIVE` sempre que o estado de verificação
é diferente de `VERIFIED`, inclusive para contas já bloqueadas ou desativadas. Implementar AUT-02
exige preservar esses estados de conta durante a confirmação.

## Decisões pendentes

| Tema | O que falta definir |
| --- | --- | --- |
| Verificação de e-mail e convite | Transporte, emissão, validade e aceitação dos convites, incluindo vincular uma conta existente e reservar vagas de um plano. A confirmação de e-mail precisa de prova de posse para chamar `verifyEmail` por API. |
| Sessões e senhas | Como selecionar e trocar o tenant da sessão, aplicar a política de cadastro à troca e à recuperação e decidir o efeito dessas operações nas outras sessões. O tratamento da reutilização da senha atual ainda precisa ser definido. |
| Onboarding e papéis | Onde gravar a conclusão ou o salto do onboarding e como o contrato trata a atribuição de múltiplos papéis a um vínculo. |
| Assinatura e catálogo | Associação de tenant a cliente e assinatura Stripe, estados externos que dão acesso, vigência de ajustes manuais e publicação de novos preços. |
| Compras, vendas e estoque | Alocação de lotes em saídas e compras, política de validade, vencimento das contas de venda e compra, forma de pagamento ausente e cancelamento depois de um pagamento. |
| Produção | Unidades e conversão entre plantio, perda e estoque, tratamento de perda total, regra de arredondamento e agregação de custos e perdas entre ciclos. |
| Relatórios | Valoração do estoque para CMV de vendas, rateio de descontos por item, critérios da curva ABC, cálculo do resultado do período e formato final de exportação CSV. |
| Administração global | Persistência de despesas, política de recorrência e métricas de MRR/ARR líquidos conciliadas com os dados do Stripe. |
