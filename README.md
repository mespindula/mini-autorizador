# Mini Autorizador - VR Benefícios

API RESTful para autorização de transações de Vale Refeição e Vale Alimentação, simulando um sistema de autorização de cartões.

---

## Visão Geral

O Mini Autorizador é uma aplicação desenvolvida em Java com Spring Boot que permite:

- Criar cartões com saldo inicial de R$500,00
- Consultar saldo de cartões existentes
- Autorizar transações, verificando se o cartão existe, se a senha está correta e se há saldo suficiente para débito

---

## Tecnologias Utilizadas

- Java 21
- Spring Boot 3.5.x
- Spring Data MongoDB
- Maven
- Lombok
- Spring Security (Autenticação Basic)
- JUnit 5 / Mockito
- Swagger (Springdoc OpenAPI)
- Arquitetura Hexagonal, DDD e princípios SOLID

---

## Como Executar

### Pré-requisitos

- Java 21 instalado
- Maven 3.8+ instalado
- Docker e Docker Compose instalados (para banco de dados)

### 1. Clonar repositório

```bash
git clone https://github.com/mespindula/mini-autorizador.git
cd mini-autorizador
