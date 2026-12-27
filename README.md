# Order Management API

API REST para gerenciamento de clientes e consulta de pedidos, produtos e categorias. Cada pedido reúne os itens da compra, os subtotais, o valor total e os dados de pagamento, quando disponíveis.

**Tecnologias** · Java 21, Spring Boot 3.5.14, Spring Web, Spring Data JPA, Hibernate, Bean Validation, Lombok, H2 e PostgreSQL.

## Execução local

Com Java 21 e Maven 3.9 instalados, execute na raiz do projeto.

```sh
mvn spring-boot:run
```

A API inicia em `http://127.0.0.1:8080`. O perfil padrão cria um banco H2 em memória e carrega [dados de demonstração](src/main/resources/demo.sql) a cada inicialização.

| Consulta | Resultado esperado |
| --- | --- |
| [GET /orders/1](http://127.0.0.1:8080/orders/1) | Pedido pago com dois itens e total de R$ 38,00 |
| [GET /orders/2](http://127.0.0.1:8080/orders/2) | Pedido aguardando pagamento, com `payment` igual a `null` |

## Endpoints

| Método | Rota | Resultado |
| --- | --- | --- |
| GET | `/users`, `/users/{id}` | Lista ou detalhes de um cliente |
| POST | `/users` | Cria um cliente e devolve o endereço em `Location` |
| PUT | `/users/{id}` | Atualiza nome, e-mail e telefone |
| DELETE | `/users/{id}` | Exclui um cliente sem pedidos |
| GET | `/orders`, `/orders/{id}` | Pedidos com itens, subtotais e pagamento |
| GET | `/products`, `/products/{id}` | Produtos com suas categorias |
| GET | `/categories`, `/categories/{id}` | Categorias do catálogo |

### Cadastro de cliente

`POST /users` retorna `201 Created` com a URL do recurso no cabeçalho `Location`. O campo `password` é obrigatório. A aplicação armazena apenas o hash PBKDF2 e omite a senha nas respostas.

```json
{
  "name": "Bia",
  "email": "bia@example.com",
  "phone": "11999990003",
  "password": "exemplo-local"
}
```

### Atualização de cliente

`PUT /users/{id}` exige nome, e-mail e telefone. A operação preserva o identificador e a senha.

```json
{
  "name": "Beatriz",
  "email": "bia@example.com",
  "phone": "11999990003"
}
```

### Respostas de erro

| Status HTTP | Condição |
| --- | --- |
| `400 Bad Request` | JSON inválido, campo desconhecido ou falha de validação |
| `404 Not Found` | Recurso inexistente |
| `409 Conflict` | E-mail já cadastrado ou tentativa de excluir cliente com pedidos vinculados |

O arquivo [pedidos.http](pedidos.http) contém exemplos de requisições para execução local.

## Modelo de domínio

```mermaid
classDiagram
    User "1" -- "0..*" Order : cliente
    Order --> OrderStatus : estado
    Order "1" -- "0..1" Payment
    Order "1" *-- "0..*" OrderItem
    OrderItem "0..*" -- "1" Product
    Product "*" -- "*" Category
    OrderItem : int quantity
    OrderItem : BigDecimal price
    OrderItem : getSubTotal()
    Order : getTotal()
```

A chave composta de [OrderItem](src/main/java/br/dev/pedidos/domain/OrderItem.java) identifica cada item pelo par `order_id` e `product_id`. O item registra a quantidade e o preço unitário no momento da venda. Alterações posteriores no catálogo preservam o valor dos pedidos anteriores.

[Order.getTotal()](src/main/java/br/dev/pedidos/domain/Order.java) soma os subtotais dos itens usando `BigDecimal`. Cada pedido admite no máximo um pagamento, identificado pela mesma chave do pedido.

## Arquitetura

| Camada | Responsabilidade |
| --- | --- |
| [Resource](src/main/java/br/dev/pedidos/resource) | Rotas HTTP, validação das requisições e tratamento de erros |
| [Service](src/main/java/br/dev/pedidos/service) | Coordenação das operações e controle transacional |
| [Repository](src/main/java/br/dev/pedidos/repository) | Persistência e consultas via Spring Data JPA |
| [Domain](src/main/java/br/dev/pedidos/domain) | Entidades, associações e regras de cálculo |
| [Request](src/main/java/br/dev/pedidos/dto/request) e [Response](src/main/java/br/dev/pedidos/dto/response) | Contratos de entrada e saída da API |

## Banco de dados

| Perfil | Banco | Comportamento |
| --- | --- | --- |
| `test` (padrão) | H2 | Recria a estrutura e carrega os exemplos |
| `dev` | PostgreSQL | Atualiza a estrutura com Hibernate |
| `prod` | PostgreSQL | Valida uma estrutura já existente |

### H2

O [console H2](http://127.0.0.1:8080/h2-console/) aceita conexões locais apenas no perfil `test`. Use a URL JDBC `jdbc:h2:mem:pedidos`, o usuário `sa` e a senha em branco.

### PostgreSQL

Configure as variáveis de ambiente `DB_URL`, `DB_USER` e `DB_PASSWORD`. Para uma instância local, a URL JDBC pode seguir o formato `jdbc:postgresql://127.0.0.1:5432/pedidos`.

Para iniciar com o perfil de desenvolvimento no PowerShell, execute na raiz do projeto.

```powershell
$env:SPRING_PROFILES_ACTIVE = "dev"
mvn spring-boot:run
```

Os perfis PostgreSQL não carregam os dados de demonstração. Para iniciar em `prod` com um banco vazio, aplique [schema.sql](schema.sql) uma única vez com o cliente psql 16 atualizado. Em bases da versão anterior, adicione a coluna de hash antes da validação do esquema.

```sql
ALTER TABLE tb_user ADD COLUMN IF NOT EXISTS password_hash varchar(255);
```

## Testes

```sh
mvn test
```

A [suíte de testes](src/test/java/br/dev/pedidos/PedidosTest.java) usa JUnit e MockMvc para verificar o CRUD de clientes, a validação de entradas, os conflitos de integridade, o tratamento de senhas, as consultas e os cálculos dos pedidos.

## Escopo

Projeto de estudo baseado na seção 22 do curso [Java Completo — Programação Orientada a Objetos + Projetos](https://www.udemy.com/course/java-curso-completo/), de Nelio Alves. A versão atual não inclui autenticação, processamento financeiro ou criação de pedidos por HTTP. Use dados fictícios no ambiente local.
