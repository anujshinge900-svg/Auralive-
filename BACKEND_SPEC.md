# AuraLive — Backend Architecture & API Specification

This document details the backend server architecture, database schemas, authentication flow, and payment verification mechanisms designed for AuraLive.

---

## 1. Architecture Overview

```
[ Android Client ] 
       │
       ▼ (HTTPS / TLS 1.3)
[ Cloud API Gateway / Reverse Proxy ]
       │
       ├── Rate Limiting & WAF (Cloud Armor)
       ├── JWT / OAuth2 Bearer Authentication
       │
[ Microservices Layer ]
       ├── Auth Service (User registration, session tokens)
       ├── Simulation Engine (Contextual chat, Gemini AI integration)
       ├── Entitlement Service (Subscription status, lifetime licenses)
       ├── Payment Verification Service (UPI settlement webhooks, NPCI reconciliation)
       └── Storage Service (Session metadata, custom comment sync)
       │
[ Database Tier ]
       ├── PostgreSQL (User profiles, transactions, entitlements)
       └── Redis (Session states, rate limits, live viewer counters)
```

---

## 2. Database Models (Relational Schemas)

### `users`
- `id`: UUID (Primary Key)
- `email`: VARCHAR(255) UNIQUE
- `display_name`: VARCHAR(100)
- `username`: VARCHAR(50) UNIQUE
- `avatar_id`: INT
- `is_verified`: BOOLEAN DEFAULT FALSE
- `created_at`: TIMESTAMP WITH TIME ZONE
- `updated_at`: TIMESTAMP WITH TIME ZONE

### `entitlements`
- `id`: UUID (Primary Key)
- `user_id`: UUID (Foreign Key -> users.id)
- `tier`: VARCHAR(20) -- "NONE", "MONTHLY", "LIFETIME"
- `status`: VARCHAR(20) -- "ACTIVE", "EXPIRED", "REVOKED"
- `valid_from`: TIMESTAMP WITH TIME ZONE
- `valid_until`: TIMESTAMP WITH TIME ZONE (NULL for Lifetime)
- `created_at`: TIMESTAMP WITH TIME ZONE

### `payments`
- `id`: UUID (Primary Key)
- `user_id`: UUID (Foreign Key -> users.id)
- `transaction_reference`: VARCHAR(100) UNIQUE (UPI UTR / Bank Reference)
- `amount_inr`: NUMERIC(10, 2)
- `plan_type`: VARCHAR(20) -- "MONTHLY", "LIFETIME"
- `payment_method`: VARCHAR(50) -- "UPI", "GOOGLE_PLAY"
- `status`: VARCHAR(20) -- "PENDING", "VERIFIED", "REJECTED"
- `verified_at`: TIMESTAMP WITH TIME ZONE
- `raw_gateway_response`: JSONB

### `simulation_sessions`
- `id`: UUID (Primary Key)
- `user_id`: UUID (Foreign Key -> users.id)
- `title`: VARCHAR(255)
- `duration_seconds`: INT
- `peak_viewers`: INT
- `total_likes`: INT
- `total_gifts`: INT
- `coins_earned`: INT
- `audience_tone`: VARCHAR(50)
- `created_at`: TIMESTAMP WITH TIME ZONE

---

## 3. REST API Specification

### Authentication & User
- `POST /api/v1/auth/register`
  - Body: `{ "email": string, "password": string, "display_name": string }`
  - Response: `{ "token": string, "user": UserObject }`

- `GET /api/v1/user/profile`
  - Headers: `Authorization: Bearer <token>`
  - Response: `{ "user": UserObject, "entitlement": EntitlementObject }`

### Payment & UPI Verification
- `POST /api/v1/payments/verify-upi`
  - Headers: `Authorization: Bearer <token>`
  - Body:
    ```json
    {
      "transaction_ref": "427918365012",
      "plan_type": "LIFETIME",
      "amount_inr": 2499.00,
      "merchant_upi_id": "9137427970@fam"
    }
    ```
  - Behavior:
    - 1. Rate-limit checks (max 3 verification attempts per user per 10 minutes).
    - 2. Queries banking partner settlement API to verify UTR credit matches amount and merchant VPA.
    - 3. Creates an active entitlement record in the database.
    - 4. Returns cryptographically signed entitlement JWT.
  - Response:
    ```json
    {
      "status": "VERIFIED",
      "entitlement": {
        "tier": "LIFETIME",
        "active": true,
        "valid_until": null
      }
    }
    ```

### AI Live Contextual Comments
- `POST /api/v1/simulation/comments`
  - Headers: `Authorization: Bearer <token>`
  - Body:
    ```json
    {
      "spoken_context": "I just got back from college exams",
      "tone": "MIXED",
      "current_viewers": 1420
    }
    ```
  - Response:
    ```json
    {
      "comments": [
        { "sender": "sammy_tech", "text": "How was campus today?", "badge": null },
        { "sender": "pixel_queen", "text": "Hope you aced those finals! 📚", "badge": "VIP" },
        { "sender": "hype_beast", "text": "W college grind! 🔥", "badge": "MOD" }
      ]
    }
    ```
