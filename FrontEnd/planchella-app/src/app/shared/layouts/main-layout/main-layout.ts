import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { TopBar } from '../../components/top-bar/top-bar';
import { SearchService } from '../../../features/search/services/search.service';
import { EventData } from '../../../features/event/models/event-data';
import { CommunityData } from '../../../features/community/models/community-data';

@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [RouterOutlet, TopBar],
  templateUrl: './main-layout.html',
  styleUrl: './main-layout.css',
})
export class MainLayoutComponent {
  constructor(private searchService: SearchService) {}

  onEventSearch(events: EventData[]) {
    this.searchService.emitEventResults(events);
  }

  onCommunitySearch(communities: CommunityData[]) {
    this.searchService.emitCommunityResults(communities);
  }
}
