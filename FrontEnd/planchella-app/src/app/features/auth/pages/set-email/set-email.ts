import { Component } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { LucideAngularModule, Mail, ArrowRight, ArrowLeft } from 'lucide-angular';
import { FormInputComponent } from '../../../../shared/components/form-input/form-input';

@Component({
  selector: 'app-set-email',
  imports: [
    FormsModule,
    RouterLink,
    CommonModule,
    LucideAngularModule,
    FormInputComponent,
  ],
  templateUrl: './set-email.html',
  styleUrl: './set-email.css',
})
export class SetEmail {
  readonly MailIcon = Mail;
  readonly ArrowRightIcon = ArrowRight;
  readonly ArrowLeftIcon = ArrowLeft;

  email: string = '';

  isEmailNotValid(form: NgForm) {
    return !this.email || !this.email.trim() || !form || !form.valid;
  }

  constructor(private router: Router) {}

  onSubmit(form: NgForm) {
    this.router.navigate(['/verification-code']);
  }
}
