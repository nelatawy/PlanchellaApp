import { Component, DestroyRef, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Location } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { LucideAngularModule, Users, ArrowLeft } from 'lucide-angular';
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
  readonly UsersIcon = Users;
  readonly ArrowLeftIcon = ArrowLeft;

  readonly isSidebarOpen = signal(false);

  constructor(
    private sidebarService: SidebarService,
    private router: Router,
    private location: Location,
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
}
