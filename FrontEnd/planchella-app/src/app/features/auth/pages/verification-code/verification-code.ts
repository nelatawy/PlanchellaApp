import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, NgForm } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { LucideAngularModule, KeyRound, ShieldCheck, ArrowLeft } from 'lucide-angular';
import { FormInputComponent } from '../../../../shared/components/form-input/form-input';

@Component({
  selector: 'app-verification-code',
  standalone: true,
  imports: [FormsModule, CommonModule, RouterLink, LucideAngularModule, FormInputComponent],
  templateUrl: './verification-code.html',
  styleUrl: './verification-code.css',
})
export class VerificationCode {
  readonly KeyRoundIcon = KeyRound;
  readonly ShieldCheckIcon = ShieldCheck;
  readonly ArrowLeftIcon = ArrowLeft;

  constructor(private router: Router) {}

  code: string = '';
  sentCode: string = '2025';

  isCodeNotValid(form: NgForm) {
    return !this.code || !this.code.trim() || this.code !== this.sentCode || !form.valid;
  }

  onSubmit(form: NgForm) {
    if (form.valid) {
      this.router.navigate(['/reset-password']);
    }
  }
}
