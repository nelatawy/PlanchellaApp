import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { LucideAngularModule, Menu } from 'lucide-angular';
import { ProfilePic } from '../profile-pic/profile-pic';
import { SidebarService } from '../../services/sidebar.service';

@Component({
  selector: 'top-bar',
  templateUrl: './top-bar.html',
  imports: [ProfilePic, RouterLink, LucideAngularModule],
  styleUrl: './top-bar.css',
  standalone: true,
})
export class TopBar {
  readonly MenuIcon = Menu;

  constructor(private sidebarService: SidebarService) {}

  toggleSidebar() {
    this.sidebarService.toggle();
  }
}
