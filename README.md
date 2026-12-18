# Lab : Producteur / Consommateur avec Spring Boot + RabbitMQ

Projet réalisé dans le cadre du lab **MLIAEdu – Plateforme d'apprentissage IA**.

Deux applications Spring Boot communiquent via RabbitMQ :
- **producer** : publie des `CustomMessage` (JSON) sur un exchange topic.
- **consumer** : écoute la queue liée à cet échange et affiche les messages reçus.

## Architecture

```
Producer (port 8123)                         RabbitMQ (5672)                    Consumer (port 8223)
POST /publish  -->  TopicExchange  -->  Queue 2ite_micro_message_queue  -->  @RabbitListener  -->  GET /messages
```

| Élément       | Valeur                       |
|---------------|------------------------------|
| Exchange      | `2ite_micro_message_exchange` (topic) |
| Queue         | `2ite_micro_message_queue`   |
| Routing key   | `message_routingKey`         |

## Prérequis

- Java 17+
- Docker (pour RabbitMQ) ou une installation locale de RabbitMQ
- Aucun Maven requis : les wrappers `mvnw` / `mvnw.cmd` sont inclus

### Lancer RabbitMQ

```bash
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management
```

Console d'administration : http://localhost:15672 (guest / guest)

## Lancer les applications

```bash
# Terminal 1 : consommateur
cd consumer
./mvnw spring-boot:run        # Windows : mvnw.cmd spring-boot:run

# Terminal 2 : producteur
cd producer
./mvnw spring-boot:run        # Windows : mvnw.cmd spring-boot:run
```

## Tester

```bash
# Envoyer un message (POST JSON)
curl -X POST http://localhost:8123/publish \
  -H "Content-Type: application/json" \
  -d '{"message":"Bonjour RabbitMQ"}'

# Version rapide en GET (navigateur)
# http://localhost:8123/publish/Bonjour

# Consulter les messages reçus par le consommateur
curl http://localhost:8223/messages
```

Le consommateur affiche aussi chaque message dans la console :

```
CustomMessage(messageId=..., message=Bonjour RabbitMQ, messageDate=...)
```

## Structure

```
.
├── producer/   # application Spring Boot qui publie les messages
└── consumer/   # application Spring Boot qui consomme les messages
```

Chaque projet est indépendant (son propre `pom.xml`, wrapper Maven et `application.properties`).

## Points clés

- `MQConfig` déclare la `Queue`, le `TopicExchange`, le `Binding` et un `Jackson2JsonMessageConverter`.
- Le `RabbitTemplate` est configuré avec ce convertisseur : les objets sont envoyés en JSON.
- Le consommateur désérialise automatiquement le JSON vers `CustomMessage` via son `@RabbitListener`.
- `/messages` permet de vérifier le bon fonctionnement sans lire la console.
