import { Component, EventEmitter, Output } from '@angular/core';
import { LucideAngularModule, Plus } from 'lucide-angular';

@Component({
  selector: 'app-new-event-button',
  standalone: true,
  imports: [LucideAngularModule],
  templateUrl: './new-event-button.html',
  styleUrl: './new-event-button.css',
})
export class NewEventButton {
  readonly PlusIcon = Plus;

  @Output() create = new EventEmitter<void>();

  onCreate() {
    this.create.emit();
  }
}
