import { Component, DestroyRef, ElementRef, HostListener, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Location } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { LucideAngularModule, Users, ArrowLeft, CalendarDays } from 'lucide-angular';
import { ProfilePic } from '../profile-pic/profile-pic';
import { SearchBarComponent } from '../search-bar/search-bar';
import { SidebarService } from '../../services/sidebar.service';
import { SearchService } from '../../services/search.service';
import { CommunityData } from '../../../features/community/models/community-data';
import { EventData } from '../../../features/event/models/event-data';

@Component({
  selector: 'top-bar',
  templateUrl: './top-bar.html',
  imports: [ProfilePic, RouterLink, LucideAngularModule, SearchBarComponent],
  styleUrl: './top-bar.css',
  standalone: true,
})
export class TopBar {
  readonly UsersIcon = Users;
  readonly ArrowLeftIcon = ArrowLeft;
  readonly CalendarDaysIcon = CalendarDays;

  readonly isSidebarOpen = signal(false);
  readonly searchQuery = signal('');
  readonly searchCommunities = signal<CommunityData[]>([]);
  readonly searchEvents = signal<EventData[]>([]);
  readonly isSearchOpen = signal(false);
  readonly isSearching = signal(false);

  private searchTimer?: ReturnType<typeof setTimeout>;
  private searchSeq = 0;

  constructor(
    private sidebarService: SidebarService,
    private router: Router,
    private location: Location,
    private searchService: SearchService,
    private host: ElementRef<HTMLElement>,
    destroyRef: DestroyRef,
  ) {
    this.sidebarService.open$
      .pipe(takeUntilDestroyed(destroyRef))
      .subscribe((open) => this.isSidebarOpen.set(open));
  }

  get isMainPage(): boolean {
    return this.router.url.startsWith('/main');
  }

  toggleSidebar() {
    this.sidebarService.toggle();
  }

  goBack() {
    this.location.back();
  }

  onSearchInput(query: string) {
    this.searchQuery.set(query);
    clearTimeout(this.searchTimer);

    const q = query.trim();
    if (q.length < 2) {
      this.isSearchOpen.set(false);
      this.searchCommunities.set([]);
      this.searchEvents.set([]);
      return;
    }

    this.searchTimer = setTimeout(() => this.runSearch(q), 250);
  }

  onSearchSubmit(query: string) {
    const q = query.trim();
    if (q.length >= 2) this.runSearch(q);
  }

  closeSearch() {
    this.isSearchOpen.set(false);
  }

  openEvent(id?: number) {
    this.closeSearch();
    if (id) this.router.navigate(['/event', id]);
  }

  openCommunity(id?: number) {
    this.closeSearch();
    if (id) this.router.navigate(['/main'], { queryParams: { communityId: id } });
  }

  private async runSearch(q: string) {
    const seq = ++this.searchSeq;
    this.isSearching.set(true);
    this.isSearchOpen.set(true);

    const [communities, events] = await Promise.all([
      this.searchService.searchCommunities(q, 5).catch(() => [] as CommunityData[]),
      this.searchService.searchEvents(q, 5).catch(() => [] as EventData[]),
    ]);

    if (seq !== this.searchSeq) return;
    this.searchCommunities.set(communities ?? []);
    this.searchEvents.set(events ?? []);
    this.isSearching.set(false);
  }

  @HostListener('document:mousedown', ['$event'])
  onDocumentMouseDown(event: MouseEvent) {
    if (this.isSearchOpen() && !this.host.nativeElement.contains(event.target as Node)) {
      this.closeSearch();
    }
  }

  @HostListener('document:keydown.escape')
  onEscape() {
    if (this.isSearchOpen()) this.closeSearch();
  }
}
