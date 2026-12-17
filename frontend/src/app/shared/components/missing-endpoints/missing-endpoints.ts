import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MissingEndpoint } from '../../../core/models/backend.models';
import { Icon } from '../icon/icon';

/**
 * Etat honnete pour les sections dont l'API REST n'existe pas encore cote backend.
 * Aucun appel n'est effectue, aucune donnee n'est inventee.
 */
@Component({
  selector: 'app-missing-endpoints',
  imports: [RouterLink, Icon],
  templateUrl: './missing-endpoints.html',
  styleUrl: './missing-endpoints.css',
})
export class MissingEndpoints {
  readonly title = input.required<string>();
  readonly description = input.required<string>();
  readonly endpoints = input.required<readonly MissingEndpoint[]>();
  readonly question = input.required<string>();
}
