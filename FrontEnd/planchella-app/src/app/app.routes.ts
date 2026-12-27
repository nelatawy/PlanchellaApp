import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthLayoutComponent } from './shared/layouts/auth-layout/auth-layout';
import { MainLayoutComponent } from './shared/layouts/main-layout/main-layout';
import { SignIn } from './features/auth/pages/sign-in/sign-in';
import { Registration } from './features/auth/pages/registration/registration';
import { VerificationCode } from './features/auth/pages/verification-code/verification-code';
import { ResetPassword } from './features/auth/pages/reset-password/reset-password';
import { SetEmail } from './features/auth/pages/set-email/set-email';
import { MainPage } from './features/community/pages/main-page/main-page';
import { CommunityBuilderPage } from './features/community/pages/community-builder-page/community-builder-page';
import { AccountPage } from './features/account/pages/account-page/account-page';
import { EventPage } from './features/event/pages/event-page/event-page';
import { EventBuilderPage } from './features/event/pages/event-builder-page/event-builder-page';
import { authGuard } from './features/auth/services/auth-guard';
import { signedGuard } from './features/auth/services/signed-guard';

export const routes: Routes = [
  { path: '', redirectTo: '/signin', pathMatch: 'full' },

  {
    path: '',
    component: AuthLayoutComponent,
    canActivate: [signedGuard],
    children: [
      { path: 'signin', component: SignIn },
      { path: 'register', component: Registration },
      { path: 'set-email', component: SetEmail },
      { path: 'verification-code', component: VerificationCode },
      { path: 'reset-password', component: ResetPassword },
    ],
  },

  {
    path: '',
    component: MainLayoutComponent,
    canActivate: [authGuard],
    children: [
      { path: 'main', component: MainPage },
      { path: 'main/:name', component: MainPage },
      { path: 'account-page', component: AccountPage },
      { path: 'account-page/:id', component: AccountPage },
      { path: 'event/:id', component: EventPage },
      { path: 'event-builder', component: EventBuilderPage },
      { path: 'community-builder', component: CommunityBuilderPage },
    ],
  },

  { path: '**', redirectTo: '/signin' },
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule],
})
export class AppRoutingModule {}
