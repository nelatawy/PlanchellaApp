import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, NgForm } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { LucideAngularModule, Lock, Check, AlertCircle, ArrowLeft } from 'lucide-angular';

@Component({
  selector: 'app-reset-password',
  imports: [FormsModule, CommonModule, RouterLink, LucideAngularModule],
  templateUrl: './reset-password.html',
  styleUrl: './reset-password.css',
})
export class ResetPassword {
  readonly LockIcon = Lock;
  readonly CheckIcon = Check;
  readonly AlertCircleIcon = AlertCircle;
  readonly ArrowLeftIcon = ArrowLeft;

  constructor(private router: Router) {}

  password: string = '';
  confirmPassword: string = '';

  passwordsDontMatch() {
    return this.password !== this.confirmPassword;
  }

  onSubmit(form: NgForm) {
    if (this.password !== this.confirmPassword) {
      return;
    }
    if (form.valid) {
      this.router.navigate(['/signin']);
    }
  }
}
