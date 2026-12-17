import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';

/**
 * Normalise les erreurs HTTP en messages francais compréhensibles.
 * La couche UI affiche ensuite `error.message` dans une notification.
 */
export const httpErrorInterceptor: HttpInterceptorFn = (request, next) =>
  next(request).pipe(
    catchError((error: HttpErrorResponse) => {
      let message: string;

      if (error.status === 0) {
        message =
          'Serveur inaccessible. Verifiez que agent-client est demarre sur le port 8081.';
      } else if (error.status === 404) {
        message = 'Ressource introuvable (404) : cet endpoint n existe pas cote backend.';
      } else if (error.status === 405) {
        message = 'Methode HTTP non autorisee (405) sur cet endpoint.';
      } else if (error.status >= 500) {
        message = `Erreur interne du serveur (${error.status}). Reessayez plus tard.`;
      } else {
        message = `Erreur HTTP ${error.status}. ${error.statusText ?? ''}`.trim();
      }

      console.error('[HTTP]', request.method, request.urlWithParams, error);
      return throwError(() => new Error(message));
    }),
  );
