import { Component, ElementRef, ViewChild, OnInit, OnDestroy } from '@angular/core';
import { Subscription } from 'rxjs';
import { Billboard } from '../../components/billboard/billboard';
import { SidebarService } from '../../services/sidebar.service';
import { CommunitySelector } from '../../components/community-selector/community-selector';
import { EventBuilder } from '../../../event/components/event-builder/event-builder';
import { CommunityData } from '../../models/community-data';
import { CommunityBuilder } from '../../components/community-builder/community-builder';
import { EventComponent } from '../../../event/components/event/event';
import { EventData } from '../../../event/models/event-data';
import { ToastService } from '../../../../shared/services/toast.service';
import { ActivatedRoute } from '@angular/router';
import { CommunityDataService } from '../../services/community-data-service';
import { SearchService } from '../../../search/services/search.service';

@Component({
  selector: 'app-main-page',
  standalone: true,
  imports: [CommunitySelector, Billboard, EventBuilder, CommunityBuilder, EventComponent],
  templateUrl: './main-page.html',
  styleUrl: './main-page.css'
})
export class MainPage implements OnInit, OnDestroy {
  @ViewChild("builder", { read: ElementRef }) eventBuilderElement!: ElementRef;
  @ViewChild("overlay") overlay!: ElementRef;

  @ViewChild("communityBuilder", { read: ElementRef }) communityBuilder!: ElementRef;
  @ViewChild("communityOverlay") communityOverlay!: ElementRef;

  @ViewChild(CommunitySelector) communitySelector!: CommunitySelector;
  @ViewChild(Billboard) billboard!: Billboard;

  isOpen = false;

  communityData: CommunityData | undefined = undefined;
  selectedEventId: number | undefined = undefined;
  isEventDetailsOpen = false;

  private searchSubs = new Subscription();

  constructor(
    private sidebarService: SidebarService,
    private toastService: ToastService,
    private route: ActivatedRoute,
    private communityDataService: CommunityDataService,
    private searchService: SearchService
  ) {
    this.searchSubs.add(
      this.sidebarService.open$.subscribe((isOpen: boolean) => {
        this.isOpen = isOpen;
      })
    );
    this.searchSubs.add(
      this.searchService.eventResults$.subscribe(events => this.onEventSearch(events))
    );
    this.searchSubs.add(
      this.searchService.communityResults$.subscribe(communities => this.onCommunitySearch(communities))
    );
  }

  ngOnDestroy() {
    this.searchSubs.unsubscribe();
  }

  ngOnInit() {
    this.route.queryParams.subscribe(async params => {
      const communityId = params['communityId'];
      if (communityId) {
        try {
          const community = await this.communityDataService.getCommunity(Number(communityId));
          if (community) {
            this.communityData = community;
          }
        } catch (error) {
          console.error('Error selecting community from query param:', error);
        }
      }
    });
  }

  show_creation_page() {
    if (!this.communityData || !this.communityData.id) {
      this.toastService.warning("Please select a community first");
      return;
    }
    this.overlay.nativeElement.style.opacity = "1";
    this.overlay.nativeElement.style.zIndex = "1000";
    this.eventBuilderElement.nativeElement.style.transform = "translateY(0)";
  }

  hide_creation_page() {
    this.overlay.nativeElement.style.opacity = "0";
    this.overlay.nativeElement.style.zIndex = "-1";
    this.eventBuilderElement.nativeElement.style.transform = "translateY(100vh)";
  }

  onBuilderClick(event: MouseEvent) {
    event.stopPropagation();
  }

  select_community(event: CommunityData) {
    this.communityData = event;
    this.sidebarService.toggle();
  }

  show_community_builder() {
    this.communityOverlay.nativeElement.style.opacity = "1";
    this.communityOverlay.nativeElement.style.zIndex = "1000";
  }

  hide_community_builder() {
    this.communityOverlay.nativeElement.style.opacity = "0";
    this.communityOverlay.nativeElement.style.zIndex = "-1";
  }

  onCommunityCreated() {
    this.hide_community_builder();
    this.communitySelector.refreshList();
  }

  onEventCreated() {
    if (this.billboard) {
      this.billboard.refreshList();
    }
  }

  show_event_details(id: number) {
    this.selectedEventId = id;
    this.isEventDetailsOpen = true;
  }

  hide_event_details() {
    if (this.selectedEventId && this.billboard) {
      this.billboard.refreshEvent(this.selectedEventId);
    }
    this.isEventDetailsOpen = false;
    this.selectedEventId = undefined;
  }

  async onEventSearch(events: EventData[]) {
    console.log('Received event search results:', events);
    if (this.billboard) {
      await this.billboard.loadSearchResults(events);
    }
  }

  onCommunitySearch(communities: CommunityData[]) {
    console.log('Received community search results:', communities);
    if (this.communitySelector) {
      this.communitySelector.loadSearchResults(communities);
    }
  }
}
