# Restaurant: Spring Boot secured web application

| Folder | What |
|---|---|
| `backend/` | Spring Boot 4 REST API: JWT in an HttpOnly cookie, RBAC, validation, logging, pagination, H2 encryption, Google login |
| `frontend/` | React + Vite client |

## Run the backend (https://localhost:8443)

```bash
cd backend
cp env.example src/main/resources/.env      # then fill in the secrets
mkcert -pkcs12 -p12-file src/main/resources/keystore.p12 localhost   # password: changeit
./mvnw spring-boot:run
```

The dev profile uses an encrypted in-memory H2 database. Its console is at
https://localhost:8443/h2-console (JDBC URL `jdbc:h2:mem:restaurant;CIPHER=AES`).

## Run the frontend (https://localhost:3001)

```bash
cd frontend
cp .env.example .env                        # set VITE_GOOGLE_CLIENT_ID
mkdir certs && mkcert -key-file certs/localhost-key.pem -cert-file certs/localhost.pem localhost
npm install
npm run dev
```

## Make an admin

Sign up, then in the H2 console:

```sql
UPDATE user_info SET role = 'ROLE_ADMIN' WHERE username = '<username>';
```
