# Notification Module

The **Notification Module** (`com.sashia.ecommerce.notification`) manages outbound communications across the e-commerce
modular monolith. It provides a pluggable, event-driven SMS subsystem supporting asynchronous dispatch via Spring
Modulith transactional events, runtime provider switching (MeliPayamak, Mock), database-backed message templates, and
administrative auditing.

---

## Architecture Overview

```
com.sashia.ecommerce.notification/
├── package-info.java                          # @NamedInterface("notification")
├── README.md                                  # Module documentation
└── sms/
    ├── package-info.java                      # @NamedInterface("sms")
    ├── Sms.java                               # JPA Entity (notification.sms table)
    ├── SmsService.java                        # Public SMS API interface
    ├── SmsProperties.java                     # Configuration properties (sashia.notification.sms.*)
    ├── dto/
    │   ├── package-info.java                  # @NamedInterface("dto")
    │   ├── SendSmsEvent.java                  # Cross-module Spring Modulith event record
    │   ├── SmsDirectRequest.java              # Direct REST API send payload
    │   ├── SmsResponse.java                   # Read model response record
    │   └── SmsSearchRequest.java              # Filter & search criteria record
    ├── gateway/
    │   ├── package-info.java                  # @NamedInterface("gateway")
    │   ├── SmsGateway.java                    # Provider SPI interface
    │   ├── AbstractSmsGateway.java            # Template Method base class (logging, metrics, phone masking)
    │   ├── SmsGatewayRegistry.java            # Provider registry indexed by SmsGatewayType
    │   ├── SmsGatewayType.java                # Supported providers enum (MELIPAYAMAK, MOCK)
    │   ├── dto/
    │   │   ├── package-info.java              # @NamedInterface("dto")
    │   │   ├── SmsSendRequest.java            # Provider request DTO
    │   │   └── SmsSendResult.java             # Normalized provider result DTO
    │   ├── melipayamak/
    │   │   ├── MelipayamakGateway.java        # Melipayamak REST integration
    │   │   └── MelipayamakProperties.java     # melipayamak.* configuration properties
    │   └── mock/
    │       └── MockSmsGateway.java            # In-memory mock provider for testing and dev
    ├── status/
    │   ├── package-info.java                  # @NamedInterface("status")
    │   ├── SmsStatus.java                     # Reference entity (notification.sms_statuses)
    │   └── SmsStatusCode.java                 # Status enum (PENDING, SENT, FAILED)
    ├── template/
    │   ├── package-info.java                  # @NamedInterface("template")
    │   └── SmsTemplate.java                   # Dynamic SMS template entity (notification.sms_templates)
    └── internal/                              # Module private implementation
        ├── SmsController.java                 # Package-private REST endpoints (/sms/**)
        ├── SmsEventListener.java              # @ApplicationModuleListener for SendSmsEvent
        ├── SmsServiceImpl.java                # Business logic, orchestration, and template formatting
        ├── SmsRepository.java                 # Spring Data JPA repository with fetch queries
        ├── SmsSpecification.java              # Spring Data JPA Specification predicates
        ├── SmsMapper.java                     # Entity-to-DTO mapper
        ├── SmsStatusRepository.java           # Internal status lookup repository
        └── SmsTemplateRepository.java         # Internal template lookup repository
```

---

## Core Architectural Patterns

### 1. Pluggable Provider Architecture (Template Method + Registry)

Following the pattern established in the payment gateway (`billing/payment/opg`):

- **`SmsGateway`**: Public SPI declaring `SmsGatewayType type()` and `SmsSendResult send(SmsSendRequest request)`.
- **`AbstractSmsGateway`**: Abstract base implementing the `send` template method:
    - Phone number masking in logs (`0912****111`).
    - Request timing (`durationMs`) and structured SLF4J logging (`[{}] sms send start / success / failure`).
    - Delegates provider-specific HTTP calls to `protected abstract SmsSendResult doSend(SmsSendRequest request)`.
- **`SmsGatewayRegistry`**: Spring component indexing all `List<SmsGateway>` beans into an
  `EnumMap<SmsGatewayType, SmsGateway>`. Validates for duplicate gateway registrations on startup and throws
  `ResourceNotFoundException("sms.gateway.not.found")` on missing providers.
- **Provider Switching**: Easily configure default provider via `sashia.notification.sms.default-provider=MOCK` (or
  `MELIPAYAMAK`), or override per-request / per-event.

### 2. Event-Driven Cross-Module Dispatch (`SendSmsEvent`)

Decoupled communication across business modules using **Spring Modulith** transactional event publication:

- Other modules (`identity`, `ordering`, `billing`) do **not** call `SmsService` directly and have zero dependency on
  SMS gateway implementations.
- Instead, modules inject `ApplicationEventPublisher` and emit `SendSmsEvent`:
  ```java
  eventPublisher.publishEvent(new SendSmsEvent("09123456789", "OTP", "123456"));
  ```
- `SmsEventListener` catches the event with `@ApplicationModuleListener` within the transaction lifecycle and invokes
  `smsService.send(event)`.
- Provider failures do not fail the caller's database transaction; the delivery failure is captured and recorded with
  `SmsStatusCode.FAILED` and failure descriptions.

```mermaid
sequenceDiagram
    autonumber
    participant Caller as Calling Module (e.g. Identity/Order)
    participant Publisher as ApplicationEventPublisher
    participant Outbox as platform.event_publication
    participant Listener as SmsEventListener (@ApplicationModuleListener)
    participant Service as SmsServiceImpl
    participant Reg as SmsGatewayRegistry
    participant Gateway as SmsGateway (Melipayamak/Mock)
    participant DB as notification.sms

    Caller->>Publisher: publishEvent(SendSmsEvent)
    Publisher->>Outbox: Record published event
    Note over Caller,Outbox: Caller Transaction Commits
    Outbox->>Listener: Trigger event listener
    Listener->>Service: send(SendSmsEvent)
    Service->>Service: Resolve template & format placeholders ({0}, {1})
    Service->>Reg: get(provider)
    Reg-->>Service: Return SmsGateway instance
    Service->>Gateway: send(SmsSendRequest)
    Gateway-->>Service: SmsSendResult(success, messageId, rawResponse)
    Service->>DB: Save Sms entity (SENT/FAILED status, raw response)
```

### 3. Dynamic Message Templating

- SMS messages can be driven by database templates stored in `notification.sms_templates`.
- Templates define positional tokens like `{0}`, `{1}`, `{2}` (e.g. `'کد ورود شما: {0}\n\nدستسازه‌های سنگی آترا'`).
- Parameter substitution is applied dynamically in `SmsServiceImpl.formatMessage(...)`.
- Direct sends (`SmsDirectRequest`) can specify either `templateName` + `params` or provide raw `text` directly.

---

## Public API & DTOs

### Event & Requests

- **`SendSmsEvent`**:
  ```java
  public record SendSmsEvent(
          @NonNull String phone,
          @NonNull String templateName,
          @Nullable List<String> params,
          @Nullable SmsGatewayType provider
  )
  ```
  Provides convenience constructors:
    - `new SendSmsEvent(phone, templateName, paramsList)`
    - `new SendSmsEvent(phone, templateName, "arg1", "arg2")`

- **`SmsDirectRequest`**:
  Direct payload for administrator testing or management console:
    - `phone` (`@NotBlank(message = "sms.phone.not.blank")`)
    - `templateName` (optional)
    - `params` (optional list of placeholder values)
    - `text` (optional raw message string)
    - `provider` (optional `SmsGatewayType` override)

### Responses

- **`SmsResponse`**:
  Detailed audit record containing `id`, `phone`, `provider`, `text`, `status`, `statusDescription`, `templateName`,
  `response` (gateway reference/ID), `description` (error reason if failed), `createdAt`, and `updatedAt`.

---

## REST Endpoints (`/sms`)

All endpoints are package-private within `internal.SmsController` and secured using Spring Security authorities.

| Method | Path        | Required Authority                      | Description                                                                                 |
|--------|-------------|-----------------------------------------|---------------------------------------------------------------------------------------------|
| `POST` | `/sms/send` | `hasAuthority('SEND_SMS')`              | Synchronously sends an SMS via template or custom text and returns `SmsResponse`.           |
| `GET`  | `/sms/{id}` | `hasAuthority('READ_ALL_NOTIFICATION')` | Retrieves full details of a specific SMS log.                                               |
| `GET`  | `/sms`      | `hasAuthority('READ_ALL_NOTIFICATION')` | Paginated search of SMS logs filtered by `phone`, `status`, `provider`, and `templateName`. |

### Search Parameters

`GET /sms` supports Spring Data pagination (`page`, `size`, `sort`) and the following optional query parameters:

- `phone`: Exact match on recipient phone number.
- `status`: Filter by `SmsStatusCode` (`PENDING`, `SENT`, `FAILED`).
- `provider`: Filter by `SmsGatewayType` (`MELIPAYAMAK`, `MOCK`).
- `templateName`: Filter by template name (e.g. `OTP`).

---

## Database Schema & Migrations

The notification module owns the **`notification`** schema in PostgreSQL. Migrations are executed via Liquibase and
managed under `db/changelog/changes/notification/sms/`.

### Tables

1. **`notification.sms`**:
    - `id`: BIGSERIAL (Primary Key)
    - `phone`: VARCHAR (20) (Recipient phone)
    - `provider`: VARCHAR (50) (Gateway provider name)
    - `text`: TEXT (Rendered SMS content)
    - `status_id`: INTEGER (FK to `sms_statuses.id`)
    - `template_id`: INTEGER (Nullable FK to `sms_templates.id`)
    - `response`: VARCHAR (255) (Provider message ID or status summary)
    - `description`: VARCHAR (500) (Error message or details)
    - `created_at`, `updated_at`: TIMESTAMPTZ
2. **`notification.sms_statuses`**:
    - Seeded with `PENDING` ("در صف ارسال"), `SENT` ("ارسال شده"), and `FAILED` ("ارسال ناموفق").
3. **`notification.sms_templates`**:
    - Seeded with default templates such as `OTP` (`کد ورود شما: {0}\n\n دستسازه‌های سنگی آترا`).

---

## Configuration & Credentials

### Application Properties

```yaml
sashia:
  notification:
    sms:
      default-provider: MELIPAYAMAK # or MOCK
```

### Melipayamak Gateway Credentials

Configured in `src/main/resources/sms/melipayamak.yml` (gitignored in production):

```yaml
MELIPAYAMAK:
  USERNAME: ${MELIPAYAMAK_USERNAME:test}
  PASSWORD: ${MELIPAYAMAK_PASSWORD:password}
  FROM: ${MELIPAYAMAK_FROM:5000...}
  URL: https://rest.payamak-panel.com/api/SendSMS/SendSMS
```

---

## Usage Example in Consuming Modules

### Publishing an OTP or Alert from Another Module

```java
@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public void sendVerificationCode(String phone, String code) {
        // Domain verification logic...
        
        // Dispatch SMS asynchronously via Spring Modulith event:
        eventPublisher.publishEvent(new SendSmsEvent(phone, "OTP", code));
    }
}
```

---

## Security Authorities

| Authority               | Usage                                                              |
|-------------------------|--------------------------------------------------------------------|
| `SEND_SMS`              | Direct triggering of outbound SMS via REST API (`POST /sms/send`)  |
| `READ_ALL_NOTIFICATION` | Administrative inspection and auditing of SMS logs (`GET /sms/**`) |
