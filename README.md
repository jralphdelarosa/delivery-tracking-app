# Delivery Tracking System (Android)

## Overview

This project is an Android take-home assessment implementing a **Delivery Tracking System** from a customer's point of view.

**Customers can:**
- View a list of their orders
- Filter orders by delivery status
- View order details and see status updates

Order status updates are assumed to be performed by drivers or backend systems, which is intentionally kept out of scope for this client app.

The goal of this project is to demonstrate architecture decisions, clean code, testability, and communication, rather than production-level completeness.

---

## Scenario Alignment

From the assessment brief:
- Customers place orders
- Drivers update order status
- Customers can view their orders and see updates in near real-time

### Interpretation & Scope Decision

- **This app represents the Customer POV**
- Order creation and status updates are treated as external backend actions
- The app focuses on:
  - Listing customer orders
  - Displaying order details
  - Reflecting status changes returned by the API

This scoping choice was made to keep responsibilities clear and aligned with real-world role separation.

---

## Tech Stack

- **Kotlin**
- **Jetpack Compose** – UI
- **Compose Navigation** – screen navigation
- **MVVM + Use Cases** – presentation & domain separation
- **Ktor Client** – networking
- **Koin** – dependency injection
- **Kotlin Coroutines & Flow**
- **MockK / Truth / Turbine** – unit testing

---

## Architecture

The app follows a clean, layered architecture:

```
UI (Compose Screens)
   ↓
ViewModel
   ↓
Use Case
   ↓
Repository
   ↓
API (Ktor Client)
```

### Why this architecture?

- **Separation of concerns** → easier to reason about and test
- **Testability** → repositories and use cases are pure Kotlin
- **Scalability** → features can grow without tightly coupling layers
- **Interview clarity** → intent and flow are explicit

---

## Navigation

Implemented using **Jetpack Compose Navigation**:
- Centralized in a `DeliveryNavGraph`
- Routes are represented using a sealed `Screen` class
- `orderId` is passed as a navigation argument
- `Scaffold` hosts the NavGraph in `MainActivity`

This keeps navigation predictable and type-safe.

---

## Networking

**Ktor HttpClient** with:
- Content negotiation (JSON)
- Logging
- Timeouts

API is backed by a mock REST service (mockapi.io).

---

## Configuration Management

The project uses the `com.github.gmazzo.buildconfig` Gradle plugin to manage build-time configuration such as the API base URL.

This approach was chosen instead of Android's default BuildConfig to:
- Avoid Android framework coupling in data/domain layers
- Keep configuration accessible in JVM unit tests
- Support clean architecture and future modularization

The base URL is injected via DI rather than hardcoded.

---

## Dependency Injection

**Koin** is used for DI.

Modules include:
- Network (HttpClient)
- API
- Repository
- Use Cases
- ViewModels

Dependencies flow downward only, preventing circular references and making components easy to test.

---

## Testing Strategy

Given the limited timebox, testing focuses on high-value areas.

### What is tested

- Repository behavior
- Filtering orders by status
- Sorting by `updatedAt` (descending)
- Flow emissions using `kotlinx.coroutines.test`

### What is intentionally not included

- UI tests
- End-to-end tests
- Robolectric-based tests

### Rationale

- Repository logic contains the most business-critical behavior
- Tests run as pure JVM unit tests
- Android framework dependencies (e.g., `android.util.Log`) are avoided to keep tests fast and reliable

This reflects a pragmatic approach commonly taken in real-world teams.

---

## How to Run

### Requirements

- Android Studio (latest stable)
- JDK 17+

### Steps

1. Clone the repository
2. Open in Android Studio
3. Sync Gradle
4. Run the app on an emulator or device

### Run Tests

```bash
./gradlew test
```

---

## Trade-offs & Decisions

### Optimized For

- Clean architecture
- Readability
- Testability
- Clear separation of responsibilities

### Left Out (Due to Time Constraints)

- Real-time updates (WebSockets / SSE)
- Local caching (Room / DataStore)
- UI polish and animations
- CI/CD configuration
- Authentication & authorization

These were consciously excluded to stay within the 3–4 hour timebox.

---

## Future Improvements

If more time were available, the following would be added:

### Real-time updates
WebSockets or Server-Sent Events

### Offline support
Local caching with Room

### Pagination & search

### CI/CD
GitHub Actions for linting & tests

### Observability
Structured logging and crash reporting

### Security
Auth tokens, secure storage, API hardening

---

## Extension: Real-Time Driver Tracking

To support real-time driver tracking on a map:

1. Backend provides live driver coordinates via WebSockets
2. Android client subscribes to location updates
3. Google Maps Compose displays:
   - Driver location
   - Route to destination
4. UI updates reactively as new coordinates arrive

This feature was not implemented but the current architecture supports it cleanly.

---

## Final Notes

This project is **intentionally not production-complete**.

It is designed to demonstrate:
- How I structure Android apps
- How I reason about scope and trade-offs
- How I balance quality with constraints
- How I communicate decisions clearly

**Thank you for reviewing.**