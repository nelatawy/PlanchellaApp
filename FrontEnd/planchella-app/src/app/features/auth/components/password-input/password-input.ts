import { Component, forwardRef, Input } from '@angular/core';
import { ControlValueAccessor, FormsModule, NG_VALUE_ACCESSOR } from '@angular/forms';
import { LucideAngularModule, Lock, Eye, EyeOff } from 'lucide-angular';

@Component({
  selector: 'app-password-input',
  standalone: true,
  imports: [FormsModule, LucideAngularModule],
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => PasswordInputComponent),
      multi: true,
    },
  ],
  template: `
    @if (label) {
      <label [attr.for]="inputId" class="auth-label">{{ label }}</label>
    }
    <div class="auth-input-wrap">
      <span class="auth-input-icon" aria-hidden="true">
        <lucide-icon [img]="LockIcon" [size]="16"></lucide-icon>
      </span>
      <input
        [id]="inputId"
        [name]="name"
        [type]="visible ? 'text' : 'password'"
        [placeholder]="placeholder"
        [autocomplete]="autocomplete"
        [required]="required"
        [disabled]="disabled"
        class="auth-input auth-input--password"
        [ngModel]="value"
        (ngModelChange)="handleInput($event)"
        (blur)="onTouched()"
      />
      <button
        type="button"
        class="password-toggle"
        (click)="visible = !visible"
        [attr.aria-label]="visible ? 'Hide password' : 'Show password'">
        <lucide-icon [img]="visible ? EyeOffIcon : EyeIcon" [size]="16"></lucide-icon>
      </button>
    </div>
  `,
  styles: [
    `
      :host {
        display: flex;
        flex-direction: column;
        width: 100%;
      }
      .auth-input--password {
        padding-right: 2.25rem;
      }
      .password-toggle {
        position: absolute;
        right: var(--space-2);
        display: inline-flex;
        align-items: center;
        justify-content: center;
        width: 28px;
        height: 28px;
        padding: 0;
        background: transparent;
        border: none;
        border-radius: var(--radius-xs);
        color: var(--text-muted);
        cursor: pointer;
        transition: color 140ms var(--ease-snappy), transform 100ms var(--ease-snappy);
      }
      .password-toggle:hover {
        color: var(--text-primary);
      }
      .password-toggle:active {
        transform: scale(var(--press-scale));
      }
    `,
  ],
})
export class PasswordInputComponent implements ControlValueAccessor {
  readonly LockIcon = Lock;
  readonly EyeIcon = Eye;
  readonly EyeOffIcon = EyeOff;

  @Input() label = 'Password';
  @Input() inputId = 'password';
  @Input() name = 'password';
  @Input() placeholder = 'Enter your password';
  @Input() autocomplete = 'current-password';
  @Input() required = false;

  visible = false;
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
