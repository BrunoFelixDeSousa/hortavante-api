# Fluxos de autenticação e autorização

O Hortavante API é responsável por credenciais, confirmação de e-mail, recuperação de senha, emissão e revogação de sessões e autorização. As contas e os vínculos ficam no PostgreSQL da aplicação. O [contrato REST](REST_ENDPOINTS.md) descreve o cadastro disponível e as demais rotas planejadas.

## Comportamento no Java

| Operação | Comportamento atual |
| ---------- | --------------------- |
| Cadastro | `POST /api/v1/auth/signup` chama `SignupUseCase`, implementado por `AuthService`. O serviço valida os dados, normaliza o e-mail e chama `RegisterTenantUseCase`; a conta pendente, o tenant ativo no plano Básico sem assinatura, o perfil e o vínculo ativo com papel `admin` são gravados na mesma transação PostgreSQL. |
| Verificação | `AuthService.verifyEmail` recebe o ID do usuário. O domínio marca o e-mail como verificado e muda o status da conta para `ACTIVE`, inclusive se ela tiver sido bloqueada ou desativada antes da confirmação. |
| Autenticação | `AuthService.authenticate` verifica a senha e registra o horário do login via `Clock`. O domínio exige conta ativa e e-mail verificado. O serviço devolve o UUID do usuário. |
| Troca de senha | `AuthService.changePassword` verifica a senha atual e armazena o hash da nova por meio das portas da aplicação. |

O backend gera e verifica exclusivamente hashes Argon2id em formato PHC, com salt aleatório por hash, 19 MiB de memória, duas iterações e paralelismo 1.

A conta aguarda confirmação. A emissão da credencial de confirmação, o envio de e-mail e a criação de sessões fazem parte das etapas seguintes.

## Do cadastro ao primeiro acesso

1. O cadastro recebe e-mail, senha, nome e empresa. A API retorna `201` após gravar a conta, o perfil, o tenant e o vínculo com papel `admin` em uma única transação.
2. O usuário confirma o e-mail por meio de uma credencial de uso único enviada para o endereço cadastrado. A confirmação ativa apenas uma conta pendente. O armazenamento da credencial e a proteção da transição de uma conta bloqueada ou desativada ainda precisam ser implementados.
3. No login o backend valida as credenciais. Com mais de um vínculo ativo, o usuário escolhe a empresa da sessão. A seleção e a troca de empresa ainda precisam de um contrato de transporte.
4. O administrador pode completar ou pular o onboarding. Com assinatura ativa, segue para o dashboard. Sem assinatura ativa, segue para a escolha de plano. Operador e financeiro sem assinatura recebem orientação para procurar o administrador.

## Sessões planejadas

- O acesso usa JWT assinado com RS256 via SmallRye JWT, validade de 15 minutos e claim `sid` que referencia `auth_sessions`.
- A sessão operacional tem escopo `tenant` e fica ligada ao usuário e à empresa selecionada. A sessão administrativa global tem escopo `global`, sem tenant, e requer o privilégio de super admin.
- O backend consulta a sessão e o estado do usuário, do tenant e do vínculo em cada requisição. Os papéis efetivos vêm do vínculo. Uma sessão de tenant precisa de assinatura ativa para rotas operacionais, com acesso preservado aos fluxos necessários para perfil, onboarding, assinatura e saída.
- A renovação usa um refresh token opaco com hash persistido. Cada uso gira o token dentro da sessão, cuja validade absoluta é de 30 dias. O reuso de um token já consumido revoga a sessão.
- O logout revoga a sessão atual. A remoção de um membro desativa apenas o vínculo daquela empresa e revoga suas sessões associadas.

## Recuperação e troca de senha planejadas

O usuário solicita recuperação por e-mail com resposta pública uniforme. O token opaco de recuperação é de uso único, tem validade de uma hora no modelo alvo e é armazenado como hash. O link abre a tela de redefinição, que envia o token junto da nova senha. A troca autenticada usa a senha atual. As regras de negócio propõem de 6 a 128 caracteres como política comum. O efeito de cada fluxo sobre outras sessões ainda precisa ser definido.

## Convite e acesso administrativo

O administrador convida um usuário para o tenant respeitando o limite do plano. Se o e-mail já existe, o fluxo deve preservar as credenciais e os vínculos da conta. A API controla a emissão e o aceite do convite. A credencial e o canal de entrega ainda precisam ser especificados.

O super admin pode usar uma tela de entrada própria com a mesma identidade global. O backend exige o privilégio em `super_admins` e uma sessão de escopo global para rotas do CMS. Alterar um papel operacional exige identificar o tenant do vínculo. As regras de último administrador também se aplicam ao CMS.

A [matriz de papéis](BUSINESS_RULES.md#3-papéis-e-permissões) e as [permissões por rota](REST_ENDPOINTS.md) especificam quais ações cada papel pode executar.
