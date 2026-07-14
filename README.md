# Jackpot Service

A backend service that receives bets, contributes them to jackpot pools, and
evaluates bets for jackpot rewards.

Built with **Java 17 + Spring Boot 3**, an **in-memory H2** database, and
**Spring Kafka**. It runs out of the box with no external dependencies (an
in-memory mock stands in for Kafka), and can optionally run against a real Kafka
broker.

---

## What it does

The service implements the four required use cases:

1. **Publish a bet** to the `jackpot-bets` topic (`POST /api/v1/bets`).
2. **Consume bets** from `jackpot-bets`.
3. **Contribute** each bet to its matching jackpot pool, according to the
   jackpot's contribution configuration.
4. **Evaluate a bet for a reward** (`POST /api/v1/bets/{betId}/reward`).

### Contribution configurations (pluggable)

| Type       | Behaviour                                                                                   |
|------------|---------------------------------------------------------------------------------------------|
| `FIXED`    | Contributes a fixed percentage of the bet amount.                                            |
| `VARIABLE` | Percentage starts high and decreases linearly as the pool grows toward its limit (to a floor). |

### Reward configurations (pluggable)

| Type       | Behaviour                                                                                     |
|------------|-----------------------------------------------------------------------------------------------|
| `FIXED`    | Constant win chance (percentage).                                                              |
| `VARIABLE` | Win chance starts small and grows as the pool grows; reaches **100%** when the pool hits its limit. |

When a jackpot is won, the **whole pool** is awarded and the pool is **reset to
its initial value**.

> **Extensibility:** contribution and reward behaviours are implemented as
> strategies (`ContributionStrategy` / `RewardChanceStrategy`). To add a new
> configuration, add an enum value and a new `@Component` strategy — the factory
> discovers it automatically, no other code changes required.

---

## How to run

### Prerequisites
- JDK 17+ (`java -version` should report 17 or newer).
- No Maven install needed — the Maven wrapper (`./mvnw`) is included.

### Run (default — mock Kafka, no broker required)

```bash
./mvnw spring-boot:run
```

or build a jar and run it:

```bash
./mvnw clean package
java -jar target/jackpot-service-1.0.0.jar
```

The app starts on **http://localhost:8080** and seeds two demo jackpots:

- `JACKPOT_FIXED` — fixed 5% contribution, fixed 10% reward chance.
- `JACKPOT_VARIABLE` — variable contribution (10% → 1%), variable reward chance (1% → 100%).

In this mode a publish logs the payload (`[MOCK KAFKA] Publishing to topic ...`)
and processes the bet in-process, so the whole flow works without Kafka —
exactly as the assignment allows ("If the Kafka setup is too complex, use mocks
for the Kafka producer. Just log the payload.").

### Run against real Kafka (optional)

```bash
docker compose up -d      # single-node Kafka on localhost:9092
./mvnw spring-boot:run -Dspring-boot.run.profiles=kafka
```

With the `kafka` profile, publishing sends to the `jackpot-bets` topic and a
`@KafkaListener` consumes and processes bets.

---

## Using the API

Sample requests are in [`requests.http`](requests.http). Quick examples:

**1. Publish a bet**

```bash
curl -X POST http://localhost:8080/api/v1/bets \
  -H 'Content-Type: application/json' \
  -d '{"betId":"bet-001","userId":"user-42","jackpotId":"JACKPOT_FIXED","betAmount":100.00}'
```

```json
{ "betId": "bet-001", "status": "PUBLISHED" }
```

**2. Evaluate the bet for a reward**

```bash
curl -X POST http://localhost:8080/api/v1/bets/bet-001/reward
```

```json
{ "betId": "bet-001", "jackpotId": "JACKPOT_FIXED", "won": true, "rewardAmount": 1005.00 }
```

(`won: false` with `rewardAmount: null` when the bet does not win.)

**3. Inspect jackpot pool state** (helper endpoint)

```bash
curl http://localhost:8080/api/v1/jackpots
curl http://localhost:8080/api/v1/jackpots/JACKPOT_FIXED
```

### Endpoints

| Method | Path                             | Description                              |
|--------|----------------------------------|------------------------------------------|
| POST   | `/api/v1/bets`                   | Publish a bet to `jackpot-bets`.         |
| POST   | `/api/v1/bets/{betId}/reward`    | Evaluate a contributing bet for a reward.|
| GET    | `/api/v1/jackpots`               | List all jackpots and their pool state.  |
| GET    | `/api/v1/jackpots/{jackpotId}`   | Get a single jackpot.                     |

The H2 console is available at http://localhost:8080/h2-console
(JDBC URL `jdbc:h2:mem:jackpot`, user `sa`, empty password).

---

## Data model

- **Jackpot** — config + live pool state (`initialPoolValue`, `currentPoolValue`,
  `poolLimit`, contribution/reward configuration).
- **JackpotContribution** — `betId`, `userId`, `jackpotId`, `stakeAmount`,
  `contributionAmount`, `currentJackpotAmount`, `createdAt`.
- **JackpotReward** — `betId`, `userId`, `jackpotId`, `jackpotRewardAmount`,
  `createdAt`.

---

## Tests

```bash
./mvnw test
```

Covers the contribution/reward strategies (including the "100% at pool limit"
rule) and the `JackpotService` flow (contribution, win → pool reset, loss,
unknown bet), plus a Spring context load test.

---

## Design notes

- **Money** is handled with `BigDecimal` (amounts rounded to 2 decimals).
- **Transactional** contribution and reward operations keep pool updates and
  record persistence consistent; the `Jackpot` uses optimistic locking
  (`@Version`).
- **Random** reward rolls go through a `RandomProvider` seam so reward
  evaluation is deterministically testable.
- The Kafka transport is abstracted behind `BetEventPublisher`; both the mock
  and the real Kafka consumer funnel bets through the same `BetEventProcessor`,
  so contribution logic is identical regardless of transport.

## Project layout

```
src/main/java/com/sportygroup/jackpot
├── controller   # REST endpoints + error handling
├── messaging    # Kafka producer/consumer + in-memory mock
├── service      # JackpotService (contribution & reward logic)
├── strategy     # contribution & reward strategies (+ factories)
├── domain       # JPA entities and enums
├── dto          # request/response/message records
├── repository   # Spring Data JPA repositories
└── config       # data seeding, Kafka topic
```
