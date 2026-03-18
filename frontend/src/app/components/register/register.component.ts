import { Component, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent {
  firstName = '';
  lastName = '';
  username = '';
  email = '';
  phoneNumber = '';
  password = '';
  confirmPassword = '';
  acceptTerms = false;
  showPassword = signal(false);
  showSuccess = signal(false);

  loading = computed(() => this.authService.isLoading());
  error = computed(() => this.authService.authError());

  passwordsMatch = computed(() => this.password === this.confirmPassword);

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  togglePassword(): void {
    this.showPassword.update(v => !v);
  }

  isFormValid(): boolean {
    return !!(
      this.firstName.trim() &&
      this.lastName.trim() &&
      this.username.trim() &&
      this.email.trim() &&
      this.password.length >= 8 &&
      this.passwordsMatch() &&
      this.acceptTerms
    );
  }

  onSubmit(): void {
    if (!this.isFormValid()) return;

    this.authService.register({
      firstName: this.firstName.trim(),
      lastName: this.lastName.trim(),
      username: this.username.trim(),
      email: this.email.trim(),
      password: this.password,
      phoneNumber: this.phoneNumber.trim() || undefined
    }).subscribe({
      next: () => {
        this.showSuccess.set(true);
        setTimeout(() => {
          this.router.navigate(['/login']);
        }, 2000);
      },
      error: () => {
        // Error is handled by the service
      }
    });
  }
}
