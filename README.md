# TaskBoard

A collaborative Kanban board. The backend is a Spring Boot REST and WebSocket service
that stores boards and cards as MongoDB documents. The frontend is a React drag-and-drop
board that applies changes locally and broadcasts them to every other connected client
over a WebSocket, so a card move made by one person appears immediately for everyone
viewing the same board.

## Stack

- Java 21, Spring Boot 3 (web, validation, Spring Data MongoDB, WebSocket/STOMP)
- MongoDB 7
- React 18 + TypeScript, Vite, @dnd-kit for drag and drop, STOMP over SockJS
- Docker Compose for local runs, Testcontainers for hermetic integration tests

## Data model

The board layout lives in one MongoDB document. A `Board` embeds an ordered list of
`Column` sub-documents, and each column carries a `cardOrder` array of card ids. That
array is the single source of truth for which cards belong to a column and in what order,
so the whole visual structure of a board can be read with one query. Card content is a
separate `cards` collection where each card is a flexible document: besides title and
description it has an open `fields` map for attributes like labels or estimates that can
be added without a schema change.

Two invariants hold across every operation:

- a card id appears in exactly one column's `cardOrder`
- the card's own `columnId` always matches the column that lists it

`BoardOps` holds these as pure functions over the structure so they can be checked
directly in tests.

## Real-time collaboration

Clients subscribe to `/topic/boards/{id}` over STOMP. The service broadcasts a
`BoardEvent` for board, column, and card changes. Each client applies incoming events to
its local board state, mirroring the same move logic the server uses, which keeps every
viewer consistent without a full reload.

## Running locally

```bash
docker compose up --build
```

- frontend: http://localhost:8081
- backend: http://localhost:8080
- MongoDB: localhost:27017

To run the pieces directly:

```bash
# backend (needs a local MongoDB on 27017)
cd backend && mvn spring-boot:run

# frontend
cd frontend && npm install && npm run dev
```

## Tests

```bash
cd backend && mvn verify          # unit + Testcontainers MongoDB integration + coverage gate
cd frontend && npm test           # board state unit tests
cd e2e && npm test                # Playwright against the compose stack
```

Integration tests use a single shared MongoDB container (started once and reused) rather
than one container per test class, which keeps the suite fast.

## Presence and activity feed

The board header shows who else is viewing the same board. A client counts as a viewer when it
subscribes to the board topic and drops off when its session ends; `PresenceListener` tracks this
from STOMP session events and broadcasts the updated viewer set. Every create, edit, and move is
also written to an `activities` collection as its own document and pushed live, so the side panel
shows a chronological feed of who did what. `ActivityFeedTest` checks that a move lands the right
actor, action, and card in the feed, and `PresenceTest` checks that a subscribe and a disconnect
produce the right join and leave updates.

## Concurrent edits

Two people can grab the same card at the same moment. Each move reads the board, applies the
change in memory through `BoardOps.moveCard`, and saves under the board document's optimistic
`@Version`. For a given version only one save wins; the other gets an optimistic-locking
failure, re-reads the board that now reflects the winner's move, and rebases its own move on
top. The card's monotonic `seq` is the tie-break, so the accepted move with the higher seq
decides the final column. Because every attempt routes through the same move logic, the card is
never duplicated across columns and never lost. `ConcurrentMoveTest` runs two threads moving one
card to different columns and asserts a single final placement with the card's `columnId`
matching the column that lists it, plus a six-thread variant that converges the same way.

## Benchmark

`FanoutBenchmark` measures the broadcast fan-out path: delivering one card-move event to 500
subscriber queues, the work the server repeats every time a client moves a card. On a local
run (Apple M-series, JDK 21) it sustains roughly 80,000 to 90,000 moves per second, which is
about 40 million event deliveries per second across the 500 subscribers. Run it with:

```bash
cd backend && mvn test-compile surefire:test -Pbench -Dtest=FanoutBenchmark
```

CI runs the same benchmark and `bench/check-regression.sh` fails the build if throughput drops
more than 30 percent below the committed baseline floor, so a change that collapses the fan-out
path is caught.

## How this differs from the other repos

TaskBoard is the real-time collaborative Kanban tool in the portfolio and the only one
backed by MongoDB. `learnloop` and `shopflow` are SQL-backed Spring services;
`live-events-spa` has a WebSocket, but it streams events one way rather than letting
multiple users edit shared state. The angle here is the combination of a MongoDB document
model for board structure, drag-and-drop on the client, and WebSocket collaboration where
concurrent edits to the same card are resolved to a single consistent result.
