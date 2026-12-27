import { Component, ElementRef, HostListener, Input, signal } from '@angular/core';
import { Router } from '@angular/router';
import { LucideAngularModule, Users, CalendarDays } from 'lucide-angular';
import { SearchBarComponent } from '../../../../shared/components/search-bar/search-bar';
import { SearchService } from '../../../../shared/services/search.service';
import { CommunityData } from '../../../community/models/community-data';
import { EventData } from '../../../event/models/event-data';

@Component({
  selector: 'app-top-search',
  standalone: true,
  imports: [LucideAngularModule, SearchBarComponent],
  templateUrl: './top-search.html',
  styleUrl: './top-search.css',
})
export class TopSearch {
  /** When set, search only returns events from this community. */
  @Input() communityId?: number;

  readonly UsersIcon = Users;
  readonly CalendarDaysIcon = CalendarDays;

  readonly query = signal('');
  readonly communities = signal<CommunityData[]>([]);
  readonly events = signal<EventData[]>([]);
  readonly isOpen = signal(false);
  readonly isSearching = signal(false);

  private searchTimer?: ReturnType<typeof setTimeout>;
  private searchSeq = 0;

  constructor(
    private searchService: SearchService,
    private router: Router,
    private host: ElementRef<HTMLElement>,
  ) {}

  onSearchInput(value: string) {
    this.query.set(value);
    clearTimeout(this.searchTimer);

    const q = value.trim();
    if (q.length < 2) {
      this.isOpen.set(false);
      this.communities.set([]);
      this.events.set([]);
      return;
    }

    this.searchTimer = setTimeout(() => this.runSearch(q), 250);
  }

  onSearchSubmit(value: string) {
    const q = value.trim();
    if (q.length >= 2) this.runSearch(q);
  }

  close() {
    this.isOpen.set(false);
  }

  openEvent(id?: number) {
    this.close();
    if (id) this.router.navigate(['/event', id]);
  }

  openCommunity(community: CommunityData) {
    this.close();
    this.router.navigate(['/main', community.name]);
  }

  get placeholderText(): string {
    return this.communityId ? 'Search in this community…' : 'Search…';
  }

  private async runSearch(q: string) {
    const seq = ++this.searchSeq;
    this.isSearching.set(true);
    this.isOpen.set(true);

    if (this.communityId) {
      const communityId = this.communityId;
      const events = (await this.searchService.searchEvents(q, 20).catch(() => [] as EventData[])) ?? [];
      if (seq !== this.searchSeq) return;
      this.communities.set([]);
      this.events.set(events.filter((e) => e.communityId === communityId));
      this.isSearching.set(false);
      return;
    }

    const [communities, events] = await Promise.all([
      this.searchService.searchCommunities(q, 5).catch(() => [] as CommunityData[]),
      this.searchService.searchEvents(q, 5).catch(() => [] as EventData[]),
    ]);

    if (seq !== this.searchSeq) return;
    this.communities.set(communities ?? []);
    this.events.set(events ?? []);
    this.isSearching.set(false);
  }

  @HostListener('document:mousedown', ['$event'])
  onDocumentMouseDown(event: MouseEvent) {
    if (this.isOpen() && !this.host.nativeElement.contains(event.target as Node)) {
      this.close();
    }
  }

  @HostListener('document:keydown.escape')
  onEscape() {
    if (this.isOpen()) this.close();
  }
}
