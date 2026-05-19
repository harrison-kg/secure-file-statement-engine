Secure Statement API
 
---

OVERVIEW

This API allows authenticated users to:
- Upload account statements (PDF)
  - Store securely in MinIO (object storage)
  - Retrieve via secure signed URL
  - Enforce strict user-level access control
  - Track activity via audit logging

---

ARCHITECTURE

Client -> Spring Boot API -> (Keycloak, SQL Server, MinIO)

---

GETTING STARTED

1. Clone repository
   2. Create .env file with:

DB_PASSWORD=s3cur3St4t3m3nt
MINIO_USER=admin
MINIO_PASSWORD=StrongPassword123!
KC_ADMIN=admin
KC_PASSWORD=admin

3. Run system:

docker-compose up -d

4. Access services:
API: http://localhost:8080
Keycloak: http://localhost:8081
MinIO Console: http://localhost:10001

---

KEYCLOAK SETUP

- Create realm: statement-realm
  - Create client: statement-service
  - Create user: 12345 / test123
  - Assign role: ROLE_USER

---

MINIO

Bucket: statements (auto-created)

---

TESTING

1. Get token:
curl -X POST "http://localhost:8081/realms/statement-realm/protocol/openid-connect/token" -H "Content-Type: application/x-www-form-urlencoded" -d "grant_type=password" -d "client_id=statement-service" -d "username=12345" -d "password=test123"

   2. Upload file:
   curl -X POST "http://localhost:8080/api/statements/upload" -H "Authorization: Bearer <TOKEN>" -F "file=@statement.pdf"

   3. Get signed URL:
   curl -X GET "http://localhost:8080/api/statements/{id}" -H "Authorization: Bearer <TOKEN>"

---

SECURITY

- Identity from JWT
  - Ownership enforced
  - Private MinIO bucket
  - Signed URLs expire in 30 minutes

---

DOCKER COMMANDS

Start: docker-compose up -d
Stop: docker-compose down
Reset: docker-compose down -v
Scale: docker-compose up -d --scale statement-api=3

---

SUMMARY

Secure upload, storage, and access of customer statements with strong authentication, authorization, and audit logging.
