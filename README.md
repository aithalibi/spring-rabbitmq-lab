# TP 31 - Microservices Spring Boot avec RabbitMQ

Travail realise dans le cadre du lab **MLIAEdu - Plateforme d'apprentissage IA**.

Ce depot regroupe les **deux mini-projets** du TP :

| # | Mini-projet | Dossiers | Role |
|---|-------------|----------|------|
| 1 | Messagerie JSON avec RabbitMQ | `producer/` + `consumer/` | Un producteur publie un `CustomMessage` en JSON, un consommateur l'affiche |
| 2 | Producer -> RabbitMQ -> Consumer + MySQL | `producer-mysql/` + `consumer-mysql/` | Un producteur envoie un `User` sur une queue, le consommateur le persiste en base |

---

## Mini-projet 1 - Messagerie JSON

```
Producer (8123)              RabbitMQ (5672)                  Consumer (8223)
POST /publish --> 2ite_micro_message_exchange --> 2ite_micro_message_queue --> @RabbitListener --> GET /messages
```

| Element | Valeur |
|---------|--------|
| Package | `com.oussama.rabbitmicro` |
| Exchange | `2ite_micro_message_exchange` (topic) |
| Queue | `2ite_micro_message_queue` |
| Routing key | `message_routingKey` |
| Convertisseur | `Jackson2JsonMessageConverter` |

### Lancer

```bash
cd consumer && ./mvnw spring-boot:run       # Windows : mvnw.cmd spring-boot:run
cd producer && ./mvnw spring-boot:run       # Windows : mvnw.cmd spring-boot:run
```

### Tester

```bash
curl -X POST http://localhost:8123/publish \
  -H "Content-Type: application/json" \
  -d '{"message":"je suis oussama de 2ite"}'
# -> Message Published

curl http://localhost:8223/messages
# -> [{"messageId":"...","message":"je suis oussama de 2ite","messageDate":"..."}]
```

Le consommateur affiche egalement le message dans sa console :

```
CustomMessage(messageId=..., message=je suis oussama de 2ite, messageDate=...)
```

---

## Mini-projet 2 - Producer -> RabbitMQ -> Consumer + MySQL

```
Producer (8081)                  RabbitMQ (5672)                  Consumer (8080)
POST /api/produce --> user.exchange --> user.queue --> @RabbitListener --> table `user` (MySQL)
                      (routing key: user.routingkey)                       GET /users
```

| Element | Producteur | Consommateur |
|---------|-----------|--------------|
| Artifact | `microservices-messaging-producer` | `microservices-messaging-consumer` |
| Package | `oussama.microservices.messaging` | `oussama.microservices.messagingconsumer` |
| Port | 8081 | 8080 |
| Role | `POST /api/produce` | persiste en base + `GET /users` |

| Element | Valeur |
|---------|--------|
| Exchange | `user.exchange` (direct, durable) |
| Queue | `user.queue` (durable) |
| Routing key | `user.routingkey` |
| Base | MySQL `testdb`, table `user` (`ddl-auto: update`) |

### Preparer MySQL

```sql
CREATE DATABASE IF NOT EXISTS testdb;
```

La configuration par defaut suppose un MySQL local sur `3306`, utilisateur `root`, **sans mot de passe**
(modifiable dans `consumer-mysql/src/main/resources/application.yml`).

Sous Docker :

```bash
docker run -d --name mysql-lab -e MYSQL_ALLOW_EMPTY_PASSWORD=yes -e MYSQL_DATABASE=testdb -p 3306:3306 mysql:8.0
```

### Lancer

```bash
cd consumer-mysql && ./mvnw spring-boot:run    # demarrer le consommateur en premier (cree la queue)
cd producer-mysql && ./mvnw spring-boot:run
```

### Tester

```bash
curl -X POST http://localhost:8081/api/produce \
  -H "Content-Type: application/json" \
  -d '{"userId":"1","userName":"oussama"}'
# -> user sent: User(userId=1, userName=oussama)

curl http://localhost:8080/users
# -> [{"id":1,"userId":"1","userName":"oussama"}]

mysql -uroot -e "SELECT * FROM testdb.user;"
# -> id | user_id | user_name
#    1  | 1       | oussama
```

Logs attendus cote consommateur :

```
persisted User(id=1, userId=1, userName=oussama)
User recieved: User(id=1, userId=1, userName=oussama)
```

---

## Prerequis communs

- Java 17+
- RabbitMQ (5672, management sur 15672) :

```bash
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management
```

- Maven (ou les wrappers `mvnw` / `mvnw.cmd` inclus)

## Structure du depot

```
.
|-- producer/         # mini-projet 1 - producteur JSON
|-- consumer/         # mini-projet 1 - consommateur JSON
|-- producer-mysql/   # mini-projet 2 - producteur vers user.exchange
`-- consumer-mysql/   # mini-projet 2 - consommateur + persistance MySQL
```

Chaque dossier est un projet Maven Spring Boot autonome (son `pom.xml`, son wrapper et son fichier de configuration).

## Notes d'implementation

- Le TP mentionne `JacksonJsonMessageConverter` : cette classe n'existe pas dans Spring AMQP 3.x, la classe
  equivalente utilisee ici est `Jackson2JsonMessageConverter` (meme role : serialisation JSON des messages).
- Le TP mentionne `javax.persistence` (Spring Boot 2) : le projet etant en Spring Boot 3.5 / Java 17, les annotations
  sont celles de `jakarta.persistence`.
- Le consommateur du mini-projet 2 remet l'`id` a `null` avant `save()` pour laisser MySQL generer la cle primaire.