import { Component, ElementRef, forwardRef, HostListener, Input } from '@angular/core';
import { ControlValueAccessor, FormsModule, NG_VALUE_ACCESSOR } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { LucideAngularModule, CalendarDays, ChevronLeft, ChevronRight } from 'lucide-angular';

interface CalendarCell {
  iso: string;
  day: number;
  inMonth: boolean;
  isToday: boolean;
  isSelected: boolean;
}

/**
 * Date-time picker with a system-styled calendar popup.
 * Value format matches <input type="datetime-local">: '' or 'YYYY-MM-DDTHH:mm'.
 * Works with both reactive forms (formControlName) and template-driven [(ngModel)].
 */
@Component({
  selector: 'app-datetime-picker',
  standalone: true,
  imports: [CommonModule, FormsModule, LucideAngularModule],
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => DatetimePickerComponent),
      multi: true,
    },
  ],
  template: `
    @if (label) {
      <label [attr.for]="inputId" class="auth-label">{{ label }}</label>
    }
    <div class="dp-wrap">
      <button
        type="button"
        [id]="inputId"
        class="auth-input dp-trigger"
        [disabled]="disabled"
        [attr.aria-expanded]="isOpen"
        [attr.aria-required]="required || null"
        (click)="togglePanel()">
        <span [class.dp-placeholder]="!value">{{ value ? displayValue : placeholder }}</span>
        <lucide-icon [img]="CalendarIcon" [size]="16" class="dp-trigger-icon"></lucide-icon>
      </button>

      @if (isOpen) {
      <div class="dp-panel" role="dialog" aria-label="Choose date and time">
        <div class="dp-header">
          <button type="button" class="dp-nav-btn" (click)="changeMonth(-1)" aria-label="Previous month">
            <lucide-icon [img]="ChevronLeftIcon" [size]="16"></lucide-icon>
          </button>
          <span class="dp-month">{{ monthName }} {{ viewYear }}</span>
          <button type="button" class="dp-nav-btn" (click)="changeMonth(1)" aria-label="Next month">
            <lucide-icon [img]="ChevronRightIcon" [size]="16"></lucide-icon>
          </button>
        </div>

        <div class="dp-weekdays">
          @for (day of weekDays; track day) {
            <span>{{ day }}</span>
          }
        </div>

        <div class="dp-grid">
          @for (cell of cells; track cell.iso) {
            <button
              type="button"
              class="dp-day"
              [class.outside]="!cell.inMonth"
              [class.today]="cell.isToday"
              [class.selected]="cell.isSelected"
              (click)="pickDay(cell)">{{ cell.day }}</button>
          }
        </div>

        <div class="dp-footer">
          <input
            type="time"
            class="auth-input dp-time"
            [ngModel]="timeValue"
            (ngModelChange)="onTimeChange($event)"
            aria-label="Time">
          <span class="dp-footer-actions">
            @if (value) {
              <button type="button" class="dp-clear-btn" (click)="clear()">Clear</button>
            }
            <button type="button" class="dp-done-btn" (click)="close()">Done</button>
          </span>
        </div>
      </div>
      }
    </div>
  `,
  styles: [
    `
      :host {
        display: flex;
        flex-direction: column;
        width: 100%;
      }
      .dp-wrap {
        position: relative;
      }
      .dp-trigger {
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: var(--space-2);
        padding-left: var(--space-3);
        text-align: left;
        cursor: pointer;
        font-family: inherit;
      }
      .dp-trigger:disabled {
        opacity: 0.6;
        cursor: not-allowed;
      }
      .dp-placeholder {
        color: var(--text-muted);
      }
      .dp-trigger-icon {
        display: inline-flex;
        flex-shrink: 0;
        color: var(--text-muted);
      }
      .dp-panel {
        position: absolute;
        top: calc(100% + var(--space-2));
        left: 0;
        z-index: 50;
        width: min(300px, 90vw);
        padding: var(--space-4);
        background: var(--bg-elevated);
        border: 1px solid var(--border-subtle);
        border-radius: var(--radius-md);
        box-shadow: var(--surface-shadow);
        animation: dp-in 140ms var(--ease-snappy);
      }
      @keyframes dp-in {
        from {
          opacity: 0;
          transform: translateY(-4px);
        }
        to {
          opacity: 1;
          transform: translateY(0);
        }
      }
      .dp-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        margin-bottom: var(--space-3);
      }
      .dp-month {
        font-family: var(--font-display), sans-serif;
        font-size: var(--text-body-size);
        font-weight: 700;
        color: var(--text-primary);
      }
      .dp-nav-btn {
        display: inline-flex;
        align-items: center;
        justify-content: center;
        width: 28px;
        height: 28px;
        background: transparent;
        border: 1px solid var(--border-subtle);
        border-radius: var(--radius-sm);
        color: var(--text-secondary);
        cursor: pointer;
        transition:
          border-color 140ms var(--ease-snappy),
          color 140ms var(--ease-snappy),
          transform 100ms var(--ease-snappy);
      }
      .dp-nav-btn:hover {
        border-color: var(--accent-primary);
        color: var(--accent-primary);
      }
      .dp-nav-btn:active {
        transform: scale(var(--press-scale));
      }
      .dp-weekdays {
        display: grid;
        grid-template-columns: repeat(7, 1fr);
        margin-bottom: var(--space-1);
        font-size: var(--text-label-size);
        font-weight: 700;
        text-align: center;
        color: var(--text-muted);
        text-transform: uppercase;
      }
      .dp-grid {
        display: grid;
        grid-template-columns: repeat(7, 1fr);
        gap: var(--space-1);
      }
      .dp-day {
        padding: var(--space-2) 0;
        background: transparent;
        border: 1px solid transparent;
        border-radius: var(--radius-sm);
        font-family: var(--font-main), sans-serif;
        font-size: var(--text-label-size);
        color: var(--text-primary);
        cursor: pointer;
        transition:
          background-color 140ms var(--ease-snappy),
          color 140ms var(--ease-snappy),
          transform 100ms var(--ease-snappy);
      }
      .dp-day:hover {
        background: var(--bg-input);
      }
      .dp-day:active {
        transform: scale(var(--press-scale));
      }
      .dp-day.outside {
        color: var(--text-muted);
      }
      .dp-day.today {
        border-color: var(--accent-primary);
        color: var(--accent-primary);
        font-weight: 700;
      }
      .dp-day.selected {
        background: var(--accent-primary);
        border-color: var(--accent-primary);
        color: var(--accent-ink);
        font-weight: 700;
      }
      .dp-footer {
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: var(--space-3);
        margin-top: var(--space-4);
        padding-top: var(--space-3);
        border-top: 1px solid var(--border-subtle);
      }
      .dp-time {
        width: 118px;
        padding: var(--space-2) var(--space-3);
        color-scheme: dark;
      }
      .dp-footer-actions {
        display: inline-flex;
        gap: var(--space-2);
      }
      .dp-clear-btn,
      .dp-done-btn {
        padding: var(--space-2) var(--space-3);
        border-radius: var(--radius-sm);
        font-family: var(--font-display), sans-serif;
        font-size: var(--text-label-size);
        font-weight: 700;
        letter-spacing: 0.04em;
        text-transform: uppercase;
        cursor: pointer;
        transition:
          background-color 140ms var(--ease-snappy),
          border-color 140ms var(--ease-snappy),
          color 140ms var(--ease-snappy),
          transform 100ms var(--ease-snappy);
      }
      .dp-clear-btn {
        background: transparent;
        border: 1px solid var(--border-strong);
        color: var(--text-secondary);
      }
      .dp-clear-btn:hover {
        border-color: var(--accent-primary);
        color: var(--accent-primary);
      }
      .dp-done-btn {
        background: var(--accent-primary);
        border: none;
        color: var(--accent-ink);
      }
      .dp-done-btn:hover {
        background: var(--accent-primary-hover);
      }
      .dp-clear-btn:active,
      .dp-done-btn:active {
        transform: scale(var(--press-scale));
      }
      @media (prefers-reduced-motion: reduce) {
        .dp-panel {
          animation: none;
        }
        .dp-nav-btn,
        .dp-day,
        .dp-clear-btn,
        .dp-done-btn {
          transition: none;
        }
      }
    `,
  ],
})
export class DatetimePickerComponent implements ControlValueAccessor {
  readonly CalendarIcon = CalendarDays;
  readonly ChevronLeftIcon = ChevronLeft;
  readonly ChevronRightIcon = ChevronRight;

  @Input() label = '';
  @Input() inputId = '';
  @Input() name = '';
  @Input() placeholder = 'Select date & time';
  @Input() required = false;

  private static readonly MONTH_NAMES = [
    'January', 'February', 'March', 'April', 'May', 'June',
    'July', 'August', 'September', 'October', 'November', 'December',
  ];
  private static readonly MONTH_SHORT = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];

  readonly weekDays = ['Su', 'Mo', 'Tu', 'We', 'Th', 'Fr', 'Sa'];

  value = '';
  disabled = false;
  isOpen = false;
  viewYear = new Date().getFullYear();
  viewMonth = new Date().getMonth();
  cells: CalendarCell[] = [];

  onChange: (val: string) => void = () => {};
  onTouched: () => void = () => {};

  constructor(private host: ElementRef<HTMLElement>) {
    this.rebuildCells();
  }

  get monthName(): string {
    return DatetimePickerComponent.MONTH_NAMES[this.viewMonth];
  }

  get timeValue(): string {
    return this.value.split('T')[1]?.slice(0, 5) ?? '09:00';
  }

  get displayValue(): string {
    const m = this.value.match(/^(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2})/);
    if (!m) return this.value;
    const [, y, mo, d, h, mi] = m;
    return `${DatetimePickerComponent.MONTH_SHORT[Number(mo) - 1]} ${Number(d)}, ${y} · ${h}:${mi}`;
  }

  writeValue(val: string): void {
    this.value = val ?? '';
    const parsed = this.parseValue(this.value);
    if (parsed) {
      this.viewYear = parsed.getFullYear();
      this.viewMonth = parsed.getMonth();
      this.rebuildCells();
    }
  }

  registerOnChange(fn: (val: string) => void): void {
    this.onChange = fn;
  }

  registerOnTouched(fn: () => void): void {
    this.onTouched = fn;
  }

  setDisabledState(isDisabled: boolean): void {
    this.disabled = isDisabled;
  }

  togglePanel() {
    if (this.disabled) return;
    this.isOpen = !this.isOpen;
    if (this.isOpen) this.rebuildCells();
  }

  close() {
    this.isOpen = false;
    this.onTouched();
  }

  changeMonth(delta: number) {
    const next = new Date(this.viewYear, this.viewMonth + delta, 1);
    this.viewYear = next.getFullYear();
    this.viewMonth = next.getMonth();
    this.rebuildCells();
  }

  pickDay(cell: CalendarCell) {
    this.emitValue(`${cell.iso}T${this.timeValue}`);
  }

  onTimeChange(time: string) {
    const datePart = this.value.split('T')[0];
    if (!datePart) return;
    this.emitValue(`${datePart}T${time || '09:00'}`);
  }

  clear() {
    this.emitValue('');
  }

  private emitValue(val: string) {
    this.value = val;
    this.onChange(val);
    this.rebuildCells();
  }

  private parseValue(val: string): Date | null {
    const d = new Date(val);
    return isNaN(d.getTime()) ? null : d;
  }

  private rebuildCells() {
    const today = new Date();
    const todayIso = this.isoOf(today);
    const selectedIso = this.value.split('T')[0] || null;
    const firstOfMonth = new Date(this.viewYear, this.viewMonth, 1);
    const gridStart = new Date(this.viewYear, this.viewMonth, 1 - firstOfMonth.getDay());

    this.cells = Array.from({ length: 42 }, (_, i) => {
      const date = new Date(gridStart.getFullYear(), gridStart.getMonth(), gridStart.getDate() + i);
      const iso = this.isoOf(date);
      return {
        iso,
        day: date.getDate(),
        inMonth: date.getMonth() === this.viewMonth,
        isToday: iso === todayIso,
        isSelected: iso === selectedIso,
      };
    });
  }

  private isoOf(date: Date): string {
    const pad = (n: number) => String(n).padStart(2, '0');
    return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
  }

  @HostListener('document:mousedown', ['$event'])
  onDocumentMouseDown(event: MouseEvent) {
    if (this.isOpen && !this.host.nativeElement.contains(event.target as Node)) {
      this.close();
    }
  }

  @HostListener('document:keydown.escape')
  onEscape() {
    if (this.isOpen) this.close();
  }
}
