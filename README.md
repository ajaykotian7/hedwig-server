# hedwig-server

Chat server for [hedwig](https://github.com/ajaykotian7/hedwig), an Android chat app.
It's moving from Firebase to its own backend. A React web client comes next.

**Stack:** Java 25 · Spring Boot 4 · PostgreSQL 18 · Flyway · Docker

## Run locally
```bash
docker compose up -d        # Postgres on localhost:5432
./mvnw spring-boot:run      # API on localhost:8080
curl localhost:8080/api/health
```

Optional dev data (4 users, 3 chats, 30,000 messages):
```bash
docker compose exec -T postgres psql -U hedwig -d hedwig -v ON_ERROR_STOP=1 < dev/seed.sql
```

## Tests
```bash
./mvnw test                 # needs Docker running: Testcontainers starts a throwaway Postgres
```

## Data model
Flyway owns the schema (`src/main/resources/db/migration`). Hibernate only checks the entities against it.

```mermaid
erDiagram
    users ||--o{ chat_participants : "is in"
    chats ||--|{ chat_participants : "has"
    chats ||--o{ messages : "contains"
    users ||--o{ messages : "sends"
    users |o--o{ chats : "last sender of"

    users {
        uuid id PK
        text phone_number UK
        text name "null until profile setup"
        text about
        timestamptz created_at
        timestamptz updated_at
    }
    chats {
        uuid id PK
        text direct_key UK "sorted user ids"
        text last_message_text
        timestamptz last_message_at
        uuid last_sender_id FK
        timestamptz created_at
    }
    chat_participants {
        uuid chat_id PK, FK
        uuid user_id PK, FK
        int unread_count
        timestamptz last_read_at
    }
    messages {
        uuid id PK "made by the client"
        uuid chat_id FK
        uuid sender_id FK
        text text
        timestamptz created_at
    }
```

- **`chat_participants`** links users and chats, and holds each member's unread count. That count drives both the unread badge and the read ticks.
- **`chats.direct_key` is unique,** so two users can never end up with two chats.
- **Message ids come from the client,** so a retried send can't create a duplicate.
- **`messages (chat_id, created_at)` is indexed,** so a chat's latest page is read straight from the index.
- **Each chat's last message is copied onto `chats`,** so the chats list never has to search `messages`.