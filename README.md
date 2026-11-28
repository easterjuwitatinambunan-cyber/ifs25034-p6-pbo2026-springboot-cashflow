# ifs25034-p6-pbo2026-springboot-cashflow

Praktikum P6 PBO 2026 — Studi Kasus Cashflow (Spring Boot 4.1.2, Vaadin 25.3.4, JDBC PostgreSQL, AI OpenAI-compatible, Clean Architecture).

## Menjalankan
1. Buat database: `CREATE DATABASE pbo2026_cashflow;`
2. Edit `.env` (DB_PASSWORD, OPENAI_ENDPOINT / OPENAI_KEY / OPENAI_MODEL).
3. Jalankan `.\mvnw.cmd spring-boot:run` (atau tombol Run `App` di IntelliJ), buka http://localhost:8080
4. Login admin: `ROOT_USERNAME` / `ROOT_PASSWORD` di `.env`.
5. Tes + coverage: `.\mvnw.cmd clean verify` → `target/site/jacoco/index.html`
6. JAR produksi: `.\mvnw.cmd clean package -Pproduction`

Jika belum ada `mvnw`/`mvnw.cmd`/`.mvn/`, salin dari proyek Todo List, atau jalankan `mvn wrapper:wrapper`.
