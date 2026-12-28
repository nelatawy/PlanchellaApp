import { Component, EventEmitter, HostListener, Input, Output } from '@angular/core';
import { EventComponent } from '../event/event';

@Component({
  selector: 'app-event-details-dialog',
  standalone: true,
  imports: [EventComponent],
  templateUrl: './event-details-dialog.html',
  styleUrl: './event-details-dialog.css',
})
export class EventDetailsDialog {
  @Input() eventId?: number;
  @Input() isOpen = false;

  @Output() closed = new EventEmitter<void>();

  onBackdropClick() {
    this.closed.emit();
  }

  @HostListener('document:keydown.escape')
  onEscape() {
    if (this.isOpen) this.closed.emit();
  }
}
