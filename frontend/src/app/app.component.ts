import { Component, OnInit } from '@angular/core';
import { BankingApiService } from './services/banking-api.service';
import { AuthResponse } from './models/banking.models';

@Component({
  selector: 'app-root',
  template: `
    <nav class="navbar">
      <div class="brand">
        <div class="brand-icon"><i class="fa-solid fa-building-columns"></i></div>
        <div>
          <div class="brand-title">NEXUSBANK CLOUD</div>
          <div class="brand-sub">Spring Boot 3 Microservices &bull; OAuth2 JWT &bull; Cloud PostgreSQL &bull; Angular 17</div>
        </div>
      </div>
      <div *ngIf="currentUser" style="display: flex; align-items: center; gap: 14px;">
        <div style="text-align: right;">
          <div style="font-weight: 700;">{{ currentUser.fullName }}</div>
          <div class="brand-sub">{{ currentUser.role }} &bull; {{ currentUser.email }}</div>
        </div>
        <button class="btn btn-danger" (click)="logout()">
          <i class="fa-solid fa-right-from-bracket"></i> Sign Out
        </button>
      </div>
    </nav>

    <div class="container">
      <app-auth-panel *ngIf="!currentUser"></app-auth-panel>

      <ng-container *ngIf="currentUser">
        <app-manager-dashboard *ngIf="currentUser.role === 'ROLE_MANAGER'"></app-manager-dashboard>
        <app-employee-dashboard *ngIf="currentUser.role === 'ROLE_EMPLOYEE'"></app-employee-dashboard>
        <app-customer-dashboard *ngIf="currentUser.role === 'ROLE_CUSTOMER'"></app-customer-dashboard>
      </ng-container>
    </div>
  `
})
export class AppComponent implements OnInit {
  currentUser: AuthResponse | null = null;

  constructor(private api: BankingApiService) {}

  ngOnInit(): void {
    this.api.currentUser$.subscribe(u => this.currentUser = u);
  }

  logout(): void {
    this.api.logout();
  }
}
