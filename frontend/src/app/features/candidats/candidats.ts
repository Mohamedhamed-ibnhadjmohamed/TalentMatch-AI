import { Component } from '@angular/core';
import { MissingEndpoint } from '../../core/models/backend.models';
import { MissingEndpoints } from '../../shared/components/missing-endpoints/missing-endpoints';

@Component({
  selector: 'app-candidats',
  imports: [MissingEndpoints],
  template: `
    <div class="page">
      <div class="page-title">
        <h2>Candidats</h2>
        <p>Nom, prénom, email, téléphone et CV des candidats suivis par la plateforme.</p>
      </div>
      <app-missing-endpoints
        title="Candidats"
        description="agent-client n'expose aucun endpoint REST de gestion des candidats. Les données sont actuellement accessibles uniquement via les outils MCP du serveur data, à travers l'assistant IA."
        [endpoints]="endpoints"
        question="Liste des candidats avec leur email et leur téléphone"
      />
    </div>
  `,
})
export class Candidats {
  readonly endpoints: readonly MissingEndpoint[] = [
    { method: 'GET', path: '/api/candidats', purpose: 'Consulter la liste des candidats.' },
    { method: 'GET', path: '/api/candidats/{id}', purpose: 'Afficher le détail d un candidat.' },
    { method: 'GET', path: '/api/candidats/search?q=', purpose: 'Rechercher par nom, prénom ou email.' },
    { method: 'POST', path: '/api/candidats', purpose: 'Ajouter un candidat (nom, prénom, email, téléphone, cvUrl).' },
    { method: 'PUT', path: '/api/candidats/{id}', purpose: 'Modifier un candidat existant.' },
    { method: 'DELETE', path: '/api/candidats/{id}', purpose: 'Supprimer un candidat après confirmation.' },
  ];
}
