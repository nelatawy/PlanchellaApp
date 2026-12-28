import { Component, inject, Input } from '@angular/core';
import { LucideAngularModule, GraduationCap, MapPin, Mail, LogOut, User as UserGlyph } from 'lucide-angular';
import { User } from '../../models/user';
import { Router } from '@angular/router';

@Component({
  selector: 'app-left-side',
  imports: [
    LucideAngularModule
  ],
  templateUrl: './left-side.html',
  styleUrl: './left-side.css',
})
export class LeftSide {
  readonly GraduationCapIcon = GraduationCap;
  readonly MapPinIcon = MapPin;
  readonly MailIcon = Mail;
  readonly LogOutIcon = LogOut;
  readonly UserIcon = UserGlyph;
  @Input()
  user: User | undefined;

  private router = inject(Router);

  logout() {
    // Clear session/token and redirect to login page
    console.log('Logout clicked');
    this.router.navigate(['/signin']);
    //clear localStorage
    localStorage.clear();
  }
}
