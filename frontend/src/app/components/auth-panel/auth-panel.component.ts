import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { BankingApiService } from '../../services/banking-api.service';

@Component({
  selector: 'app-auth-panel',
  template: `
    <div style="max-width: 540px; margin: 30px auto;">
      <div class="glass-card">
        <div style="display: flex; align-items: center; gap: 10px; margin-bottom: 16px;">
          <i class="fa-solid fa-shield-halved" style="color: var(--accent-cyan); font-size: 1.4rem;"></i>
          <div>
            <h2 style="font-size: 1.25rem;">NexusBank Security Gateway</h2>
            <p class="brand-sub">OAuth2 JWT Authentication &bull; Spring Boot 3 &bull; Cloud PostgreSQL</p>
          </div>
        </div>

        <div class="tabs">
          <button class="btn" [ngClass]="mode === 'login' ? 'btn-primary' : 'btn-ghost'" (click)="switchMode('login')">
            <i class="fa-solid fa-right-to-bracket"></i> Sign In
          </button>
          <button class="btn" [ngClass]="mode === 'signup' ? 'btn-primary' : 'btn-ghost'" (click)="switchMode('signup')">
            <i class="fa-solid fa-user-plus"></i> Open Account
          </button>
        </div>

        <div *ngIf="errorMessage" class="alert alert-error">
          <i class="fa-solid fa-circle-exclamation"></i> {{ errorMessage }}
        </div>

        <!-- Login Form -->
        <div *ngIf="mode === 'login'">
          <div style="margin-bottom: 16px;">
            <div class="form-label" style="margin-bottom: 8px;">1-Click Demo RBAC Credentials (Password: <code>Password&#64;123</code>):</div>
            <div class="tabs" style="margin-bottom: 0;">
              <button type="button" class="btn btn-ghost" (click)="fillDemo('rajesh.sharma@nexusbank.com')">
                <i class="fa-solid fa-crown"></i> Manager
              </button>
              <button type="button" class="btn btn-ghost" (click)="fillDemo('priya.verma@nexusbank.com')">
                <i class="fa-solid fa-user-tie"></i> Teller
              </button>
              <button type="button" class="btn btn-ghost" (click)="fillDemo('manikanta.p@nexusbank.com')">
                <i class="fa-solid fa-user"></i> Customer
              </button>
            </div>
          </div>

          <form [formGroup]="loginForm" (ngSubmit)="submitLogin()">
            <div class="form-group">
              <label class="form-label">Email Address</label>
              <input type="email" class="form-control" formControlName="email" placeholder="name@nexusbank.com">
              <span class="error-text" *ngIf="loginForm.get('email')?.touched && loginForm.get('email')?.invalid">
                Please enter a valid email address.
              </span>
            </div>
            <div class="form-group">
              <label class="form-label">Password</label>
              <input type="password" class="form-control" formControlName="password" placeholder="Minimum 6 characters">
              <span class="error-text" *ngIf="loginForm.get('password')?.touched && loginForm.get('password')?.invalid">
                Password must be at least 6 characters.
              </span>
            </div>
            <button type="submit" class="btn btn-primary" style="width: 100%; justify-content: center;" [disabled]="loading">
              {{ loading ? 'Authenticating...' : 'Sign In Securely' }}
            </button>
          </form>
        </div>

        <!-- Signup Form -->
        <form *ngIf="mode === 'signup'" [formGroup]="signupForm" (ngSubmit)="submitSignup()">
          <div class="form-grid">
            <div class="form-group">
              <label class="form-label">Full Legal Name</label>
              <input type="text" class="form-control" formControlName="fullName" placeholder="e.g., Arjun Mehta">
              <span class="error-text" *ngIf="signupForm.get('fullName')?.touched && signupForm.get('fullName')?.invalid">
                Minimum 3 characters required.
              </span>
            </div>
            <div class="form-group">
              <label class="form-label">Email Address</label>
              <input type="email" class="form-control" formControlName="email" placeholder="arjun@domain.com">
              <span class="error-text" *ngIf="signupForm.get('email')?.touched && signupForm.get('email')?.invalid">
                Valid email is required.
              </span>
            </div>
            <div class="form-group">
              <label class="form-label">Mobile (10-digit Indian)</label>
              <input type="text" class="form-control" formControlName="phone" placeholder="9876543210">
              <span class="error-text" *ngIf="signupForm.get('phone')?.touched && signupForm.get('phone')?.invalid">
                Must start with 6-9 and be 10 digits.
              </span>
            </div>
            <div class="form-group">
              <label class="form-label">PAN Number</label>
              <input type="text" class="form-control" formControlName="pan" placeholder="ABCDE1234F" style="text-transform: uppercase;">
              <span class="error-text" *ngIf="signupForm.get('pan')?.touched && signupForm.get('pan')?.invalid">
                Format must match ABCDE1234F.
              </span>
            </div>
            <div class="form-group">
              <label class="form-label">Opening Deposit (Rs. 500+)</label>
              <input type="number" class="form-control" formControlName="initialDeposit">
              <span class="error-text" *ngIf="signupForm.get('initialDeposit')?.touched && signupForm.get('initialDeposit')?.invalid">
                Minimum opening deposit is Rs. 500.
              </span>
            </div>
            <div class="form-group">
              <label class="form-label">City</label>
              <input type="text" class="form-control" formControlName="city" placeholder="Bengaluru">
            </div>
          </div>
          <div class="form-group">
            <label class="form-label">Residential Address</label>
            <input type="text" class="form-control" formControlName="address" placeholder="Full street address">
          </div>
          <div class="form-group">
            <label class="form-label">Password (8+ characters)</label>
            <input type="password" class="form-control" formControlName="password">
            <span class="error-text" *ngIf="signupForm.get('password')?.touched && signupForm.get('password')?.invalid">
              Password must be at least 8 characters.
            </span>
          </div>
          <button type="submit" class="btn btn-success" style="width: 100%; justify-content: center;" [disabled]="loading">
            {{ loading ? 'Creating Account via Microservices...' : 'Open Savings Account' }}
          </button>
        </form>
      </div>
    </div>
  `
})
export class AuthPanelComponent {
  mode: 'login' | 'signup' = 'login';
  loading = false;
  errorMessage = '';

  loginForm: FormGroup;
  signupForm: FormGroup;

  constructor(private fb: FormBuilder, private api: BankingApiService) {
    this.loginForm = this.fb.group({
      email: ['manikanta.p@nexusbank.com', [Validators.required, Validators.email]],
      password: ['Password@123', [Validators.required, Validators.minLength(6)]]
    });

    this.signupForm = this.fb.group({
      fullName: ['', [Validators.required, Validators.minLength(3)]],
      email: ['', [Validators.required, Validators.email]],
      phone: ['', [Validators.required, Validators.pattern(/^[6-9][0-9]{9}$/)]],
      pan: ['', [Validators.required, Validators.pattern(/^[A-Z]{5}[0-9]{4}[A-Z]{1}$/)]],
      initialDeposit: [5000, [Validators.required, Validators.min(500)]],
      city: ['Hyderabad', Validators.required],
      address: ['', Validators.required],
      password: ['', [Validators.required, Validators.minLength(8)]]
    });
  }

  switchMode(mode: 'login' | 'signup'): void {
    this.mode = mode;
    this.errorMessage = '';
  }

  fillDemo(email: string): void {
    this.loginForm.patchValue({ email, password: 'Password@123' });
    this.errorMessage = '';
  }

  submitLogin(): void {
    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }
    this.loading = true;
    this.errorMessage = '';
    const { email, password } = this.loginForm.value;
    this.api.login(email, password).subscribe({
      next: () => { this.loading = false; },
      error: (err) => {
        this.loading = false;
        this.errorMessage = err?.error?.message || 'Unable to sign in. Check API Gateway & credentials.';
      }
    });
  }

  submitSignup(): void {
    if (this.signupForm.invalid) {
      this.signupForm.markAllAsTouched();
      return;
    }
    this.loading = true;
    this.errorMessage = '';
    const payload = { ...this.signupForm.value, pan: this.signupForm.value.pan.toUpperCase() };
    this.api.registerCustomer(payload).subscribe({
      next: () => { this.loading = false; },
      error: (err) => {
        this.loading = false;
        this.errorMessage = err?.error?.message || 'Registration failed. Verify input constraints.';
      }
    });
  }
}
