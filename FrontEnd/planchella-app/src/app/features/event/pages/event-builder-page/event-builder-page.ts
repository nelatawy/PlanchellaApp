import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { EventBuilder } from '../../components/event-builder/event-builder';

@Component({
  selector: 'app-event-builder-page',
  standalone: true,
  imports: [EventBuilder],
  template: `
    <div class="page-wrapper">
      <app-event-builder
        (close)="onDone()"
        (eventCreated)="onDone()">
      </app-event-builder>
    </div>
  `,
  styles: [`
    .page-wrapper { display: flex; justify-content: center; padding: var(--space-6); }
    @media (max-width: 600px) { .page-wrapper { padding: var(--space-4); } }
  `],
})
export class EventBuilderPage {
  constructor(private router: Router) {}

  onDone() {
    this.router.navigate(['/main']);
  }
}
