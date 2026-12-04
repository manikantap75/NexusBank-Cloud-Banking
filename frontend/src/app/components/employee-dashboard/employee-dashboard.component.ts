import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { BankingApiService } from '../../services/banking-api.service';
import { CustomerDetailDto, TransactionDto } from '../../models/banking.models';

@Component({
  selector: 'app-employee-dashboard',
  template: `
    <div *ngIf="feedback" class="alert" [ngClass]="isError ? 'alert-error' : 'alert-success'">{{ feedback }}</div>

    <!-- Teller Cash Desk -->
    <div class="glass-card">
      <h3 style="margin-bottom: 14px;"><i class="fa-solid fa-cash-register"></i> Branch Teller Cash Desk (Deposit / Withdrawal)</h3>
      <form [formGroup]="cashForm">
        <div class="form-grid">
          <div class="form-group">
            <label class="form-label">Customer Account Number</label>
            <input class="form-control" formControlName="accountNumber" placeholder="NXB10010001">
          </div>
          <div class="form-group">
            <label class="form-label">Amount (Rs.)</label>
            <input type="number" class="form-control" formControlName="amount">
          </div>
          <div class="form-group">
            <label class="form-label">Remarks</label>
            <input class="form-control" formControlName="remarks" placeholder="Branch Cash Desk">
          </div>
        </div>
        <div class="tabs" style="margin-bottom: 0;">
          <button type="button" class="btn btn-success" (click)="processCash('deposit')">Credit Cash Deposit</button>
          <button type="button" class="btn btn-danger" (click)="processCash('withdraw')">Process Cash Withdrawal</button>
        </div>
      </form>
    </div>

    <!-- Customer Directory -->
    <div class="glass-card">
      <h3 style="margin-bottom: 14px;"><i class="fa-solid fa-users"></i> Customer Directory &amp; Account Status</h3>
      <div class="table-wrap">
        <table>
          <thead><tr><th>Name</th><th>PAN</th><th>City</th><th>KYC</th><th>Account</th><th>Balance</th><th>Status</th><th>Actions</th></tr></thead>
          <tbody>
            <tr *ngFor="let c of customers">
              <td>{{ c.fullName }}<div class="brand-sub">{{ c.email }}</div></td>
              <td><code>{{ c.pan }}</code></td>
              <td>{{ c.city }}</td>
              <td><span class="badge" [ngClass]="'badge-' + c.kycStatus.toLowerCase()">{{ c.kycStatus }}</span></td>
              <td><code>{{ c.accounts.length ? c.accounts[0].accountNumber : '-' }}</code></td>
              <td>Rs. {{ (c.accounts.length ? c.accounts[0].balance : 0) | number:'1.2-2' }}</td>
              <td>
                <span *ngIf="c.accounts.length" class="badge" [ngClass]="c.accounts[0].status === 'ACTIVE' ? 'badge-active' : 'badge-frozen'">
                  {{ c.accounts[0].status }}
                </span>
              </td>
              <td>
                <div style="display: flex; gap: 8px;">
                  <button class="btn btn-primary" (click)="inspect360(c)">Customer 360</button>
                  <button *ngIf="c.accounts.length" class="btn btn-ghost" (click)="toggleFreeze(c)">
                    {{ c.accounts[0].status === 'ACTIVE' ? 'Freeze' : 'Activate' }}
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Customer 360 Drilldown -->
    <div class="glass-card" *ngIf="selectedCustomer">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px;">
        <h3>Customer 360&deg;: {{ selectedCustomer.fullName }} (PAN: {{ selectedCustomer.pan }})</h3>
        <button class="btn btn-ghost" (click)="selectedCustomer = null">Close</button>
      </div>
      <div class="form-grid" style="margin-bottom: 16px;">
        <div class="form-group">
          <label class="form-label">City</label>
          <input class="form-control" [(ngModel)]="editCity">
        </div>
        <div class="form-group">
          <label class="form-label">Address</label>
          <input class="form-control" [(ngModel)]="editAddress">
        </div>
        <div class="form-group">
          <label class="form-label">KYC Status</label>
          <select class="form-control" [(ngModel)]="editKyc">
            <option value="VERIFIED">VERIFIED</option>
            <option value="PENDING">PENDING</option>
            <option value="REJECTED">REJECTED</option>
          </select>
        </div>
      </div>
      <button class="btn btn-primary" style="margin-bottom: 16px;" (click)="saveCustomerProfile()">Save KYC &amp; Address</button>

      <h4 style="margin-bottom: 10px;">Account Ledger History</h4>
      <div class="table-wrap">
        <table>
          <thead><tr><th>Ref</th><th>Type</th><th>From</th><th>To</th><th>Amount</th><th>Remarks</th></tr></thead>
          <tbody>
            <tr *ngFor="let t of customerTxns">
              <td><code>{{ t.referenceId }}</code></td><td>{{ t.txnType }}</td><td>{{ t.fromAccountNumber || '-' }}</td><td>{{ t.toAccountNumber || '-' }}</td>
              <td>Rs. {{ t.amount | number:'1.2-2' }}</td><td>{{ t.remarks }}</td>
            </tr>
            <tr *ngIf="customerTxns.length === 0"><td colspan="6" class="brand-sub">No transactions found.</td></tr>
          </tbody>
        </table>
      </div>
    </div>
  `
})
export class EmployeeDashboardComponent implements OnInit {
  customers: CustomerDetailDto[] = [];
  selectedCustomer: CustomerDetailDto | null = null;
  customerTxns: TransactionDto[] = [];
  editCity = '';
  editAddress = '';
  editKyc = 'VERIFIED';
  feedback = '';
  isError = false;
  cashForm: FormGroup;

  constructor(private fb: FormBuilder, private api: BankingApiService) {
    this.cashForm = this.fb.group({
      accountNumber: ['NXB10010001', [Validators.required, Validators.pattern(/^NXB[0-9]{8}$/)]],
      amount: [2000, [Validators.required, Validators.min(1), Validators.max(500000)]],
      remarks: ['Teller Counter']
    });
  }

  ngOnInit(): void {
    this.loadCustomers();
  }

  loadCustomers(): void {
    this.api.getCustomers().subscribe({ next: (list) => this.customers = list });
  }

  processCash(type: 'deposit' | 'withdraw'): void {
    if (this.cashForm.invalid) {
      this.cashForm.markAllAsTouched();
      return;
    }
    const call = type === 'deposit' ? this.api.deposit(this.cashForm.value) : this.api.withdraw(this.cashForm.value);
    call.subscribe({
      next: (res) => {
        this.showMsg(`${res.txnType} ${res.referenceId} completed. Updated balance: Rs. ${res.balanceAfter}`, false);
        this.loadCustomers();
      },
      error: (err) => this.showMsg(err?.error?.message || 'Cash operation rejected', true)
    });
  }

  toggleFreeze(c: CustomerDetailDto): void {
    const acc = c.accounts[0];
    if (!acc) return;
    const next = acc.status === 'ACTIVE' ? 'FROZEN' : 'ACTIVE';
    this.api.updateAccountStatus(acc.accountNumber, next).subscribe({
      next: () => { this.showMsg(`Account ${acc.accountNumber} marked ${next}`, false); this.loadCustomers(); },
      error: (err) => this.showMsg(err?.error?.message || 'Status update failed', true)
    });
  }

  inspect360(c: CustomerDetailDto): void {
    this.api.getCustomer360(c.id).subscribe({
      next: (detail) => {
        this.selectedCustomer = detail;
        this.editCity = detail.city;
        this.editAddress = detail.address;
        this.editKyc = detail.kycStatus;
        if (detail.accounts[0]) {
          this.api.getAccountLedger(detail.accounts[0].accountNumber).subscribe({ next: (txns) => this.customerTxns = txns });
        }
      }
    });
  }

  saveCustomerProfile(): void {
    if (!this.selectedCustomer) return;
    this.api.updateCustomer(this.selectedCustomer.id, {
      city: this.editCity, address: this.editAddress, kycStatus: this.editKyc
    }).subscribe({
      next: () => { this.showMsg('Customer KYC/profile updated.', false); this.loadCustomers(); },
      error: (err) => this.showMsg(err?.error?.message || 'Update rejected', true)
    });
  }

  private showMsg(msg: string, err: boolean): void {
    this.feedback = msg;
    this.isError = err;
  }
}
