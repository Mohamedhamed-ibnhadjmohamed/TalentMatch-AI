import { Routes } from '@angular/router';
import { MainLayout } from './layouts/main-layout/main-layout';
import { Dashboard } from './features/dashboard/dashboard';
import { Chat } from './features/chat/chat';
import { Candidats } from './features/candidats/candidats';
import { Offres } from './features/offres/offres';
import { Candidatures } from './features/candidatures/candidatures';

export const routes: Routes = [
  {
    path: '',
    component: MainLayout,
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
      { path: 'dashboard', title: 'Tableau de bord — TalentMatch AI', component: Dashboard },
      { path: 'chat', title: 'Assistant IA — TalentMatch AI', component: Chat },
      { path: 'candidats', title: 'Candidats — TalentMatch AI', component: Candidats },
      { path: 'offres', title: 'Offres — TalentMatch AI', component: Offres },
      { path: 'candidatures', title: 'Candidatures — TalentMatch AI', component: Candidatures },
    ],
  },
  { path: '**', redirectTo: 'dashboard' },
];
