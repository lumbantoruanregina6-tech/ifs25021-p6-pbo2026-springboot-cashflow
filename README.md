# Cashflow (PBO 2026 P6) - Spring Boot + Vaadin + PostgreSQL + AI

## Menjalankan (development)
1. JDK 25 dan PostgreSQL aktif; buat database: `CREATE DATABASE pbo2026_cashflow;`
2. Salin `.env.example` menjadi `.env`, lalu isi `DB_PASSWORD`, `OPENAI_ENDPOINT`, `OPENAI_KEY`, `OPENAI_MODEL`.
3. `.\mvnw.cmd spring-boot:run` lalu buka http://localhost:8080 (login awal: ROOT_USERNAME / ROOT_PASSWORD).

## Tes + coverage 100%
`.\mvnw.cmd clean verify` (laporan: `target/site/jacoco/index.html`)

## Build produksi
`.\mvnw.cmd clean package -Pproduction` lalu `java -jar target\ifs25021-p6-pbo2026-springboot-cashflow-0.0.1-SNAPSHOT.jar`
Semua konfigurasi dibaca dari environment variable / `.env` (lihat `.env.example`).

## Struktur
`domain` (entity, port, exception) -> `usecase` -> `adapter` (jdbc, in-memory, ai, storage, presenter) -> `config` -> `framework` (auth, view Vaadin, web).
