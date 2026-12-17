/**
 * Contrats TypeScript calques sur les entites JPA reelles de `mcp-data-server`.
 *
 * Important : `agent-client` n'expose actuellement aucun endpoint REST qui
 * retourne ces objets. Ces interfaces documentent le format JSON qui serait
 * consomme le jour ou des endpoints CRUD seraient ajoute au backend.
 * Elles ne sont pas utilisees pour appeler les serveurs MCP directement.
 */

export interface Candidat {
  readonly id: number;
  readonly nom: string;
  readonly prenom: string;
  readonly email: string;
  readonly telephone?: string | null;
  /** Correspond a la colonne `cv_url`. */
  readonly cvUrl?: string | null;
}

export interface Offre {
  readonly id: number;
  readonly titre: string;
  readonly description?: string | null;
  readonly entreprise?: string | null;
  readonly localisation?: string | null;
}

export interface Competence {
  readonly id: number;
  readonly nom: string;
}

export interface Candidature {
  readonly id: number;
  readonly candidat: Candidat;
  readonly offre: Offre;
  /** Correspond a la colonne `score_matching` : valeur renseignee, jamais calculee cote frontend. */
  readonly scoreMatching?: number | null;
  readonly statut?: string | null;
}

/** Definition d'un endpoint REST qui n'existe pas encore cote backend. */
export interface MissingEndpoint {
  readonly method: 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE';
  readonly path: string;
  readonly purpose: string;
}
