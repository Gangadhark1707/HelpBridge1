package com.example.data.deliverables

object DeliverablesRepository {

    val completeSqlScript: String = """
-- ============================================================================
-- HELPBRIDGE RELIEF DISASTER MANAGEMENT PLATFORM
-- PRODUCTION DDL SCHEMA GENERATION (PostgreSQL / CockroachDB compatible)
-- PHASE 1: CORE RELATIONAL ENTITIES & RELATIONS
-- ============================================================================

-- 1. Create Enums
CREATE TYPE user_role AS ENUM ('user', 'volunteer', 'ngo', 'admin');
CREATE TYPE request_category AS ENUM ('Food', 'Transportation', 'Shelter', 'Elderly Care', 'Disability Support', 'Emergency', 'Other');
CREATE TYPE urgency_level AS ENUM ('Low', 'Medium', 'High', 'Critical');
CREATE TYPE request_status AS ENUM ('Pending', 'Accepted', 'Dispatched', 'In Progress', 'Resolved');

-- 2. Users Table
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(150) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(20) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role user_role DEFAULT 'user',
    location VARCHAR(255) DEFAULT 'Bengaluru Urban',
    latitude NUMERIC(10, 6) DEFAULT 12.9716,
    longitude NUMERIC(10, 6) DEFAULT 77.5946,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_email ON users(email);

-- 3. HelpRequests Table
CREATE TABLE help_requests (
    id VARCHAR(50) PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    category request_category NOT NULL,
    description TEXT NOT NULL,
    urgency urgency_level DEFAULT 'High',
    latitude NUMERIC(10, 6) NOT NULL,
    longitude NUMERIC(10, 6) NOT NULL,
    address TEXT NOT NULL,
    status request_status DEFAULT 'Pending',
    assigned_volunteer_id UUID REFERENCES users(id) ON DELETE SET NULL,
    assigned_ngo_id VARCHAR(50),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_help_requests_urgency ON help_requests(urgency);
CREATE INDEX idx_help_requests_status ON help_requests(status);
CREATE INDEX idx_help_requests_category ON help_requests(category);
CREATE INDEX idx_help_requests_geo ON help_requests(latitude, longitude);

-- 4. Volunteers Table
CREATE TABLE volunteers (
    id VARCHAR(50) PRIMARY KEY,
    user_id UUID UNIQUE NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    skills TEXT[] DEFAULT ARRAY['First Aid', 'Distribution']::TEXT[],
    availability VARCHAR(50) DEFAULT 'Available',
    location VARCHAR(255) NOT NULL,
    latitude NUMERIC(10, 6) DEFAULT 12.9784,
    longitude NUMERIC(10, 6) DEFAULT 77.6408,
    rating NUMERIC(3, 2) DEFAULT 5.0 CHECK (rating >= 1.0 AND rating <= 5.0),
    active_tasks INT DEFAULT 0
);

CREATE INDEX idx_volunteers_availability ON volunteers(availability);

-- 5. NGOs Table
CREATE TABLE ngos (
    id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    services TEXT[] DEFAULT ARRAY['Food Relief', 'Medical Aid']::TEXT[],
    location VARCHAR(255) NOT NULL,
    latitude NUMERIC(10, 6) DEFAULT 12.9982,
    longitude NUMERIC(10, 6) DEFAULT 77.5530,
    phone VARCHAR(25) NOT NULL,
    email VARCHAR(255) NOT NULL,
    verified BOOLEAN DEFAULT TRUE,
    capacity INT DEFAULT 1000
);

-- 6. Resources Table
CREATE TABLE resources (
    id VARCHAR(50) PRIMARY KEY,
    resource_type VARCHAR(100) NOT NULL,
    category request_category DEFAULT 'Food',
    organization VARCHAR(200) NOT NULL,
    location VARCHAR(255) NOT NULL,
    latitude NUMERIC(10, 6) DEFAULT 12.9716,
    longitude NUMERIC(10, 6) DEFAULT 77.5946,
    quantity INT DEFAULT 0 CHECK (quantity >= 0),
    unit VARCHAR(30) DEFAULT 'units',
    availability BOOLEAN DEFAULT TRUE
);

CREATE INDEX idx_resources_category ON resources(category);
CREATE INDEX idx_resources_availability ON resources(availability);

-- 7. Audit & Fraud Telemetry Log
CREATE TABLE fraud_audit_logs (
    id VARCHAR(50) PRIMARY KEY,
    suspect_entity VARCHAR(200) NOT NULL,
    anomaly_type VARCHAR(100) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    detection_engine VARCHAR(100) NOT NULL,
    action_taken VARCHAR(50) DEFAULT 'FLAGGED',
    timestamp TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);
    """.trimIndent()

    val deploymentDocumentation: String = """
# PHASE 18: DEPLOYMENT ARCHITECTURE

## 1. Render Deployment
- Create Docker Web Service pointing to repository root.
- Set ENV: DATABASE_URL, JWT_SECRET, GEMINI_API_KEY.
- Build Command: `docker build -t helpbridge .`
- Start Command: `docker run -p 8080:8080 helpbridge`

## 2. Railway Deployment
- Deploy via Railway CLI: `railway up`
- Provision Managed Postgres plugin; connect `DATABASE_URL`.
- Automatic SSL termination and health-check probe on `/healthz`.

## 3. AWS ECS / Fargate Deployment
- ECR repository: `aws ecr create-repository --repository-name helpbridge`
- Push image: `docker push <account-id>.dkr.ecr.<region>.amazonaws.com/helpbridge:latest`
- Create ECS Task Definition with 1 vCPU, 2GB RAM.
- Provision Application Load Balancer with target group routing to port 8080.

## 4. Bare Metal / VPS (Ubuntu Docker-Compose)
```yaml
version: '3.8'
services:
  db:
    image: postgres:15-alpine
    environment:
      POSTGRES_DB: helpbridge
      POSTGRES_USER: helpbridge_admin
      POSTGRES_PASSWORD: ${'$'}{DB_PASSWORD}
    volumes:
      - pgdata:/var/lib/postgresql/data
  app:
    build: .
    ports:
      - "80:8080"
    environment:
      DATABASE_URL: postgres://helpbridge_admin:${'$'}{DB_PASSWORD}@db:5432/helpbridge
      JWT_SECRET: ${'$'}{JWT_SECRET}
volumes:
  pgdata:
```
    """.trimIndent()

    val apiDocumentation: String = """
# PHASE 19: API DOCUMENTATION & CONTRACTS

### 1. Authentication Endpoints
- `POST /api/v1/auth/register`
  Body: `{ name, email, phone, password, role, location }`
  Response: `{ token, user: { id, name, email, role } }`

- `POST /api/v1/auth/login`
  Body: `{ email, password }`
  Response: `{ token, user: { id, name, email, role } }`

### 2. Help Requests & Triage
- `POST /api/v1/requests`
  Body: `{ description, address, latitude, longitude }`
  NLP Action: Classifies category & urgency automatically.
  Response: `{ id, category, urgency, status, matchedCandidates: [...] }`

- `GET /api/v1/requests/nearby?lat=12.97&lng=77.59&radius=15`
  Response: `[ { id, category, description, urgency, distanceKm, status } ]`

### 3. Matching & Telemetry
- `POST /api/v1/matching/evaluate`
  Body: `{ requestId }`
  Response: `{ topVolunteers: [...], topNgos: [...], topResources: [...] }`
    """.trimIndent()
}
