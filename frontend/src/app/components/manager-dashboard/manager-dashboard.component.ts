import { Component, OnInit } from '@angular/core';
import { BankingApiService } from '../../services/banking-api.service';
import { EmployeeDetailDto, LoanDto, TransactionDto } from '../../models/banking.models';

@Component({
  selector: 'app-manager-dashboard',
  template: `
    <div *ngIf="feedback" class="alert" [ngClass]="isError ? 'alert-error' : 'alert-success'">{{ feedback }}</div>

    <div class="metrics-grid">
      <div class="glass-card"><div class="metric-label">Bank Staff</div><div class="metric-value">{{ employees.length }}</div></div>
      <div class="glass-card"><div class="metric-label">Loan Requests</div><div class="metric-value">{{ loans.length }}</div></div>
      <div class="glass-card"><div class="metric-label">Audit Ledger Entries</div><div class="metric-value">{{ transactions.length }}</div></div>
    </div>

    <!-- Staff Management -->
    <div class="glass-card">
      <h3 style="margin-bottom: 14px;"><i class="fa-solid fa-user-shield"></i> Branch Staff Directory (Manager RBAC)</h3>
      <div class="table-wrap">
        <table>
          <thead><tr><th>Code</th><th>Name</th><th>Department</th><th>Designation</th><th>Salary (Rs.)</th><th>Status</th><th>Action</th></tr></thead>
          <tbody>
            <tr *ngFor="let e of employees">
              <td><code>{{ e.employeeCode }}</code></td>
              <td>{{ e.fullName }}<div class="brand-sub">{{ e.email }}</div></td>
              <td><input class="form-control" [(ngModel)]="e.department"></td>
              <td><input class="form-control" [(ngModel)]="e.designation"></td>
              <td><input type="number" class="form-control" [(ngModel)]="e.salary"></td>
              <td>
                <select class="form-control" [(ngModel)]="e.status">
                  <option value="ACTIVE">ACTIVE</option>
                  <option value="ON_LEAVE">ON_LEAVE</option>
                  <option value="SUSPENDED">SUSPENDED</option>
                </select>
              </td>
              <td><button class="btn btn-primary" (click)="saveEmployee(e)">Save</button></td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Loan Approval Queue -->
    <div class="glass-card">
      <h3 style="margin-bottom: 14px;"><i class="fa-solid fa-file-invoice-dollar"></i> Credit &amp; Loan Approval Queue</h3>
      <div class="table-wrap">
        <table>
          <thead><tr><th>ID</th><th>Customer ID</th><th>Type</th><th>Principal</th><th>EMI</th><th>Status</th><th>Decision</th></tr></thead>
          <tbody>
            <tr *ngFor="let l of loans">
              <td>#{{ l.id }}</td>
              <td>{{ l.customerId }}</td>
              <td>{{ l.loanType }}</td>
              <td>Rs. {{ l.principalAmount | number:'1.2-2' }}</td>
              <td>Rs. {{ l.monthlyEmi | number:'1.2-2' }}</td>
              <td><span class="badge" [ngClass]="'badge-' + l.status.toLowerCase()">{{ l.status }}</span></td>
              <td>
                <div style="display: flex; gap: 8px;">
                  <button class="btn btn-success" (click)="decideLoan(l.id, 'APPROVED')">Approve</button>
                  <button class="btn btn-danger" (click)="decideLoan(l.id, 'REJECTED')">Reject</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Global Audit Trail -->
    <div class="glass-card">
      <h3 style="margin-bottom: 14px;"><i class="fa-solid fa-magnifying-glass-chart"></i> Bank-Wide Transaction Audit Ledger</h3>
      <div class="table-wrap">
        <table>
          <thead><tr><th>Reference</th><th>Type</th><th>From</th><th>To</th><th>Amount</th><th>Initiated By</th></tr></thead>
          <tbody>
            <tr *ngFor="let t of transactions">
              <td><code>{{ t.referenceId }}</code></td><td>{{ t.txnType }}</td><td>{{ t.fromAccountNumber || '-' }}</td>
              <td>{{ t.toAccountNumber || '-' }}</td><td>Rs. {{ t.amount | number:'1.2-2' }}</td><td>{{ t.initiatedByEmail }}</td>
            </tr>
            <tr *ngIf="transactions.length === 0"><td colspan="6" class="brand-sub">No audit records yet.</td></tr>
          </tbody>
        </table>
      </div>
    </div>
  `
})
export class ManagerDashboardComponent implements OnInit {
  employees: EmployeeDetailDto[] = [];
  loans: LoanDto[] = [];
  transactions: TransactionDto[] = [];
  feedback = '';
  isError = false;

  constructor(private api: BankingApiService) {}

  ngOnInit(): void {
    this.loadAll();
  }

  loadAll(): void {
    this.api.getEmployees().subscribe({ next: (list) => this.employees = list });
    this.api.getAllLoans().subscribe({ next: (list) => this.loans = list });
    this.api.getAllTransactions().subscribe({ next: (list) => this.transactions = list });
  }

  saveEmployee(e: EmployeeDetailDto): void {
    this.api.updateEmployee(e.id, {
      department: e.department, designation: e.designation, salary: e.salary, status: e.status
    }).subscribe({
      next: () => { this.feedback = `Updated ${e.fullName}`; this.isError = false; },
      error: (err) => { this.feedback = err?.error?.message || 'Update failed'; this.isError = true; }
    });
  }

  decideLoan(loanId: number, status: string): void {
    this.api.updateLoanStatus(loanId, status).subscribe({
      next: () => { this.feedback = `Loan #${loanId} marked ${status}`; this.isError = false; this.loadAll(); },
      error: (err) => { this.feedback = err?.error?.message || 'Loan decision failed'; this.isError = true; }
    });
  }
}
