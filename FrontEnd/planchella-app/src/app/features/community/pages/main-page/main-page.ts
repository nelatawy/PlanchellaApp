import { Component, ElementRef, ViewChild, OnInit, OnDestroy } from '@angular/core';
import { Subscription } from 'rxjs';
import { Billboard } from '../../components/billboard/billboard';
import { SidebarService } from '../../../../shared/services/sidebar.service';
import { CommunitySelector } from '../../components/community-selector/community-selector';
import { EventBuilder } from '../../../event/components/event-builder/event-builder';
import { CommunityData } from '../../models/community-data';
import { CommunityBuilder } from '../../components/community-builder/community-builder';
import { EventDetailsDialog } from '../../../event/components/event-details-dialog/event-details-dialog';
import { ToastService } from '../../../../shared/services/toast.service';
import { ActivatedRoute, Router } from '@angular/router';
import { CommunityDataService } from '../../services/community-data-service';
import { NewEventButton } from '../../components/new-event-button/new-event-button';

@Component({
  selector: 'app-main-page',
  standalone: true,
  imports: [CommunitySelector, Billboard, EventBuilder, CommunityBuilder, EventDetailsDialog, NewEventButton],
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

  private sidebarSub = new Subscription();

  constructor(
    private sidebarService: SidebarService,
    private toastService: ToastService,
    private route: ActivatedRoute,
    private router: Router,
    private communityDataService: CommunityDataService
  ) {
    this.sidebarSub.add(
      this.sidebarService.open$.subscribe((isOpen: boolean) => {
        this.isOpen = isOpen;
      })
    );
  }

  ngOnDestroy() {
    this.sidebarSub.unsubscribe();
  }

  ngOnInit() {
    this.route.paramMap.subscribe(async params => {
      const name = params.get('name');
      if (name) {
        try {
          const community = await this.communityDataService.getCommunityByName(name);
          if (community) {
            this.communityData = community;
          }
        } catch (error) {
          console.error('Error selecting community from route param:', error);
        }
        return;
      }

      const communityId = this.route.snapshot.queryParamMap.get('communityId');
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
    this.router.navigate(['/main', event.name]);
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
}
