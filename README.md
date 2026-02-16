# API Management Platform

A modern, scalable API Management solution featuring a centralized Control Plane, high-performance Data Plane (Gateway), and a user-friendly Developer Portal.

## 🚀 Overview

This platform provides a complete lifecycle management solution for APIs:
- **Control Plane**: Centralized management for API definitions, client registration, and subscriptions.
- **Data Plane**: High-performance API Gateway handling traffic, enforcing rate limits, and securing endpoints.
- **Developer Portal**: A React-based frontend for both API Providers (Admin) and Consumers (Client).

## 🏗️ Architecture

The system follows a classic **Control Plane / Data Plane separation** pattern:

[View Architecture Diagram](architecture.mermaid)

### Key Modules
1.  **Control Plane (`/control-plane`)**:
    -   REST API for managing the Marketplace.
    -   Handles API publishing, Client Application registration, and Subscription management.
    -   Stores state in an H2 database.
2.  **Data Plane (`/data-plane`)**:
    -   Spring Cloud Gateway based proxy.
    -   Enforces policies (Rate Limiting via Redis, Authentication).
    -   Dynamically routes traffic based on subscriptions.
3.  **Frontend (`/frontend`)**:
    -   React 19 + Vite application.
    -   Provides an Admin Dashboard and a Client Marketplace.
4.  **Shared (`/shared`)**:
    -   Common data models and utilities (DTOs, Events).

## 🛠️ Prerequisites

Ensure you have the following installed:
-   **Java 17+** (Required for Backend)
-   **Maven 3.8+** (Required for Backend build)
-   **Node.js 16+** (Required for Frontend)
-   **Docker & Docker Compose** (Required for orchestration)

## 🏁 Getting Started

### Quick Start (Full Stack)

Use the provided `demo.sh` script to build and launch the entire backend stack in Docker, and run automated verification tests.

```bash
chmod +x demo.sh
./demo.sh
```

This script will:
1.  Build the Java projects (skipping tests).
2.  Start `control-plane` (port 9081), `data-plane` (port 9080), and `redis` via Docker Compose.
3.  Wait for services to be healthy.
4.  **Run a live demo scenario**:
    -   Publish an API (`httpbin`).
    -   Register a Client.
    -   Subscribe the Client to the API.
    -   Test the Gateway with valid/invalid credentials and rate limiting.

### Manual Setup (Local Development)

#### 1. Backend Services
You can run the backend services individually or via Docker.

**Using Docker:**
```bash
docker-compose up -d --build
```

**Running Locally (Maven):**
*Start Control Plane:*
```bash
cd control-plane
mvn spring-boot:run
```
*Start Data Plane:*
```bash
cd data-plane
mvn spring-boot:run
```

#### 2. Frontend Application
To launch the User Interface:

```bash
cd frontend
npm install
npm run dev
```
Access the portal at `http://localhost:5173`.

## 🧪 Testing

### Automated E2E Test
The `demo.sh` script enables a full end-to-end verification. It creates real resources and curls the gateway to verify traffic flow.

### Manual Verification
1.  **Access the Portal**: Open `http://localhost:5173`.
    -   Go to **Admin Portal** to view or create APIs.
    -   Go to **Client Portal** to register apps and subscribe.
2.  **Call the Gateway**:
    Once you have a `Client-Id` and `Client-Secret` from the portal or `demo.sh` output:
    ```bash
    curl -H "X-Client-Id: <YOUR_ID>" \
         -H "X-Client-Secret: <YOUR_SECRET>" \
         http://localhost:9080/<api-context>/<path>
    ```

## 💡 Inspirations

This project draws architectural inspiration from industry-standard API Gateways and Service Meshes:

-   **Kong Gateway**: Separation of configuration (Control Plane) from traffic handling (Data Plane) allows for scaling the gateway independently of management logic.
-   **Apigee**: The concept of "API Products" and "Developer Portals" guides the Marketplace design, treating APIs as products to be consumed.
-   **Envoy Proxy (xDS)**: The dynamic configuration application (Control Plane pushing/syncing to Data Plane) is a simplified version of the xDS protocol used in Envoy and Istio.
