# Frontend — TalentMatch AI

Application Angular 22 (Standalone Components) qui consomme **uniquement** l'API REST de `agent-client`.

## Démarrage

Prérequis : Node.js 26 (Angular 22 requiert Node `>=26.0.0`), backend `agent-client` démarré sur le port `8081`.

```powershell
cd "D:\Projets\TalentMatch AI\frontend"
npm install
npm start
```

Ouvrir ensuite <http://localhost:4200>.

### Proxy de développement

Le frontend appelle une URL relative `/api`. Le serveur de dev Angular la proxie vers `http://localhost:8081`
(voir `proxy.conf.json`) :

```text
/api/chat?request=...&conversationId=...  ->  http://localhost:8081/chat?request=...&conversationId=...
```

Cela évite toute configuration CORS dans Spring Boot. Le proxy n'est actif que pour `ng serve` ; pour une
mise en production, il faut servir le build statique derrière un reverse proxy ou activer le CORS côté backend.

## Scripts

| Commande | Rôle |
|---|---|
| `npm start` | Serveur de développement sur le port 4200 |
| `npm run build` | Build de production dans `dist/talentmatch-frontend` |
| `npm run watch` | Build de développement en continu |
| `npm test` | Lance la configuration de tests (aucun test écrit pour l'instant) |

## Pages

- `/dashboard` : présentation, accès rapide, explication de l'absence de statistiques REST.
- `/chat` : assistant IA connecté à `GET /chat`, historique isolé par `conversationId`.
- `/candidats`, `/offres`, `/candidatures` : état « endpoints manquants ». Aucune API REST de gestion
  n'existe dans `agent-client` : ces pages listent les endpoints nécessaires et proposent de poser la
  question à l'assistant. Aucune donnée fictive n'est affichée.

## Fonctionnement du chat

- `GET /api/chat` avec `request` et `conversationId`, réponse **texte brut** (`responseType: 'text'`).
- Un `conversationId` est généré au chargement et conservé pendant toute la conversation.
- Le bouton « Nouvelle conversation » génère un nouvel identifiant et vide l'historique local.
- Entrée envoie le message ; Maj + Entrée insère un retour à la ligne.
- Chargement, erreurs HTTP et réponses vides sont gérés (bulle d'erreur + notification).

Le frontend ne communique **jamais** avec MySQL ni directement avec les serveurs MCP (`9090` / `9091`) :
l'agent est le seul point d'entrée.

## Structure

```text
src/
├── app/
│   ├── core/
│   │   ├── interceptors/   # normalisation des erreurs HTTP
│   │   ├── models/         # interfaces ChatMessage, entités et endpoints manquants
│   │   └── services/       # ChatService, ToastService
│   ├── shared/components/  # icônes SVG, notifications, état "endpoints manquants"
│   ├── features/           # dashboard, chat, candidats, offres, candidatures
│   ├── layouts/            # sidebar + header
│   ├── app.config.ts
│   ├── app.routes.ts
│   └── app.ts
├── environments/environment.ts
├── styles.css
└── index.html
```

## Choix techniques

- Angular 22, TypeScript, Reactive Forms, HttpClient, Router, signals.
- Icônes SVG inline : aucune dépendance d'icônes (`lucide-angular` ne supporte pas Angular 22).
- Pas de NgRx : l'état local suffit (signals).
- Palette bleu foncé / blanc / gris clair, interface en français, responsive à 980 px et 680 px.
