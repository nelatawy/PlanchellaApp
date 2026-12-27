import { Component, EventEmitter, Input, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { LucideAngularModule, Search } from 'lucide-angular';

@Component({
  selector: 'app-search-bar',
  standalone: true,
  imports: [FormsModule, LucideAngularModule],
  template: `
    <div class="search-bar">
      <input
        class="search-bar-input"
        type="text"
        [placeholder]="placeholder"
        [ngModel]="value"
        (ngModelChange)="onValueChange($event)"
        (keyup.enter)="onSubmit()"
      />
      <button
        type="button"
        class="search-bar-btn"
        (click)="onSubmit()"
        aria-label="Search">
        <lucide-icon [img]="SearchIcon" [size]="16"></lucide-icon>
      </button>
    </div>
  `,
  styles: [
    `
      .search-bar {
        display: flex;
        align-items: center;
        width: 100%;
        background-color: var(--bg-input);
        border: 1px solid var(--border-subtle);
        border-radius: var(--radius-sm);
        overflow: hidden;
        transition: border-color 140ms var(--ease-snappy);
      }
      .search-bar:focus-within {
        border-color: var(--accent-primary);
      }
      .search-bar-input {
        flex: 1;
        min-width: 0;
        padding: var(--space-2) var(--space-3);
        background: transparent;
        border: none;
        color: var(--text-primary);
        font-family: var(--font-main), sans-serif;
        font-size: var(--text-body-size);
      }
      .search-bar-input::placeholder {
        color: var(--text-muted);
      }
      .search-bar-input:focus {
        outline: none;
      }
      .search-bar-btn {
        display: inline-flex;
        align-items: center;
        justify-content: center;
        width: 36px;
        height: 36px;
        padding: 0;
        background: transparent;
        border: none;
        color: var(--text-secondary);
        cursor: pointer;
        transition: color 140ms var(--ease-snappy), transform 100ms var(--ease-snappy);
      }
      .search-bar-btn:hover {
        color: var(--accent-primary);
      }
      .search-bar-btn:active {
        transform: scale(var(--press-scale));
      }
    `,
  ],
})
export class SearchBarComponent {
  readonly SearchIcon = Search;

  @Input() placeholder = 'Search...';
  @Input() value = '';
  @Output() valueChange = new EventEmitter<string>();
  @Output() searchSubmit = new EventEmitter<string>();

  onValueChange(val: string): void {
    this.value = val;
    this.valueChange.emit(val);
  }

  onSubmit(): void {
    this.searchSubmit.emit(this.value);
  }
}
