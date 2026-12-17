import { Component } from '@angular/core';
import { MissingEndpoint } from '../../core/models/backend.models';
import { MissingEndpoints } from '../../shared/components/missing-endpoints/missing-endpoints';

@Component({
  selector: 'app-offres',
  imports: [MissingEndpoints],
  template: `
    <div class="page">
      <div class="page-title">
        <h2>Offres d'emploi</h2>
        <p>Titre, description, entreprise et localisation des offres suivies par la plateforme.</p>
      </div>
      <app-missing-endpoints
        title="Offres"
        description="Aucun endpoint REST de gestion des offres n'est exposé par agent-client. Les offres sont consultables pour l'instant via l'assistant IA et les outils MCP du serveur data."
        [endpoints]="endpoints"
        question="Liste des offres avec leur entreprise et leur localisation"
      />
    </div>
  `,
})
export class Offres {
  readonly endpoints: readonly MissingEndpoint[] = [
    { method: 'GET', path: '/api/offres', purpose: 'Consulter la liste des offres.' },
    { method: 'GET', path: '/api/offres/{id}', purpose: 'Afficher le détail d une offre.' },
    { method: 'GET', path: '/api/offres/search?q=', purpose: 'Rechercher et filtrer par titre, entreprise ou localisation.' },
    { method: 'POST', path: '/api/offres', purpose: 'Créer une offre (titre, description, entreprise, localisation).' },
    { method: 'PUT', path: '/api/offres/{id}', purpose: 'Modifier une offre existante.' },
    { method: 'DELETE', path: '/api/offres/{id}', purpose: 'Supprimer une offre après confirmation.' },
  ];
}
