import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

/**
 * Unique service d'appel a l'agent : `GET /chat`.
 * Le backend retourne une chaine brute (text/plain), d'ou `responseType: 'text'`.
 * Les serveurs MCP ne sont jamais appeles directement.
 */
@Injectable({ providedIn: 'root' })
export class ChatService {
  private readonly http = inject(HttpClient);

  send(request: string, conversationId: string): Observable<string> {
    const params = new HttpParams()
      .set('request', request)
      .set('conversationId', conversationId);

    return this.http.get(`${environment.apiBaseUrl}${environment.chatPath}`, {
      params,
      responseType: 'text',
    });
  }
}
