[![Hortavante](docs/images/logo/hortavante.svg#gh-light-mode-only)](https://github.com/BrunoFelixDeSousa/hortavante-api#gh-light-mode-only)
[![Hortavante](docs/images/logo/hortavante.svg#gh-dark-mode-only)](https://github.com/BrunoFelixDeSousa/hortavante-api#gh-dark-mode-only)

# Sistema Hortavante

## Visão geral

O Hortavante é uma plataforma de gestão para negócios de horticultura, como hortas e produtores que cultivam em sistemas hidropônicos ou em solo.

## Escopo planejado

O backend centralizará as regras de negócio da plataforma nos seguintes módulos:

- autenticação e autorização por usuário e tenant;
- gestão de usuários, perfis, roles e permissões;
- controle de planos e acesso comercial;
- cadastro de produtos, categorias e estoque;
- integração com clientes, fornecedores e dados operacionais;
- suporte a múltiplas empresas/tenants com isolamento funcional.

## Stack tecnológica

- Java 25
- Quarkus 4.x
- Maven
- PostgreSQL 18 com migrações Flyway
