# Skill Exchange Marketplace

A full-stack local service marketplace that connects customers with service providers. Customers can discover services, book appointments, and review completed services, while providers can manage their listings and bookings.

## Features

### Authentication and User Management

- User registration and login.
- JWT-based authentication.
- Role-based access control.
- Customer, Provider, and Admin roles.

### Customer Features

- Browse available services.
- View provider profiles.
- Book services.
- Track booking status.
- Cancel bookings.
- Submit reviews after completed bookings.

### Provider Features

- Create and manage service listings.
- Activate or deactivate services.
- View customer bookings.
- Accept or reject booking requests.
- Complete bookings.
- Manage provider profiles.

### Admin Features

- Admin dashboard with platform statistics.
- View and manage users.
- Monitor service listings.
- Activate or deactivate services.
- View booking records.

## Technology Stack

**Backend**

- Java
- Spring Boot
- Spring Security
- Spring Data JPA
- JWT Authentication
- Maven

**Frontend**

- React.js
- Vite
- JavaScript
- CSS

**Database**

- MySQL

**Tools**

- Visual Studio Code
- Postman
- Git and GitHub

## Project Structure

```text
skill-exchange/
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   └── test/
├── frontend/
│   ├── src/
│   └── package.json
├── pom.xml
└── README.md
```

## Local Setup

### Prerequisites

- JDK 17 or compatible configured project JDK
- Node.js and npm
- MySQL
- Git

### 1. Clone the repository

```bash
git clone https://github.com/Abhisri7290/skill-exchange-marketplace.git
cd skill-exchange-marketplace
```

### 2. Configure MySQL

Create the database:

```sql
CREATE DATABASE skill_exchange;
```

Configure these environment variables before starting the backend:

```text
DB_URL=jdbc:mysql://localhost:3306/skill_exchange
DB_USERNAME=root
DB_PASSWORD=your_database_password
JWT_SECRET=your_secure_random_secret
```

The JWT secret must be at least 32 bytes.

### 3. Start the backend

From the project root:

```bash
mvnw.cmd spring-boot:run
```

Backend address:

```text
http://localhost:8080
```

### 4. Start the frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

Frontend address:

```text
http://localhost:5173
```

Create a frontend `.env` file containing:

```env
VITE_API_BASE_URL=http://localhost:8080
```

## Testing

Run backend tests:

```bash
mvnw.cmd test
```

## Security

- Passwords are hashed using BCrypt.
- JWT-based stateless authentication.
- Role-based endpoint authorization.
- Public registration cannot assign the ADMIN role.
- Database credentials and JWT secrets are supplied through environment variables.

## Project Status

Development completed for the core customer, provider, and admin workflows. Deployment preparation is in progress.
