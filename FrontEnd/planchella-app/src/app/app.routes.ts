import { Routes } from '@angular/router';
import { AuthLayoutComponent } from './shared/layouts/auth-layout/auth-layout';
import { MainLayoutComponent } from './shared/layouts/main-layout/main-layout';
import { authGuard } from './features/auth/services/auth-guard';
import { signedGuard } from './features/auth/services/signed-guard';

export const routes: Routes = [
  { path: '', redirectTo: '/signin', pathMatch: 'full' },

  {
    path: '',
    component: AuthLayoutComponent,
    canActivate: [signedGuard],
    children: [
      {
        path: 'signin',
        loadComponent: () =>
          import('./features/auth/pages/sign-in/sign-in').then((m) => m.SignIn),
      },
      {
        path: 'register',
        loadComponent: () =>
          import('./features/auth/pages/registration/registration').then((m) => m.Registration),
      },
      {
        path: 'set-email',
        loadComponent: () =>
          import('./features/auth/pages/set-email/set-email').then((m) => m.SetEmail),
      },
      {
        path: 'verification-code',
        loadComponent: () =>
          import('./features/auth/pages/verification-code/verification-code').then(
            (m) => m.VerificationCode
          ),
      },
      {
        path: 'reset-password',
        loadComponent: () =>
          import('./features/auth/pages/reset-password/reset-password').then((m) => m.ResetPassword),
      },
    ],
  },

  {
    path: '',
    component: MainLayoutComponent,
    canActivate: [authGuard],
    children: [
      {
        path: 'main',
        loadComponent: () =>
          import('./features/community/pages/main-page/main-page').then((m) => m.MainPage),
      },
      {
        path: 'main/:name',
        loadComponent: () =>
          import('./features/community/pages/main-page/main-page').then((m) => m.MainPage),
      },
      {
        path: 'account-page',
        loadComponent: () =>
          import('./features/account/pages/account-page/account-page').then((m) => m.AccountPage),
      },
      {
        path: 'account-page/:id',
        loadComponent: () =>
          import('./features/account/pages/account-page/account-page').then((m) => m.AccountPage),
      },
      {
        path: 'event/:id',
        loadComponent: () =>
          import('./features/event/pages/event-page/event-page').then((m) => m.EventPage),
      },
      {
        path: 'event-builder',
        loadComponent: () =>
          import('./features/event/pages/event-builder-page/event-builder-page').then(
            (m) => m.EventBuilderPage
          ),
      },
      {
        path: 'community-builder',
        loadComponent: () =>
          import('./features/community/pages/community-builder-page/community-builder-page').then(
            (m) => m.CommunityBuilderPage
          ),
      },
    ],
  },

  { path: '**', redirectTo: '/signin' },
];
