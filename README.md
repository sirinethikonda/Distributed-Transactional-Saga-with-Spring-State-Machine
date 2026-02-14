# Fault Tolerant OMS (Order Management System)

A robust, fault-tolerant Order Management System built with Spring Boot, implementing the **Saga Orchestration Pattern** for distributed transactions. It ensures data consistency across microservices (Order, Payment, Inventory) even in the event of failures.

---

## 🏗️ Architecture

The system uses a **Saga Orchestrator** (within the Order Service) to manage the lifecycle of an order. It coordinates with the Payment and Inventory services to ensure that either all operations succeed, or compensating transactions are executed to roll back changes.

```mermaid
sequenceDiagram
    participant C as Client
    participant O as Order Service (Saga)
    participant P as Payment Service
    participant I as Inventory Service
    participant DB as Database

    Note over O: Order Created (PENDING)
    C->>O: POST /orders
    O->>DB: Save Order (CREATED)
    O-->>C: 202 Accepted

    rect or #eef
    Note over O: Saga Start
    O->>O: State: PAYMENT_PENDING
    O->>P: Process Payment
    alt Payment Success
        P-->>O: Success
        O->>O: State: PAYMENT_COMPLETED
        
        O->>I: Reserve Inventory
        alt Inventory Success
            I-->>O: Success
            O->>O: State: INVENTORY_RESERVED
            O->>DB: Update Status: ORDER_COMPLETED
            Note over O: Saga Complete
        else Inventory Failed
            I-->>O: Failed
            O->>P: Compensate Payment (Refund)
            P-->>O: Refunded
            O->>O: State: ORDER_FAILED
            O->>DB: Update Status: ORDER_FAILED
        end
    else Payment Failed
        P-->>O: Failed
        O->>O: State: ORDER_FAILED
        O->>DB: Update Status: ORDER_FAILED
    end
    end
```

---

## 🚀 Getting Started

### Prerequisites
- **Java 21**
- **Docker & Docker Compose**
- **Maven**

### Setup & Run
1.  **Clone the repository:**
    ```bash
    git clone <repository-url>
    cd fault-tolerant-oms
    ```

2.  **Build and Run with Docker Compose:**
    ```bash
    docker-compose up --build -d
    ```

3.  **Verify Services:**
    *   **Order Service:** `http://localhost:8080`
    *   **Payment Service:** `http://localhost:8081`
    *   **Inventory Service:** `http://localhost:8082`

---

## 🧪 Testing Guide

We have pre-configured scenarios to test the Saga flow.

| Scenario | Trigger | Expected Outcome |
| :--- | :--- | :--- |
| **Success** | Standard IDs | `ORDER_COMPLETED` |
| **Payment Failure** | Customer ID `201` | `ORDER_FAILED` (Payment Rejected) |
| **Inventory Failure** | Product ID `302` | `ORDER_FAILED` (Compensating Transaction) |

### 1. Create a Successful Order
**POST** `http://localhost:8080/api/orders`
```json
{
  "customerId": 101,
  "productId": 202,
  "quantity": 1,
  "unitPrice": 50.00
}
```

```

---

## 🩺 Health Checks

You can verify the health of each service using the following endpoints (e.g., in Postman):

| Service | Check Type | URL | Method |
| :--- | :--- | :--- | :--- |
| **Order Service** | Actuator Health | `http://localhost:8080/actuator/health` | GET |
| **Payment Service** | Actuator Health | `http://localhost:8081/actuator/health` | GET |
| **Inventory Service** | Actuator Health | `http://localhost:8082/actuator/health` | GET |

**Note:** If you recently added Actuator, ensure you rebuild the services:
```bash
docker-compose up --build -d
```

---

## 📸 Screenshots Gallery

### Success Scenario
The happy path where the order is created, payment is processed, inventory is reserved, and the order completes successfully.

| Request (Postman) | Response | Logs |
| :---: | :---: | :---: |
| ![Success Request](docs/screenshots/media__1771048887510.png) | ![Success Response](docs/screenshots/media__1771051052495.png) | ![Success Logs](docs/screenshots/media__1771051059480.png) |

---

### Payment Failure Scenario
Simulating a failure at the payment step. The Saga detects the failure and marks the order as `ORDER_FAILED`.

| Request (Customer ID 201) | Response | Database/Logs Verification |
| :---: | :---: | :---: |
| ![Payment Fail Request](docs/screenshots/media__1771051066124.png) | ![Payment Fail Response](docs/screenshots/media__1771051072720.png) | ![Status FAILED](docs/screenshots/media__1771051077741.png) |

---

### Inventory Failure Scenario (Compensating Transaction)
Simulating a failure at the inventory step *after* payment succeeds. The Saga executes a **Compensating Transaction** to refund the payment and fail the order.

| Request (Product ID 302) | Logs (Compensation) | Final Status |
| :---: | :---: | :---: |
| ![Inventory Fail Request](docs/screenshots/media__1771051249112.png) | ![Inventory Logs](docs/screenshots/media__1771051249114.png) | ![Order Failed](docs/screenshots/media__1771051249116.png) |
