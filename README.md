# TalentMatch AI

TalentMatch AI est une plateforme de recrutement intelligente construite autour d'une architecture **Spring Boot + Spring AI + MCP**.  
Le projet combine :

- un **backend agent** (API REST + chat IA) qui orchestre des outils MCP,
- un **serveur MCP Data** pour les données métier (candidats, offres, candidatures, matching),
- un **serveur MCP RAG** pour la recherche documentaire (politiques/conditions) via embeddings.

> État actuel : backend et serveurs MCP présents. Le frontend Angular prévu dans la documentation n'est pas encore inclus dans ce dépôt.

## Architecture

```text
Client (REST / Swagger / futur frontend)
                |
                v
agent-client (:8081)
  - API REST
  - Spring Security (base)
  - ChatClient Spring AI (Gemini)
  - Client MCP (Streamable HTTP)
        |                         |
        | tools MCP               | tools MCP
        v                         v
mcp-data-server (:9090)     mcp-rag-server (:9091)
  - MySQL (talentmatch)       - Documents (classpath:docs)
  - Outils métier             - Embeddings Ollama (nomic-embed-text)
  - Matching déterministe     - Vector store / recherche sémantique
```

### Principes
- Le LLM **n'accède pas directement** à la base de données : il passe par des outils MCP.
- Le matching candidat/offre est **déterministe** (compétences + expérience), calculé côté serveur data.
- Le serveur RAG répond uniquement à partir des documents ingérés.

## Modules

| Module | Rôle | Port par défaut |
|---|---|---:|
| `agent-client/` | Backend principal : endpoints REST, chat IA, intégration MCP client, sécurité | `8081` |
| `mcp-data-server/` | Serveur MCP métier : MySQL + outils candidats/offres/candidatures/matching + seed démo | `9090` |
| `mcp-rag-server/` | Serveur MCP RAG : ingestion de documents et recherche dans la base de connaissances | `9091` |

## Stack technique

- **Java 21**
- **Spring Boot 4.2.0**
- **Spring AI 2.1.0**
- **MCP (Streamable HTTP)** : `spring-ai-starter-mcp-client` / `spring-ai-starter-mcp-server-webmvc`
- **LLM chat** : Google Gemini (`gemini-3.5-flash-lite` via Spring AI)
- **Embeddings RAG** : Ollama + `nomic-embed-text`
- **Base de données** : MySQL 8+ (Spring Data JPA / Hibernate)
- **Build** : Maven Wrapper (`mvnw`, `mvnw.cmd`)
- **Utilitaires** : Lombok, Spring Actuator, Springdoc OpenAPI (agent-client)

## Prérequis

- JDK 21 installé (`JAVA_HOME` configuré)
- MySQL 8+ en cours d'exécution
- Ollama en cours d'exécution (pour le RAG)
- Modèle Ollama d'embedding téléchargé : `nomic-embed-text`
- Une clé API Gemini

Vérifications utiles (PowerShell) :

```powershell
$env:JAVA_HOME="C:\Program Files\Java\jdk-21"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
java -version
.\mvnw.cmd -v
```

## Configuration

### 1) Variables d'environnement

`agent-client` lit la clé Gemini depuis :

- `GEMINI_API_KEY` (prioritaire)
- ou `GOOGLE_GENAI_API_KEY` (fallback)

Exemple (PowerShell) :

```powershell
$env:GEMINI_API_KEY="votre_cle_api"
```

### 2) Bases MySQL

Par défaut (voir `application.properties` de chaque module) :

| Module | Base | URL par défaut |
|---|---|---|
| `agent-client` | `gestionCatalogue` | `jdbc:mysql://localhost:3306/gestionCatalogue?createDatabaseIfNotExist=true` |
| `mcp-data-server` | `talentmatch` | `jdbc:mysql://localhost:3306/talentmatch?createDatabaseIfNotExist=true` |

Identifiants par défaut : `root` / mot de passe vide (à adapter en local).

> Remarque : les deux modules n'utilisent pas la même base par défaut dans l'état actuel du code. Alignez la configuration selon votre besoin (démo catalogue vs. TalentMatch).

### 3) Ports et endpoints MCP

- MCP Data Server : `http://localhost:9090/mcp`
- MCP RAG Server : `http://localhost:9091/mcp`

L'agent est configuré pour se connecter aux deux serveurs via `spring.ai.mcp.client.streamable-http.connections.*`.

### 4) RAG (Ollama / ingestion)

Configuration par défaut (`mcp-rag-server`) :

- `spring.ai.ollama.base-url=http://localhost:11434`
- `spring.ai.ollama.embedding.model=nomic-embed-text`
- `rag.ingestion.enabled=true`

Au démarrage, le serveur RAG ingère les documents présents dans `mcp-rag-server/src/main/resources/docs/` (txt/pdf), les découpe, puis les vectorise.

## Démarrage

Lancer les services dans l'ordre suivant.

### 1. Prérequis runtime

```powershell
# MySQL doit être démarré
ollama serve
ollama pull nomic-embed-text
```

### 2. Démarrer le serveur MCP Data

```powershell
cd "D:\Projets\TalentMatch AI\mcp-data-server"
$env:JAVA_HOME="C:\Program Files\Java\jdk-21"
.\mvnw.cmd spring-boot:run
```

### 3. Démarrer le serveur MCP RAG

```powershell
cd "D:\Projets\TalentMatch AI\mcp-rag-server"
$env:JAVA_HOME="C:\Program Files\Java\jdk-21"
.\mvnw.cmd spring-boot:run
```

### 4. Démarrer l'agent client

```powershell
cd "D:\Projets\TalentMatch AI\agent-client"
$env:JAVA_HOME="C:\Program Files\Java\jdk-21"
$env:GEMINI_API_KEY="votre_cle_api"
.\mvnw.cmd spring-boot:run
```

## Endpoints (agent-client)

### Chat / RAG

- `GET /chat?request=...&conversationId=...`  
  Chat avec mémoire de conversation et outils MCP (produits + base de connaissances selon configuration/outils exposés).
- `GET /rag-naif?question=...` (alias `/naive-rag`)  
  Réponse basée sur l'outil MCP `searchKnowledgeBase` (RAG documentaire).

### API métier (exposée par `agent-client`)

Le module contient aussi des contrôleurs REST "catalogue/produit" (héritage de la base TP) :

- `/api/produits` (CRUD produits)
- `/api/categories` (CRUD catégories)

> Selon votre objectif TalentMatch, ces endpoints peuvent être remplacés/étendus par des endpoints candidats/offres/candidatures.

## Outils MCP exposés

### `mcp-data-server` (métier TalentMatch)

Outils principaux (exemples) :
- Offres : `listJobOffers`, `getJobOffer`, `createJobOffer`
- Candidats : `listCandidates`, `getCandidate`, `createCandidate`, `addSkillToCandidate`
- Candidatures : `applyToJob`, `listApplications`, `updateApplicationStatus`, `getApplicationsForCandidate`
- Matching : `matchCandidateToJob` (score déterministe 0-100, compétences + expérience)

Le serveur inclut aussi des outils de démo "catalogue produit" (`getProducts`, `getProduct`, etc.) issus du socle initial.

### `mcp-rag-server` (documentation)

- `searchKnowledgeBase` : recherche sémantique dans les documents ingérés (garantie, livraison, retour, CGV, etc.)

## Données de démonstration

`mcp-data-server` initialise automatiquement un jeu de données démo (candidats, recruteur, offres, compétences, candidature) si la base est vide.

Pour désactiver :

```properties
app.seed.enabled=false
```

## Vérification / debug MCP

Vous pouvez inspecter les serveurs MCP avec l'inspecteur MCP :

```powershell
npx @modelcontextprotocol/inspector
```

Puis tester :
- `http://localhost:9090/mcp` (data)
- `http://localhost:9091/mcp` (rag)

Vérifier notamment `tools/list` puis un `tools/call`.

## Tests

Lancer les tests par module :

```powershell
cd "D:\Projets\TalentMatch AI\agent-client"
.\mvnw.cmd test

cd "D:\Projets\TalentMatch AI\mcp-data-server"
.\mvnw.cmd test

cd "D:\Projets\TalentMatch AI\mcp-rag-server"
.\mvnw.cmd test
```

> Certains tests/intégrations peuvent dépendre de services externes (MySQL, Ollama, clé API, configuration MCP) selon l'état du projet.

## Structure du dépôt (simplifiée)

```text
TalentMatch AI/
├── agent-client/        # Backend principal (REST, Security, Spring AI, MCP Client)
├── mcp-data-server/     # MCP Server métier (MySQL, JPA, outils matching)
├── mcp-rag-server/      # MCP Server RAG (Ollama embeddings, vector store, docs)
└── README.md
```

## Notes / points d'attention

- Le projet contient encore des traces du socle "catalogue produit" (entités/outils/endpoints) en parallèle du domaine TalentMatch : c'est normal en phase de transition.
- La configuration de sécurité et les endpoints REST TalentMatch peuvent évoluer dans les prochaines phases (JWT complet, rôles, CRUD métier côté agent).
- Le README racine décrit l'architecture cible ; référez-vous aussi au code des modules pour l'état exact implémenté.
