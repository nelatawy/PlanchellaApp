import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { LucideAngularModule, ArrowLeft, AlertCircle } from 'lucide-angular';
import { EventComponent } from '../../components/event/event';
import { EventDataService } from '../../services/event-data-service';
import { UserDataService } from '../../../account/services/user-data-service';
import { EventDisplayData } from '../../models/event-display-data';

@Component({
  selector: 'app-event-page',
  standalone: true,
  imports: [EventComponent, RouterLink, LucideAngularModule],
  template: `
    <div class="event-page-shell">
      <div class="event-page-nav">
        <a class="back-link" routerLink="/main">
          <lucide-icon [img]="ArrowLeftIcon" [size]="16"></lucide-icon>
          <span>Back to Feed</span>
        </a>
      </div>

      @if (loading) {
        <div class="event-page-state">Loading event...</div>
      } @else if (error) {
        <div class="event-page-state event-page-state--error" role="alert">
          <lucide-icon [img]="AlertCircleIcon" [size]="18"></lucide-icon>
          <span>{{ error }}</span>
        </div>
      } @else if (displayData) {
        <app-event [displayData]="displayData"></app-event>
      }
    </div>
  `,
  styles: [
    `
      .event-page-shell {
        width: min(100%, 960px);
        margin: 0 auto;
        padding: var(--space-6) var(--space-4);
        display: flex;
        flex-direction: column;
        gap: var(--space-4);
      }
      .event-page-nav {
        display: flex;
        align-items: center;
      }
      .back-link {
        display: inline-flex;
        align-items: center;
        gap: var(--space-2);
        padding: var(--space-2) var(--space-3);
        background-color: var(--bg-surface);
        border: 1px solid var(--border-subtle);
        border-radius: var(--radius-sm);
        color: var(--text-secondary);
        text-decoration: none;
        font-family: var(--font-display), sans-serif;
        font-size: var(--text-label-size);
        font-weight: 600;
        transition: border-color 140ms var(--ease-snappy), color 140ms var(--ease-snappy);
      }
      .back-link:hover {
        border-color: var(--accent-primary);
        color: var(--accent-primary);
      }
      .event-page-state {
        padding: var(--space-8);
        background-color: var(--bg-surface);
        border: 1px solid var(--border-subtle);
        border-radius: var(--radius-md);
        color: var(--text-secondary);
        text-align: center;
      }
      .event-page-state--error {
        display: flex;
        align-items: center;
        justify-content: center;
        gap: var(--space-2);
        background-color: var(--error-bg);
        border-color: var(--error-border);
        color: var(--error-text);
      }
    `,
  ],
})
export class EventPage implements OnInit {
  readonly ArrowLeftIcon = ArrowLeft;
  readonly AlertCircleIcon = AlertCircle;

  displayData?: EventDisplayData;
  loading = true;
  error = '';

  constructor(
    private route: ActivatedRoute,
    private eventDataService: EventDataService,
    private userDataService: UserDataService
  ) {}

  ngOnInit() {
    this.route.params.subscribe(async (params) => {
      const id = params['id'] ? +params['id'] : undefined;
      if (!id) {
        this.error = 'Invalid event ID';
        this.loading = false;
        return;
      }
      await this.loadEvent(id);
    });
  }

  private async loadEvent(id: number) {
    this.loading = true;
    this.error = '';
    try {
      const event = await this.eventDataService.getEvent(id);
      if (!event) {
        this.error = 'Event not found';
        return;
      }
      const author = await firstValueFrom(this.userDataService.getUserById(event.authorId));
      this.displayData = { event, author };
    } catch {
      this.error = 'Failed to load event';
    } finally {
      this.loading = false;
    }
  }
}
