# Mermaid.js Visual Diagramming Standards & Safeguards

## 1. Syntax Safeguards & Character Escaping
To prevent rendering failures when generating Mermaid diagrams:
- **Wrap Labels in Double Quotes**: Always use `nodeId["Display Text"]`.
- **Avoid Raw Generics**: Replace `<T>` with `[T]` or `(T)`.
- **Avoid Unquoted Colons/Hyphens**: E.g., `controller["OrderController: POST /api/orders"]`.
- **Subgraphs**: Use standard alphanumeric identifiers: `subgraph CoreServices ["Core Business Services"]`.

## 2. Architecture Diagram Pattern (graph TD / flowchart TB)
```mermaid
flowchart TB
    subgraph ClientLayer ["Client & Ingress Layer"]
        client["Web / Mobile Clients"]
        gateway["API Gateway / Ingress Controller"]
    end
    subgraph AppLayer ["Application Service Layer"]
        controller["OrderController"]
        authFilter["JwtAuthenticationFilter"]
        service["OrderService"]
    end
    subgraph DataLayer ["Persistence & Messaging"]
        db[("PostgreSQL Database")]
        broker["Apache Kafka / RabbitMQ"]
        cache[("Redis Cache")]
    end
    client --> gateway
    gateway --> authFilter
    authFilter --> controller
    controller --> service
    service --> db
    service --> broker
    service --> cache
```

## 3. Sequence Diagram Pattern (sequenceDiagram)
```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant Controller as OrderController
    participant Service as OrderService
    participant Repo as OrderRepository
    participant DB as PostgreSQL
    participant Kafka as KafkaBroker
    Client->>Controller: POST /api/v1/orders (CreateOrderRequest)
    Controller->>Service: createOrder(dto)
    Service->>Repo: save(entity)
    Repo->>DB: INSERT INTO orders ...
    DB-->>Repo: OrderEntity (id=101)
    Repo-->>Service: OrderEntity
    Service->>Kafka: publish("order-events", OrderCreatedEvent)
    Service-->>Controller: OrderResponse
    Controller-->>Client: 201 Created (OrderResponse)
```

## 4. Entity-Relationship Diagram Pattern (erDiagram)
```mermaid
erDiagram
    USERS ||--o{ ORDERS : "places"
    ORDERS ||--|{ ORDER_ITEMS : "contains"
    PRODUCTS ||--o{ ORDER_ITEMS : "referenced_in"
    USERS {
        uuid id PK
        string email UK
        string password_hash
        string role
        timestamp created_at
    }
    ORDERS {
        uuid id PK
        uuid user_id FK
        string status
        decimal total_amount
        timestamp created_at
    }
    ORDER_ITEMS {
        uuid id PK
        uuid order_id FK
        uuid product_id FK
        int quantity
        decimal unit_price
    }
    PRODUCTS {
        uuid id PK
        string sku UK
        string name
        decimal price
        int stock_count
    }
```
