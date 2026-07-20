# SmartFin — Personal Finance & Loan Management System

A full-stack Spring Boot app for tracking income/expenses, preventing overspending, and managing personal loans with smart auto-categorization.

![Java](https://img.shields.io/badge/Java-17-orange) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen) ![MySQL](https://img.shields.io/badge/MySQL-8.0-blue) ![Docker](https://img.shields.io/badge/Docker-Ready-2496ED)

## Features

- Real-time dashboard with income/expense/loan charts (Chart.js)
- Auto-categorizes transactions from text descriptions
- Blocks overspending; warns at 50% of remaining balance
- Loan Manager with WhatsApp reminders
- PDF report export
- Spring Security + BCrypt authentication
- Dockerized for one-command deployment

## Tech Stack

Java 17 · Spring Boot · Spring Security · Spring Data JPA · Thymeleaf · Bootstrap 5 · Chart.js · MySQL · Docker

## Getting Started

**Docker (recommended)**
```bash
git clone https://github.com/<your-username>/smartfin.git
cd smartfin
docker-compose up --build
```
App runs at `http://localhost:8080`

**Local**
```bash
git clone https://github.com/<your-username>/smartfin.git
cd smartfin
mvn clean install
mvn spring-boot:run
```
Set DB credentials in `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/smartfin
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
```

## Project Structure

```
smartfin/
├── src/main/java/com/smartfin/
│   ├── controller/   # HTTP handlers
│   ├── service/      # Smart logic (categorization, validation)
│   ├── repository/   # Spring Data JPA
│   ├── entity/        # User, Transaction, Loan
│   └── config/        # Security config
├── src/main/resources/templates/  # Thymeleaf views
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

## Limitations

- Manual transaction entry (no bank/SMS sync)
- Single currency only
- Web only, no native mobile app
- Rule-based categorization (not ML)

## Roadmap

- [ ] Open Banking API integration
- [ ] ML-based spending insights
- [ ] Mobile app (Flutter/React Native)
- [ ] Multi-currency support
- [ ] OCR receipt scanning

## Team

| Name | Role |
|---|---|
| Rafsan Mojib Rafi | Lead Developer — Architecture, Security, Smart Logic |
| Md Bipul Ahamed | Backend — Auth, DB Schema |
| Tahmid Hasan | Frontend — UI, Chart.js |
| Farhana Akter Ritu | Loan Module, Testing |
| Imam Ahbab Rahat | PDF Reporting, Docs |

Built for CSE222: Object Oriented Programming Lab, Daffodil International University — Supervisor: Naymul Islam.

## License

Academic project — DIU coursework.
