# API de pedidos

Neste projeto, meu foco é praticar como uma API em Java representa uma compra, desde o cadastro do cliente até o cálculo do total do pedido. A proposta vem da seção 22 do curso [Java Completo — Programação Orientada a Objetos + Projetos](https://www.udemy.com/course/java-curso-completo/), do Nelio Alves.

Uma pergunta que ajuda a entender a modelagem é **o que acontece com uma compra antiga quando o preço de um produto muda?** Aqui, cada item guarda o preço unitário da venda. Assim, dá para atualizar o catálogo sem alterar o total de um pedido anterior.

## Como testar em poucos minutos

Com **Java 21** e **Maven 3.9** instalados, execute na pasta do `pom.xml`:

```sh
mvn spring-boot:run
```

O perfil padrão usa H2 em memória e carrega [dados de exemplo](src/main/resources/demo.sql). Ao reiniciar a aplicação, a base de demonstração volta ao estado inicial.

Abra [GET /orders/1](http://127.0.0.1:8080/orders/1). Esse é o pedido que uso para conferir o cálculo.

| Produto | Quantidade | Preço na venda | Subtotal |
| --- | ---: | ---: | ---: |
| Guia Java | 2 | R$ 15,00 | R$ 30,00 |
| Cabo USB | 1 | R$ 8,00 | R$ 8,00 |
| **Total** | | | **R$ 38,00** |

Compare com [GET /orders/2](http://127.0.0.1:8080/orders/2). O segundo pedido ainda aguarda pagamento, por isso o campo `payment` vem como `null`.

### Console do H2

Com o perfil `test`, abra [o console local](http://127.0.0.1:8080/h2-console/). Use a URL JDBC `jdbc:h2:mem:pedidos`, usuário `sa` e senha em branco. Para conferir o cálculo, execute:

```sql
SELECT SUM(quantity * price) AS total
FROM tb_order_item
WHERE order_id = 1;
```

O console fica disponível apenas no perfil de testes e aceita acesso local. Use dados fictícios.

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

- **Item do pedido.** A combinação de pedido e produto identifica o item. Duas unidades do mesmo produto ocupam uma linha com quantidade 2.
- **Valores monetários.** Uso `BigDecimal` para multiplicar o preço pela quantidade e somar os subtotais sem depender da representação binária de ponto flutuante.
- **DTOs.** Os [DTOs de entrada](src/main/java/br/dev/pedidos/dto/request) validam os dados de cadastro e atualização. Os [DTOs de saída](src/main/java/br/dev/pedidos/dto/response) definem o que aparece no JSON. Por exemplo, um pedido inclui o cliente, mas o cliente dentro desse pedido não traz de volta a lista de compras.

## Endpoints

O cadastro de clientes tem CRUD completo. Pedidos, produtos e categorias estão disponíveis para consulta.

| Método | Rota | Resultado |
| --- | --- | --- |
| GET | `/users`, `/users/{id}` | Lista ou detalhes de um cliente |
| POST | `/users` | Cria um cliente e devolve o endereço em `Location` |
| PUT | `/users/{id}` | Atualiza nome, e-mail e telefone |
| DELETE | `/users/{id}` | Exclui um cliente sem pedidos |
| GET | `/orders`, `/orders/{id}` | Pedidos com itens, subtotais e pagamento |
| GET | `/products`, `/products/{id}` | Produtos com suas categorias |
| GET | `/categories`, `/categories/{id}` | Categorias do catálogo |

Exemplo de corpo para `POST /users`:

```json
{
  "name": "Bia",
  "email": "bia@example.com",
  "phone": "11999990003",
  "password": "exemplo-local"
}
```

No cadastro, `password` é obrigatório. A API usa PBKDF2 do Spring Security Crypto para gravar apenas o hash e nunca inclui a senha no JSON de resposta. Isso não implementa login. Para atualizar o contato, envie apenas os três campos abaixo em `PUT /users/{id}`. A senha permanece a mesma.

```json
{
  "name": "Beatriz",
  "email": "bia@example.com",
  "phone": "11999990003"
}
```

O cadastro retorna `201`. Repetir o e-mail gera `409`, assim como tentar excluir um cliente com pedidos. Dados inválidos retornam `400` e um ID inexistente retorna `404`. Há exemplos prontos em [pedidos.http](pedidos.http).

## Organização do código

Para acompanhar uma consulta, sugiro começar por [OrderResource](src/main/java/br/dev/pedidos/resource/OrderResource.java), seguir para [OrderService](src/main/java/br/dev/pedidos/service/OrderService.java) e depois abrir [OrderRepository](src/main/java/br/dev/pedidos/repository/OrderRepository.java). O Spring Data JPA faz a busca. O cálculo do total fica na própria classe [Order](src/main/java/br/dev/pedidos/domain/Order.java).

A aplicação usa Spring Boot 3.5.14, Spring Web, Spring Data JPA, Hibernate, Bean Validation e Lombok.

## Banco de dados

| Perfil | Banco | Comportamento |
| --- | --- | --- |
| `test` (padrão) | H2 | Recria a estrutura e carrega os exemplos |
| `dev` | PostgreSQL | Atualiza a estrutura com Hibernate |
| `prod` | PostgreSQL | Valida uma estrutura já existente |

Para usar PostgreSQL, crie uma base de estudo vazia e configure `DB_URL` (por exemplo, `jdbc:postgresql://127.0.0.1:5432/pedidos`), `DB_USER` e `DB_PASSWORD` no ambiente. Selecione o perfil antes de iniciar. Exemplo no PowerShell:

```powershell
$env:SPRING_PROFILES_ACTIVE = "dev"
mvn spring-boot:run
```

Os perfis PostgreSQL começam sem os exemplos do H2. Para usar `prod` diretamente em um banco vazio, aplique [schema.sql](schema.sql) com o cliente psql 16 atualizado antes de iniciar. Se as tabelas já existem, não reaplique o script. Para atualizar uma base da versão anterior sem perder dados, aplique antes da validação:

```sql
ALTER TABLE tb_user ADD COLUMN IF NOT EXISTS password_hash varchar(255);
```

A coluna permite valores nulos para os registros antigos e os exemplos de demonstração.

## Testes

```sh
mvn test
```

Os [nove testes](src/test/java/br/dev/pedidos/PedidosTest.java) cobrem o ciclo de cadastro, erros de entrada, proteção de clientes com pedidos, consultas ao catálogo, totais e preservação do preço de venda. Também verificam a identidade das entidades, as coleções e o tratamento da senha.

## Limites da versão atual

A API é de estudo e roda localmente em `127.0.0.1:8080`. Não há autenticação, processamento financeiro ou criação de pedidos por HTTP. Use dados fictícios.
