import { RouterModule, Routes } from '@angular/router';
import { SignIn } from './features/auth/components/sign-in/sign-in';
import { Registration } from './features/auth/components/registration/registration';
import { Component, NgModule } from '@angular/core';
import { MainPage } from './features/community/components/main-page/main-page';
import { VerificationCode } from './features/auth/components/verification-code/verification-code';
import { ResetPassword } from './features/auth/components/reset-password/reset-password';
import { SetEmail } from './features/auth/components/set-email/set-email';
import { AccountPage } from './features/account/components/account-page/account-page';
import { EventBuilder } from './features/event/components/event-builder/event-builder';
import { EventComponent } from './features/event/components/event/event';
import { CommunityBuilder } from './features/community/components/community-builder/community-builder';
import { authGuard } from './features/auth/services/auth-guard';
import { signedGuard } from './features/auth/services/signed-guard';

export const routes: Routes = [
  { path: '', redirectTo: '/signin', pathMatch: 'full' }, // default route


  {
    path: 'signin',
    component: SignIn,
    canActivate: [signedGuard]
  },
  {
    path: 'register'
    , component: Registration
    , canActivate: [signedGuard]
  },
  {
    path: 'set-email',
    component: SetEmail,
    canActivate: [signedGuard]
  },
  {
    path: 'main',
    component: MainPage,
    canActivate: [authGuard]
  },
  {
    path: 'main/:name',
    component: MainPage,
    canActivate: [authGuard]
  },
  {
    path: 'verification-code',
    component: VerificationCode,
    canActivate: [signedGuard]
  },
  {
    path: 'reset-password',
    component: ResetPassword,
    canActivate: [signedGuard]
  },
  {
    path: 'event-builder',
    component: EventBuilder,
    canActivate: [authGuard]
  },
  {
    path: 'account-page',
    component: AccountPage,
    canActivate: [authGuard]
  },
  {
    path: 'account-page/:id',
    component: AccountPage,
    canActivate: [authGuard]
  },
  {
    path: 'event/:id',
    component: EventComponent,
    canActivate: [authGuard]
  },
  {
    path: 'community-builder',
    component: CommunityBuilder,
    canActivate: [authGuard]
  },
  { path: '**', redirectTo: '/signin' } // fallback
];
@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})


export class AppRoutingModule {

}
