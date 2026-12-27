import { Component, forwardRef, Input } from '@angular/core';
import { ControlValueAccessor, FormsModule, NG_VALUE_ACCESSOR } from '@angular/forms';
import { LucideAngularModule, LucideIconData } from 'lucide-angular';

@Component({
  selector: 'app-form-input',
  standalone: true,
  imports: [FormsModule, LucideAngularModule],
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => FormInputComponent),
      multi: true,
    },
  ],
  template: `
    @if (label) {
      <label [attr.for]="inputId" class="auth-label">{{ label }}</label>
    }
    <div class="auth-input-wrap">
      @if (icon) {
        <span class="auth-input-icon" aria-hidden="true">
          <lucide-icon [img]="icon" [size]="16"></lucide-icon>
        </span>
      }
      <input
        [id]="inputId"
        [name]="name"
        [type]="type"
        [placeholder]="placeholder"
        [autocomplete]="autocomplete"
        [required]="required"
        [disabled]="disabled"
        [class.auth-input--no-icon]="!icon"
        class="auth-input"
        [ngModel]="value"
        (ngModelChange)="handleInput($event)"
        (blur)="onTouched()"
      />
    </div>
  `,
  styles: [
    `
      :host {
        display: flex;
        flex-direction: column;
        width: 100%;
      }
      .auth-input--no-icon {
        padding-left: var(--space-3);
      }
    `,
  ],
})
export class FormInputComponent implements ControlValueAccessor {
  @Input() label = '';
  @Input() inputId = '';
  @Input() name = '';
  @Input() type: 'text' | 'email' | 'password' = 'text';
  @Input() placeholder = '';
  @Input() autocomplete = 'off';
  @Input() required = false;
  @Input() icon?: LucideIconData;

  value = '';
  disabled = false;
  onChange: (val: string) => void = () => {};
  onTouched: () => void = () => {};

  writeValue(val: string): void {
    this.value = val ?? '';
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

  handleInput(val: string): void {
    this.value = val;
    this.onChange(val);
  }
}
