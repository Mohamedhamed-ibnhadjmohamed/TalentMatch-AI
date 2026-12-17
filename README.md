# TalentMatch AI

TalentMatch AI est une plateforme de recrutement intelligente construite autour d'une architecture **Spring Boot 4.2 + Spring AI 2.1 + MCP**.

Le projet est composé de quatre modules :

- un **frontend Angular** (`frontend/`) : interface en français (dashboard, assistant IA, pages de consultation),
- un **agent backend** (`agent-client`) : API REST de chat et orchestration des outils MCP via Gemini,
- un **serveur MCP Data** (`mcp-data-server`) : accès aux données métier (candidats, offres, compétences, candidatures) en MySQL,
- un **serveur MCP RAG** (`mcp-rag-server`) : recherche documentaire dans les documents recrutement via embeddings Ollama.

## Architecture

```text
Frontend Angular (:4200)
  - /api proxy -> agent-client
                 |
                 v
agent-client (:8081)
  - GET /chat (conversationId)
  - Spring AI ChatClient (Gemini)
  - Mémoire de conversation en RAM (SessionMemoryAdvisor)
  - Client MCP (Streamable HTTP)
        |                          |
        | outils MCP               | outils MCP
        v                          v
mcp-data-server (:9090)     mcp-rag-server (:9091)
  - MySQL (talentmatch)      - Documents (classpath:docs)
  - 4 tables / 20 outils     - Embeddings Ollama (nomic-embed-text)
    CRUD                     - SimpleVectorStore (RAM)
                             - searchKnowledgeBase
```

### Principes

- Le LLM **n'accède pas directement** à la base de données : il passe exclusivement par les outils MCP.
- `agent-client` **ne contient ni couche SQL/JPA ni code RAG local** : toute la donnée vient des serveurs MCP.
- Les données métier (MySQL) et la documentation (RAG) sont servies par deux serveurs MCP distincts.
- La mémoire de conversation est **isolée par `conversationId`** et stockée en mémoire : elle est perdue au redémarrage de l'agent.
- Le score de matching est un champ de la table `candidatures` (`score_matching`) renseigné via les outils de candidature. Il n'existe pas (actuellement) d'outil dédié au calcul automatique du matching.

## Modules

| Module | Rôle | Port par défaut |
|---|---|---:|
| `frontend/` | Interface Angular 22 : dashboard, chat, consultation des données | `4200` |
| `agent-client/` | API REST de chat, Spring AI (Gemini), mémoire de conversation, client MCP, sécurité | `8081` |
| `mcp-data-server/` | Serveur MCP métier : MySQL, 4 entités/repositories, 20 outils CRUD | `9090` |
| `mcp-rag-server/` | Serveur MCP RAG : ingestion txt/pdf, vectorisation, recherche sémantique | `9091` |

## Stack technique

- **Java 21**
- **Spring Boot 4.2.0**
- **Spring AI 2.1.0**
- **MCP (Streamable HTTP)** : `spring-ai-starter-mcp-client` (agent) / `spring-ai-starter-mcp-server-webmvc` (serveurs)
- **LLM chat** : Google Gemini (`gemini-3.5-flash-lite`)
- **Mémoire** : Spring AI Session (`InMemorySessionRepository` + `DefaultSessionService` + `SessionMemoryAdvisor`)
- **Embeddings RAG** : Ollama + `nomic-embed-text`, `SimpleVectorStore` en mémoire
- **Base de données** : MySQL 8+ (Spring Data JPA / Hibernate) — **uniquement dans `mcp-data-server`**
- **Frontend** : Angular 22, TypeScript, Standalone Components, Reactive Forms, signals
- **Build** : Maven Wrapper (`mvnw`, `mvnw.cmd`) côté backend, npm côté frontend
- **Utilitaires** : Lombok, Spring Actuator, Springdoc OpenAPI et Spring Security (agent-client)

## Prérequis

- JDK 21 installé et `JAVA_HOME` configuré
- Node.js 26+ et npm (pour `frontend`)
- MySQL 8+ en cours d'exécution (pour `mcp-data-server`)
- Ollama en cours d'exécution (pour `mcp-rag-server`)
- Modèle d'embedding Ollama téléchargé : `nomic-embed-text`
- Une clé API Gemini

Vérifications utiles (PowerShell) :

```powershell
$env:JAVA_HOME="C:\Program Files\Java\jdk-21"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
java -version
.\mvnw.cmd -v
```

## Configuration

### 1) Clé Gemini

`agent-client` lit la clé API depuis :

- `GEMINI_API_KEY` (prioritaire)
- ou `GOOGLE_GENAI_API_KEY` (fallback)

```powershell
$env:GEMINI_API_KEY="votre_cle_api"
```

> **Important** : ne jamais committer de clé API dans `application.properties`. Préférez une variable d'environnement.
> Le fichier `application-local.properties` (import optionnel) permet une configuration locale, mais il n'est pas ignoré par Git dans l'état actuel : ne le commitez pas.

### 2) Base MySQL

Seul `mcp-data-server` utilise une base de données :

| Module | Base | URL par défaut |
|---|---|---|
| `mcp-data-server` | `talentmatch` | `jdbc:mysql://localhost:3306/talentmatch?createDatabaseIfNotExist=true` |

Identifiants par défaut : `root` / mot de passe vide (à adapter en local).
`spring.jpa.hibernate.ddl-auto=update` crée/met à jour les tables : `candidats`, `offres`, `competences`, `candidatures`.

`agent-client` n'a **aucune** configuration `spring.datasource` : il n'a pas de base locale.

### 3) Ports et endpoints MCP

| Service | URL |
|---|---|
| Agent REST | `http://localhost:8081` |
| MCP Data Server | `http://localhost:9090/mcp` |
| MCP RAG Server | `http://localhost:9091/mcp` |

L'agent se connecte aux deux serveurs via :

```properties
spring.ai.mcp.client.streamable-http.connections.mcpproduct.url=http://localhost:9090/mcp
spring.ai.mcp.client.streamable-http.connections.mcpknowledge.url=http://localhost:9091/mcp
```

> Les noms de connexions `mcpproduct` / `mcpknowledge` sont conservés pour compatibilité ; ils pointent respectivement vers le serveur métier et le serveur documentaire.

### 4) RAG (Ollama / ingestion)

Configuration par défaut de `mcp-rag-server` :

```properties
spring.ai.model.chat=none
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.embedding.model=nomic-embed-text
rag.ingestion.enabled=true
```

Au démarrage, le serveur RAG :

1. lit les fichiers `.txt` et `.pdf` de `mcp-rag-server/src/main/resources/docs/`,
2. ajoute les métadonnées `source` et `page`,
3. découpe le texte en chunks de 200 tokens,
4. vectorise les chunks dans un `SimpleVectorStore` en mémoire.

`searchKnowledgeBase` retourne les passages pertinents avec leurs sources. Paramètres ajustables : `rag.top-k` (défaut `10`) et `rag.similarity-threshold` (défaut `0.5`).

## Démarrage

Lancer les services dans cet ordre.

### 1. Prérequis runtime

```powershell
# MySQL doit être démarré
ollama serve
ollama pull nomic-embed-text
```

### 2. Serveur MCP Data

```powershell
cd "D:\Projets\TalentMatch AI\mcp-data-server"
$env:JAVA_HOME="C:\Program Files\Java\jdk-21"
.\mvnw.cmd spring-boot:run
```

### 3. Serveur MCP RAG

```powershell
cd "D:\Projets\TalentMatch AI\mcp-rag-server"
$env:JAVA_HOME="C:\Program Files\Java\jdk-21"
.\mvnw.cmd spring-boot:run
```

### 4. Agent client

```powershell
cd "D:\Projets\TalentMatch AI\agent-client"
$env:JAVA_HOME="C:\Program Files\Java\jdk-21"
$env:GEMINI_API_KEY="votre_cle_api"
.\mvnw.cmd spring-boot:run
```

### 5. Frontend Angular

```powershell
cd "D:\Projets\TalentMatch AI\frontend"
npm install
npm start
```

Interface disponible sur <http://localhost:4200>. Le détail est dans `frontend/README.md`.

## Intégration frontend ↔ backend

- Le frontend appelle uniquement `agent-client` via une URL relative `/api`, proxifiée vers `http://localhost:8081`
  par `frontend/proxy.conf.json` : `/api/chat?...` → `/chat?...`. Aucun CORS n'est nécessaire en développement.
- Il ne communique **ni avec MySQL, ni directement avec les serveurs MCP** (9090/9091).
- Les pages `/candidats`, `/offres` et `/candidatures` affichent un état « endpoints manquants » :
  `agent-client` n'expose aucun endpoint REST CRUD ni endpoint de statistiques. Aucune donnée fictive n'est affichée.
- Le chatbot conserve un `conversationId` et propose un bouton « Nouvelle conversation ».
- La clé Gemini reste côté backend : aucune clé n'est embarquée dans le bundle Angular.

## Endpoint de l'agent

### Chat

- `GET /chat?request=...&conversationId=...`

  - `request` (obligatoire) : question ou message de l'utilisateur.
  - `conversationId` (optionnel, défaut `default`) : identifiant de conversation. Chaque identifiant possède son propre historique, isolé des autres.
  - Le LLM dispose des outils MCP des deux serveurs et suit le prompt système TalentMatch (réponses en français, pas de données inventées, distinction entre données métier et documents sources).

Il n'existe pas d'autres endpoints métier dans `agent-client` : les anciens endpoints `/api/produits`, `/api/categories` et `/rag-naif` ont été retirés.

## Outils MCP exposés

### `mcp-data-server` (20 outils)

| Domaine | Outils |
|---|---|
| Candidats | `listCandidats`, `getCandidat`, `createCandidat`, `updateCandidat`, `deleteCandidat` |
| Offres | `listOffres`, `getOffre`, `createOffre`, `updateOffre`, `deleteOffre` |
| Compétences | `listCompetences`, `getCompetence`, `createCompetence`, `updateCompetence`, `deleteCompetence` |
| Candidatures | `listCandidatures`, `getCandidature`, `createCandidature`, `updateCandidature`, `deleteCandidature` |

Les outils de candidature permettent de renseigner `statut` et `scoreMatching` (champ `score_matching`).

### `mcp-rag-server` (1 outil)

- `searchKnowledgeBase(query)` : recherche sémantique dans les documents ingérés ; retourne les passages pertinents et la liste des sources (`nom de document`, `page` pour les PDF).

## Documents intégrés au RAG

- `politique_recrutement.txt`
- `guide_entretien.txt`
- `grille_evaluation_candidat.txt`
- `cgv_prestation_recrutement.pdf`

## Vérification / debug MCP

```powershell
npx @modelcontextprotocol/inspector
```

Puis tester :

- `http://localhost:9090/mcp` (data)
- `http://localhost:9091/mcp` (rag)

Vérifier `tools/list`, puis un `tools/call`.

## Tests et compilation

```powershell
cd "D:\Projets\TalentMatch AI\agent-client"
.\mvnw.cmd clean compile

cd "D:\Projets\TalentMatch AI\mcp-data-server"
.\mvnw.cmd test

cd "D:\Projets\TalentMatch AI\mcp-rag-server"
.\mvnw.cmd test

cd "D:\Projets\TalentMatch AI\frontend"
npm run build
```

> Les tests et le démarrage peuvent dépendre de services externes (MySQL, Ollama, clé Gemini, serveurs MCP).

## Structure du dépôt

```text
TalentMatch AI/
├── frontend/           # Interface Angular 22 (dashboard, chat, consultation)
├── agent-client/       # API REST, Spring AI Gemini, mémoire de session, client MCP
├── mcp-data-server/    # Serveur MCP métier (MySQL, JPA, outils CRUD)
├── mcp-rag-server/     # Serveur MCP RAG (Ollama embeddings, vector store, docs)
└── README.md
```

## Points d'attention

- L'historique de conversation est stocké **en mémoire** dans l'agent : il disparaît au redémarrage. Une persistance (par exemple JDBC) n'est pas implémentée à ce jour.
- Le serveur RAG utilise un vector store **en mémoire** : les documents sont ré-ingérés à chaque démarrage (nécessite Ollama).
- Le port de l'agent est actuellement `8081` dans le code. Si vous le modifiez, mettez aussi à jour ce README, `frontend/proxy.conf.json` et `frontend/src/environments/environment.ts`.
- Le proxy Angular n'est actif qu'en développement (`ng serve`). En production, prévoyez un reverse proxy vers `agent-client` ou activez le CORS côté backend.
