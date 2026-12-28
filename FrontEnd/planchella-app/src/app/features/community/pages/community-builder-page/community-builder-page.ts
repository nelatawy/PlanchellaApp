import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { CommunityBuilder } from '../../components/community-builder/community-builder';

@Component({
  selector: 'app-community-builder-page',
  standalone: true,
  imports: [CommunityBuilder],
  template: `
    <div class="page-wrapper">
      <app-community-builder
        (cancel)="onDone()"
        (communityCreated)="onDone()">
      </app-community-builder>
    </div>
  `,
  styles: [`.page-wrapper { display: flex; justify-content: center; padding: 2rem; }`],
})
export class CommunityBuilderPage {
  constructor(private router: Router) {}

  onDone() {
    this.router.navigate(['/main']);
  }
}
