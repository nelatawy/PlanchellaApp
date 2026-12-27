import { Component } from '@angular/core';
import { ProfilePic } from '../profile-pic/profile-pic';
import { SidebarService } from '../../services/sidebar.service';

@Component({
  selector: 'top-bar',
  templateUrl: './top-bar.html',
  imports: [ProfilePic],
  styleUrl: './top-bar.css',
  standalone: true,
})
export class TopBar {
  constructor(private sidebarService: SidebarService) {}

  toggleSidebar() {
    this.sidebarService.toggle();
  }
}
