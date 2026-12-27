import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { EventComponent } from '../../components/event/event';

@Component({
  selector: 'app-event-page',
  standalone: true,
  imports: [EventComponent],
  template: `
    <div class="page-wrapper">
      @if (eventId) {
        <app-event [eventId]="eventId"></app-event>
      }
    </div>
  `,
  styles: [`.page-wrapper { max-width: 960px; width: 100%; margin: 1.5rem auto; padding: 0 1rem; }`],
})
export class EventPage implements OnInit {
  eventId?: number;

  constructor(private route: ActivatedRoute) {}

  ngOnInit() {
    this.route.params.subscribe(params => {
      this.eventId = params['id'] ? +params['id'] : undefined;
    });
  }
}
