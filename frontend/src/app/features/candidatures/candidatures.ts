import { Component } from '@angular/core';
import { MissingEndpoint } from '../../core/models/backend.models';
import { MissingEndpoints } from '../../shared/components/missing-endpoints/missing-endpoints';

@Component({
  selector: 'app-candidatures',
  imports: [MissingEndpoints],
  template: `
    <div class="page">
      <div class="page-title">
        <h2>Candidatures</h2>
        <p>Candidat, offre associée, statut et score de matching renseigné dans la base.</p>
      </div>
      <app-missing-endpoints
        title="Candidatures"
        description="Aucun endpoint REST n'expose les candidatures dans agent-client. Le score de matching est un champ (score_matching) renseigné via les outils de candidature : le frontend ne le calcule pas."
        [endpoints]="endpoints"
        question="Liste des candidatures avec le candidat, l offre, le statut et le score de matching"
      />
    </div>
  `,
})
export class Candidatures {
  readonly endpoints: readonly MissingEndpoint[] = [
    { method: 'GET', path: '/api/candidatures', purpose: 'Consulter les candidatures avec candidat, offre, statut et scoreMatching.' },
    { method: 'GET', path: '/api/candidatures/{id}', purpose: 'Afficher le détail d une candidature.' },
    { method: 'GET', path: '/api/candidatures?candidatId=', purpose: 'Filtrer les candidatures d un candidat.' },
    { method: 'GET', path: '/api/candidatures?offreId=', purpose: 'Filtrer les candidatures d une offre.' },
  ];
}
