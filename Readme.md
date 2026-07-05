# 🏦 Projet Architecture JEE : Gestion Bancaire Intelligente avec Agent AI

### Évaluation Finale - Projet Spring Boot, Angular, JWT & Spring Security

## 📝 Description du Projet

Ce projet consiste en une application d'entreprise full-stack permettant de gérer des comptes bancaires (Courants et Épargnes) et leurs opérations associées (Débits et Crédits). L'application intègre un système d'audit traçant l'auteur de chaque action, un tableau de bord visuel pour l'aide à la décision, ainsi qu'un agent d'intelligence artificielle (Chatbot RAG) connecté à un client Telegram pour répondre aux questions des utilisateurs sur la réglementation bancaire.

---

## 🚀 Fonctionnalités Clés

### 1. Backend (Architecture Restful & Métier)

- **Modélisation JPA Avancée :** Gestion de l'héritage des comptes (`SINGLE_TABLE`) pour différencier les Comptes Courants (avec découvert autorisé) et les Comptes Épargne (avec taux d'intérêt).
- **Traçabilité & Audit :** Enregistrement automatique de l'identifiant de l'utilisateur authentifié ayant effectué chaque ajout ou modification sur les clients, comptes et opérations (via `AuditorAware` + Spring Data JPA Auditing, voir `JpaAuditingConfig`).
- **Documentation :** API entièrement documentée et testable via Swagger UI (`/swagger-ui.html`).
- **Gestion complète des clients et comptes :** saisie, ajout, édition, suppression, recherche.

### 2. Sécurité (Spring Security & JWT)

- Sécurisation des endpoints REST par l'authentification basée sur les **JSON Web Tokens (JWT)**.
- Gestion des utilisateurs, des rôles, du processus de connexion et de **modification du mot de passe** (`PUT /users/me/password`).
- Configuration stricte des règles CORS pour sécuriser les échanges avec le frontend Angular (`http://localhost:4200`).

### 3. Frontend (Angular & Dashboard)

- Interface utilisateur moderne (Angular 19, standalone components, Bootstrap 5) pour la gestion CRUD des clients et des comptes (saisie, recherche, édition, suppression).
- **Éléments Visuels Riches :** icônes dynamiques (vert pour les crédits, rouge pour les débits) sur l'historique des opérations, avatars pour les profils clients, design en cartes (_cards_).
- **Dashboard Décisionnel :** graphiques via `ng2-charts` (ChartJS) montrant la répartition des types de comptes et le solde par compte.
- Sécurisation du routing via un `authGuard` + intercepteur HTTP qui attache automatiquement le token JWT à chaque requête.

### 4. Agent AI & Chatbot RAG (Retrieval-Augmented Generation)

- Implémentation d'un service d'intelligence artificielle basé sur **Spring AI 1.0** et l'API **OpenAI**.
- Utilisation de la technique **RAG** avec un stockage vectoriel en mémoire (`SimpleVectorStore`) pour ingérer le document de conditions bancaires (`resources/documents/conditions-bancaires.txt`).
- **Intégration Telegram :** un bot Telegram connecté écoute les requêtes des utilisateurs, interroge la base documentaire vectorielle, et fournit des réponses personnalisées (désactivé par défaut, voir section Chatbot ci-dessous).
- Le chatbot est aussi accessible directement depuis l'application web (page "Assistant AI", endpoint `POST /chatbot/ask`) — pas seulement via Telegram.
- **Dégradation propre :** si la clé OpenAI est absente/invalide, l'application démarre normalement et le chatbot répond simplement qu'il est indisponible, au lieu de faire planter tout le backend.

---

## 🛠️ Technologies Utilisées

- **Backend :** Spring Boot 3.3, Spring Data JPA, Spring Security, Spring AI 1.0, Lombok, JJWT.
- **Documentation API :** Springdoc OpenAPI Starter WebMVC UI (v2.1.0).
- **Base de Données :** H2 (dev, en mémoire) / MySQL (prod, config prête à décommenter).
- **Frontend :** Angular 19, TypeScript, Bootstrap 5, Bootstrap Icons.
- **Graphiques :** Chart.js / ng2-charts.
- **IA & Messagerie :** OpenAI API (via Spring AI), Telegram Bots (`org.telegram:telegrambots`).

---

## 📦 Structure du projet

```
Projet Spring Angular JWT Spring Security/
├── backend/                    ← Projet Spring Boot buildable (Maven)
│   └── src/main/java/com/example/bankapp/
│       ├── entities/           (Customer, BankAccount, CurrentAccount, SavingAccount, AccountOperation, AppUser, AppRole)
│       ├── dtos/                (records + validation)
│       ├── repositories/       (Spring Data JPA)
│       ├── mappers/             (BankMapper)
│       ├── services/            (BankAccountService, UserService + impl)
│       ├── controllers/        (CustomerRestController, BankAccountRestController, AuthController, UserController, ChatbotController)
│       ├── security/            (JwtService, JwtAuthenticationFilter, AppUserDetailsService)
│       ├── config/              (SecurityConfig, JpaAuditingConfig, OpenApiConfig, AiConfig, TelegramBotConfig, DataSeeder)
│       ├── services/ai/         (RagService - chatbot)
│       └── services/telegram/   (BankTelegramBot)
├── frontend/                    ← Application Angular 19 (standalone)
│   └── src/app/
│       ├── pages/                (login, dashboard, customers, accounts, account-detail, chatbot, change-password)
│       ├── services/             (auth, customer, account, chatbot)
│       ├── guards/ interceptors/
│       └── models/
```

---

## ▶️ Démarrage

### Prérequis

- Java 17+
- Node.js 20+ (Angular CLI installé via `npx`)
- (Optionnel) Un token de Bot Telegram (`@BotFather`) et une clé API OpenAI valide pour le chatbot

### 1. Backend

```bash
cd backend
mvn spring-boot:run
```

- API sur http://localhost:8080
- Swagger UI : http://localhost:8080/swagger-ui.html
- Console H2 : http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:bankappdb`)
- Au premier démarrage, `DataSeeder` crée automatiquement :
  - `admin / admin123` (rôles ADMIN + USER)
  - `user1 / user123` (rôle USER)
  - 2 clients de démo avec un compte courant et un compte épargne

### 2. Frontend

```bash
cd frontend
npm install
npm start
```

- Application sur http://localhost:4200 (redirige vers `/login`)

### 3. Migration MySQL (optionnel)

Décommenter le bloc MySQL dans `backend/src/main/resources/application.properties` (et commenter le bloc H2).

### 4. Chatbot AI (clé OpenAI)

Sans clé configurée, l'application démarre normalement mais le chatbot répond qu'il est indisponible. Pour l'activer, créer `backend/src/main/resources/application-secrets.properties` (ignoré par git) avec :
```properties
spring.ai.openai.api-key=sk-...
```

### 5. Bot Telegram (optionnel)

Le bot est désactivé par défaut (`telegram.bot.enabled=false` dans `application.properties`). Pour l'activer : renseigner `telegram.bot.token` et `telegram.bot.username` dans `application-secrets.properties`, puis passer `telegram.bot.enabled=true`.

---

## ✅ Vérifications effectuées

- `mvn compile` / `mvn spring-boot:run` : backend démarre et répond (testé avec de vraies requêtes HTTP : login JWT, CRUD clients/comptes, débit/crédit/virement, audit `performedBy`, changement de mot de passe, Swagger).
- `npm run build` (Angular) : compile sans erreur.
