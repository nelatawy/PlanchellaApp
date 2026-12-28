import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { LucideAngularModule, Users, Check } from 'lucide-angular';
import { CommunityData } from '../../models/community-data';
import { CommunityCardData } from '../../models/community-card';
import { TiltDirective } from '../../../../shared/directives/tilt';

@Component({
  selector: 'app-community-card',
  standalone: true,
  imports: [CommonModule, LucideAngularModule, TiltDirective],
  templateUrl: './community-card.html',
  styleUrl: './community-card.css',
})
export class CommunityCard {
  readonly UsersIcon = Users;
  readonly CheckIcon = Check;

  @Input() cardData?: CommunityCardData = undefined;
  @Input() currentlySelected: boolean = false;
  @Input() isMember: boolean = false;
  @Input() showMembershipActions: boolean = true;

  @Output('selection') selection_emitter = new EventEmitter<CommunityData>();
  @Output() join = new EventEmitter<number>();
  @Output() leave = new EventEmitter<number>();

  get isSelected(): boolean {
    return this.currentlySelected || Boolean(this.cardData?.currentlySelected);
  }

  emit_selection() {
    if (this.cardData?.communityData) {
      this.selection_emitter.emit(this.cardData.communityData);
    }
  }

  onJoin(event: Event) {
    event.stopPropagation();
    if (this.cardData?.communityData?.id) {
      this.join.emit(this.cardData.communityData.id);
    }
  }

  onLeave(event: Event) {
    event.stopPropagation();
    if (this.cardData?.communityData?.id) {
      this.leave.emit(this.cardData.communityData.id);
    }
  }
}
