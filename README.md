# Hotel Management System

Sistema de gerenciamento hoteleiro desenvolvido com arquitetura de microsserviços, utilizando Java, Quarkus, REST APIs e MySQL.

O projeto simula operações comuns de um hotel, como gerenciamento de hóspedes, quartos, reservas, pagamentos e avaliações. Cada microsserviço possui sua própria responsabilidade e banco de dados, comunicando-se com os demais por meio de requisições HTTP.

## 1. Tecnologias utilizadas

- **Java** – linguagem de programação.
- **Quarkus** – framework para desenvolvimento dos microsserviços.
- **REST API** – comunicação entre os serviços.
- **Hibernate ORM with Panache** – persistência e gerenciamento de entidades.
- **MySQL** – bancos de dados relacionais.
- **Docker Compose** – gerenciamento dos containers dos bancos de dados.
- **Maven** – gerenciamento de dependências e build.

## 2. Arquitetura do projeto

O sistema é dividido em cinco microsserviços independentes:

| Microsserviço | Responsabilidade |
|---|---|
| Guests | Gerenciamento de hóspedes. |
| Rooms | Gerenciamento de quartos e disponibilidade. |
| Reservations | Gerenciamento de reservas e operações de check-in/check-out. |
| Reviews | Gerenciamento de avaliações. |
| Payments | Gerenciamento e confirmação de pagamentos. |

Cada microsserviço possui seu próprio banco de dados MySQL, evitando o compartilhamento direto de estruturas de persistência entre os serviços.

A comunicação entre os microsserviços acontece por meio de APIs REST, utilizando o REST Client do Quarkus.

## 3. Executando o projeto

### 3.1. Pré-requisitos

Antes de iniciar, certifique-se de possuir:

- Docker.
- Docker Compose.
- JDK 21.
- Maven (ou Maven Wrapper disponibilizado nos projetos).
- Uma IDE com suporte a Java, como IntelliJ IDEA ou Eclipse.

### 3.2. Inicializando os bancos de dados

O primeiro passo é iniciar os containers responsáveis pelos bancos de dados.

Na raiz do projeto, onde está localizado o arquivo `docker-compose.yml`, execute:

```bash
docker compose up -d
```

Esse comando inicializa os cinco containers MySQL em segundo plano.

Para verificar se todos foram iniciados corretamente:

```bash
docker compose ps
```

Os bancos de dados são disponibilizados nas seguintes portas:

| Banco de dados | Porta local | Database |
|---|---:|---|
| Guests | 3307 | guests_db |
| Rooms | 3308 | rooms_db |
| Reservations | 3309 | reservations_db |
| Reviews | 3310 | reviews_db |
| Payments | 3311 | payments_db |

### 3.3. Persistência dos dados

Os bancos utilizam volumes nomeados do Docker para garantir a persistência dos dados.

Os volumes configurados são:

- `guests_data`
- `rooms_data`
- `reservations_data`
- `reviews_data`
- `payments_data`

Isso significa que os dados continuam armazenados mesmo depois que os containers são interrompidos ou removidos.

Para interromper os containers:

```bash
docker compose down
```

Para interromper os containers e remover também os volumes, apagando os dados persistidos:

```bash
docker compose down -v
```

**Atenção:** o segundo comando remove permanentemente os dados armazenados nesses volumes.

### 3.4. Executando os microsserviços

Com os bancos de dados inicializados, os microsserviços podem ser executados individualmente pela IDE, utilizando o modo de desenvolvimento do Quarkus.

Em cada projeto, execute:

```bash
./mvnw quarkus:dev
```

No Windows, utilize:

```bash
mvnw.cmd quarkus:dev
```

Os microsserviços devem ser iniciados individualmente, respeitando suas configurações de portas e dependências.

**Importante:** nesta configuração, os microsserviços são executados diretamente na máquina host, enquanto os bancos de dados permanecem nos containers Docker.

Por esse motivo, as conexões JDBC utilizam `localhost` e as respectivas portas publicadas pelo Docker Compose.

## 4. Configuração dos bancos de dados

Cada microsserviço possui suas próprias configurações de conexão no arquivo `application.properties`.

Exemplo de configuração do microsserviço Reservations:

```properties
quarkus.http.port=8083

quarkus.datasource.db-kind=mysql
quarkus.datasource.username=reservations_user
quarkus.datasource.password=reservations_dev
quarkus.datasource.jdbc.url=jdbc:mysql://localhost:3309/reservations_db

quarkus.hibernate-orm.schema-management.strategy=update
```

Exemplo de configuração do microsserviço Rooms:

```properties
quarkus.http.port=8082

quarkus.datasource.db-kind=mysql
quarkus.datasource.username=rooms_user
quarkus.datasource.password=rooms_dev
quarkus.datasource.jdbc.url=jdbc:mysql://localhost:3308/rooms_db

quarkus.hibernate-orm.schema-management.strategy=update
```

As credenciais devem corresponder às definidas nas variáveis de ambiente do `docker-compose.yml`.

## 5. Comunicação entre microsserviços

A comunicação entre os serviços é realizada por meio de APIs REST.

O Quarkus REST Client é utilizado para consumir os endpoints disponibilizados pelos demais microsserviços.

Por exemplo, durante o processo de check-in, o microsserviço Reservations realiza uma requisição ao microsserviço Rooms para atualizar a disponibilidade do quarto.

Exemplo de configuração do cliente REST:

```java
@RegisterRestClient(
    configKey = "rooms",
    baseUri = "http://localhost:8082/rooms"
)
public interface RoomService {
    
    // Operações disponibilizadas pelo microsserviço Rooms
}
```

Como os microsserviços são executados diretamente na máquina host, os endereços de comunicação utilizam `localhost` e as portas configuradas em cada aplicação.

## 6. Exemplos de funcionalidades

Algumas das operações implementadas no sistema incluem:

- Cadastro e consulta de hóspedes.
- Cadastro e consulta de quartos.
- Controle de disponibilidade dos quartos.
- Criação e gerenciamento de reservas.
- Validação da existência de hóspedes e quartos durante a criação de reservas.
- Controle de status das reservas.
- Check-in e check-out.
- Gerenciamento de pagamentos.
- Validação do valor do pagamento em relação ao preço da reserva.
- Confirmação de pagamentos.
- Gerenciamento de avaliações.

## 7. Visualização dos bancos de dados

É possível utilizar ferramentas gráficas para visualizar e administrar os bancos de dados.

Uma opção é o **MySQL Workbench**.

Para estabelecer uma conexão, utilize:

| Configuração | Valor |
|---|---|
| Hostname | `127.0.0.1` |
| Port | Porta correspondente ao banco |
| Username | Usuário configurado no Compose |
| Password | Senha configurada no Compose |

Cada banco deve ser acessado individualmente, respeitando sua respectiva porta.

## 8. Considerações sobre a arquitetura

O projeto adota alguns princípios importantes da arquitetura de microsserviços:

- **Separação de responsabilidades:** cada serviço possui um domínio específico.
- **Database per Service:** cada microsserviço possui seu próprio banco de dados.
- **Comunicação via APIs REST:** os serviços interagem por meio de contratos HTTP.
- **Baixo acoplamento:** os serviços não acessam diretamente os bancos de dados uns dos outros.
- **Persistência independente:** cada serviço gerencia seus próprios dados.

O projeto tem como objetivo explorar na prática o desenvolvimento de sistemas distribuídos, a comunicação entre microsserviços, a persistência de dados e a utilização de containers para infraestrutura.
