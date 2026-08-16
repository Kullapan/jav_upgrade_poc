# API & Async Event Catalog Template

| Route / Topic | Verb / Type | Security Scope | Input DTO / Event Payload | Output DTO / Expected Action |
| --- | --- | --- | --- | --- |
| `/api/v1/<resource>` | POST | Bearer JWT (Scope: write) | `<CreateDto>` | `<ResponseDto (201 Created)>` |
| `/api/v1/<resource>/{id}` | GET | Bearer JWT (Scope: read) | Path: id | `<DetailDto (200 OK)>` |
| `<event-topic-name>` | Kafka / PubSub | Internal System | `<DomainEventPayload>` | Consumer updates read model |
