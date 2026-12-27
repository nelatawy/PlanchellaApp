import { Component, Input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { LucideAngularModule, User } from 'lucide-angular';

@Component({
  selector: 'app-profile-pic',
  standalone: true,
  imports: [RouterLink, LucideAngularModule],
  templateUrl: './profile-pic.html',
  styleUrl: './profile-pic.css',
})
export class ProfilePic {
  readonly UserIcon = User;

  @Input() userId: number | undefined;
  @Input() hover_text: string = '';

  private _pic_href: string = '/profile_placeholder.png';
  private _href: string = '';

  @Input()
  set href(value: string) {
    if (value != '') this._href = value;
  }

  get href() {
    return this._href;
  }

  @Input()
  set pic_href(value: string) {
    if (value != '') this._pic_href = value;
  }

  get pic_href() {
    return this._pic_href;
  }

  get hasCustomPic(): boolean {
    return Boolean(this._pic_href && this._pic_href !== '/profile_placeholder.png');
  }
}
