import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { BankingApiService } from '../../services/banking-api.service';
import { AccountDto, LoanDto, TransactionDto } from '../../models/banking.models';

@Component({
  selector: 'app-customer-dashboard',
  template: `
    <div *ngIf="feedback" class="alert" [ngClass]="isError ? 'alert-error' : 'alert-success'">
      {{ feedback }}
    </div>

    <div class="metrics-grid" *ngIf="primaryAccount">
      <div class="glass-card">
        <div class="metric-label">Primary Account Balance</div>
        <div class="metric-value">Rs. {{ primaryAccount.balance | number:'1.2-2' }}</div>
        <div class="brand-sub" style="margin-top: 6px;">A/C: <code>{{ primaryAccount.accountNumber }}</code> &bull; {{ primaryAccount.ifscCode }}</div>
      </div>
      <div class="glass-card">
        <div class="metric-label">Account &amp; Card Status</div>
        <div class="metric-value" style="font-size: 1.2rem; margin-top: 10px;">
          <span class="badge" [ngClass]="primaryAccount.status === 'ACTIVE' ? 'badge-active' : 'badge-frozen'">{{ primaryAccount.status }}</span>
          <span class="badge" style="margin-left: 8px;" [ngClass]="primaryAccount.cardFrozen ? 'badge-frozen' : 'badge-active'">
            CARD: {{ primaryAccount.cardFrozen ? 'LOCKED' : 'ACTIVE' }}
          </span>
        </div>
        <div class="brand-sub" style="margin-top: 10px;">Daily Card Limit: Rs. {{ primaryAccount.dailyLimit | number }}</div>
      </div>
      <div class="glass-card">
        <div class="metric-label">Active Loans</div>
        <div class="metric-value">{{ loans.length }}</div>
        <div class="brand-sub" style="margin-top: 6px;">Quick EMI Estimator &amp; Application</div>
      </div>
    </div>

    <div class="tabs">
      <button class="btn" [ngClass]="tab === 'transfer' ? 'btn-primary' : 'btn-ghost'" (click)="tab = 'transfer'">
        <i class="fa-solid fa-paper-plane"></i> Fund Transfer
      </button>
      <button class="btn" [ngClass]="tab === 'deposit' ? 'btn-primary' : 'btn-ghost'" (click)="tab = 'deposit'">
        <i class="fa-solid fa-piggy-bank"></i> Deposit Funds
      </button>
      <button class="btn" [ngClass]="tab === 'passbook' ? 'btn-primary' : 'btn-ghost'" (click)="tab = 'passbook'">
        <i class="fa-solid fa-book"></i> Passbook ({{ passbook.length }})
      </button>
      <button class="btn" [ngClass]="tab === 'loans' ? 'btn-primary' : 'btn-ghost'" (click)="tab = 'loans'">
        <i class="fa-solid fa-landmark"></i> Loans &amp; EMI
      </button>
      <button class="btn" [ngClass]="tab === 'card' ? 'btn-primary' : 'btn-ghost'" (click)="tab = 'card'">
        <i class="fa-solid fa-credit-card"></i> Card Controls
      </button>
    </div>

    <!-- Fund Transfer -->
    <div class="glass-card" *ngIf="tab === 'transfer'">
      <h3 style="margin-bottom: 14px;">Transfer Funds (IMPS / NEFT / RTGS)</h3>
      <form [formGroup]="transferForm" (ngSubmit)="submitTransfer()">
        <div class="form-grid">
          <div class="form-group">
            <label class="form-label">From Account</label>
            <input class="form-control" formControlName="fromAccountNumber" readonly>
          </div>
          <div class="form-group">
            <label class="form-label">Beneficiary Account (Demo peer: <code>NXB10010002</code>)</label>
            <input class="form-control" formControlName="toAccountNumber" placeholder="NXB10010002">
            <span class="error-text" *ngIf="transferForm.get('toAccountNumber')?.touched && transferForm.get('toAccountNumber')?.invalid">
              Expected format NXB followed by 8 digits.
            </span>
          </div>
          <div class="form-group">
            <label class="form-label">Amount (Rs.)</label>
            <input type="number" class="form-control" formControlName="amount">
            <span class="error-text" *ngIf="transferForm.get('amount')?.touched && transferForm.get('amount')?.invalid">
              Enter amount between Rs. 1 and Rs. 10,00,000.
            </span>
          </div>
          <div class="form-group">
            <label class="form-label">Mode</label>
            <select class="form-control" formControlName="transferMode">
              <option value="IMPS">IMPS</option>
              <option value="NEFT">NEFT</option>
              <option value="RTGS">RTGS</option>
            </select>
          </div>
        </div>
        <div class="form-group">
          <label class="form-label">Remarks</label>
          <input class="form-control" formControlName="remarks" placeholder="Optional note">
        </div>
        <button type="submit" class="btn btn-primary">Execute Transfer</button>
      </form>
    </div>

    <!-- Self Deposit -->
    <div class="glass-card" *ngIf="tab === 'deposit'">
      <h3 style="margin-bottom: 14px;">Deposit to Account</h3>
      <form [formGroup]="depositForm" (ngSubmit)="submitDeposit()">
        <div class="form-grid">
          <div class="form-group">
            <label class="form-label">Account Number</label>
            <input class="form-control" formControlName="accountNumber" readonly>
          </div>
          <div class="form-group">
            <label class="form-label">Amount (Rs.)</label>
            <input type="number" class="form-control" formControlName="amount">
          </div>
          <div class="form-group">
            <label class="form-label">Remarks</label>
            <input class="form-control" formControlName="remarks" placeholder="Online Top-up">
          </div>
        </div>
        <button type="submit" class="btn btn-success">Credit Funds</button>
      </form>
    </div>

    <!-- Passbook -->
    <div class="glass-card" *ngIf="tab === 'passbook'">
      <h3 style="margin-bottom: 14px;">Account Passbook Ledger</h3>
      <div class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Reference</th><th>Type</th><th>Mode</th><th>From</th><th>To</th><th>Amount</th><th>Balance After</th><th>Remarks</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let t of passbook">
              <td><code>{{ t.referenceId }}</code></td>
              <td>{{ t.txnType }}</td>
              <td>{{ t.transferMode }}</td>
              <td>{{ t.fromAccountNumber || '-' }}</td>
              <td>{{ t.toAccountNumber || '-' }}</td>
              <td>Rs. {{ t.amount | number:'1.2-2' }}</td>
              <td>Rs. {{ t.balanceAfter | number:'1.2-2' }}</td>
              <td>{{ t.remarks }}</td>
            </tr>
            <tr *ngIf="passbook.length === 0">
              <td colspan="8" class="brand-sub">No transactions recorded yet.</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Loans -->
    <div class="glass-card" *ngIf="tab === 'loans'">
      <h3 style="margin-bottom: 14px;">Apply for Loan (Live EMI: Rs. {{ previewEmi | number:'1.2-2' }}/mo)</h3>
      <form [formGroup]="loanForm" (ngSubmit)="submitLoan()" style="margin-bottom: 22px;">
        <div class="form-grid">
          <div class="form-group">
            <label class="form-label">Loan Type</label>
            <select class="form-control" formControlName="loanType">
              <option value="HOME">HOME</option>
              <option value="PERSONAL">PERSONAL</option>
              <option value="EDUCATION">EDUCATION</option>
              <option value="VEHICLE">VEHICLE</option>
            </select>
          </div>
          <div class="form-group">
            <label class="form-label">Principal (Rs. 10,000+)</label>
            <input type="number" class="form-control" formControlName="principalAmount">
          </div>
          <div class="form-group">
            <label class="form-label">Interest Rate (% p.a.)</label>
            <input type="number" step="0.1" class="form-control" formControlName="interestRate">
          </div>
          <div class="form-group">
            <label class="form-label">Tenure (Months: 6 - 360)</label>
            <input type="number" class="form-control" formControlName="tenureMonths">
          </div>
        </div>
        <button type="submit" class="btn btn-primary">Submit Loan Application</button>
      </form>

      <div class="table-wrap">
        <table>
          <thead><tr><th>ID</th><th>Type</th><th>Principal</th><th>Rate</th><th>Tenure</th><th>Monthly EMI</th><th>Status</th></tr></thead>
          <tbody>
            <tr *ngFor="let l of loans">
              <td>#{{ l.id }}</td>
              <td>{{ l.loanType }}</td>
              <td>Rs. {{ l.principalAmount | number:'1.2-2' }}</td>
              <td>{{ l.interestRate }}%</td>
              <td>{{ l.tenureMonths }} mo</td>
              <td>Rs. {{ l.monthlyEmi | number:'1.2-2' }}</td>
              <td><span class="badge" [ngClass]="'badge-' + l.status.toLowerCase()">{{ l.status }}</span></td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Card Controls -->
    <div class="glass-card" *ngIf="tab === 'card' && primaryAccount">
      <h3 style="margin-bottom: 14px;">Debit Card Security &amp; Limit Controls</h3>
      <div class="form-grid">
        <div class="form-group">
          <label class="form-label">Daily Spending Limit (Rs. 1,000 - Rs. 5,00,000)</label>
          <input type="number" class="form-control" [(ngModel)]="editLimit">
        </div>
      </div>
      <div class="tabs">
        <button class="btn btn-primary" (click)="saveCardLimit()">Update Limit</button>
        <button class="btn" [ngClass]="primaryAccount.cardFrozen ? 'btn-success' : 'btn-danger'" (click)="toggleCardFreeze()">
          {{ primaryAccount.cardFrozen ? 'Unlock Debit Card' : 'Freeze Debit Card' }}
        </button>
      </div>
    </div>
  `
})
export class CustomerDashboardComponent implements OnInit {
  tab: 'transfer' | 'deposit' | 'passbook' | 'loans' | 'card' = 'transfer';
  primaryAccount: AccountDto | null = null;
  passbook: TransactionDto[] = [];
  loans: LoanDto[] = [];
  editLimit = 100000;
  feedback = '';
  isError = false;

  transferForm: FormGroup;
  depositForm: FormGroup;
  loanForm: FormGroup;

  constructor(private fb: FormBuilder, private api: BankingApiService) {
    this.transferForm = this.fb.group({
      fromAccountNumber: ['', Validators.required],
      toAccountNumber: ['NXB10010002', [Validators.required, Validators.pattern(/^NXB[0-9]{8}$/)]],
      amount: [1000, [Validators.required, Validators.min(1), Validators.max(1000000)]],
      transferMode: ['IMPS', Validators.required],
      remarks: ['']
    });
    this.depositForm = this.fb.group({
      accountNumber: ['', Validators.required],
      amount: [5000, [Validators.required, Validators.min(1), Validators.max(500000)]],
      remarks: ['Self Deposit']
    });
    this.loanForm = this.fb.group({
      loanType: ['PERSONAL', Validators.required],
      principalAmount: [250000, [Validators.required, Validators.min(10000)]],
      interestRate: [10.5, [Validators.required, Validators.min(4), Validators.max(24)]],
      tenureMonths: [36, [Validators.required, Validators.min(6), Validators.max(360)]]
    });
  }

  ngOnInit(): void {
    this.refreshAll();
  }

  get previewEmi(): number {
    const p = Number(this.loanForm.value.principalAmount) || 0;
    const r = ((Number(this.loanForm.value.interestRate) || 0) / 12) / 100;
    const n = Number(this.loanForm.value.tenureMonths) || 1;
    if (p <= 0 || r <= 0 || n <= 0) return 0;
    const f = Math.pow(1 + r, n);
    return (p * r * f) / (f - 1);
  }

  refreshAll(): void {
    this.api.getMyAccounts().subscribe({
      next: (accounts) => {
        if (accounts.length > 0) {
          this.primaryAccount = accounts[0];
          this.editLimit = accounts[0].dailyLimit;
          this.transferForm.patchValue({ fromAccountNumber: accounts[0].accountNumber });
          this.depositForm.patchValue({ accountNumber: accounts[0].accountNumber });
        }
      }
    });
    this.api.getMyPassbook().subscribe({ next: (txns) => this.passbook = txns });
    this.api.getMyLoans().subscribe({ next: (loans) => this.loans = loans });
  }

  submitTransfer(): void {
    if (this.transferForm.invalid) {
      this.transferForm.markAllAsTouched();
      return;
    }
    this.api.transfer(this.transferForm.value).subscribe({
      next: (res) => {
        this.showMsg(`Transfer ${res.referenceId} completed. New balance: Rs. ${res.balanceAfter}`, false);
        this.refreshAll();
      },
      error: (err) => this.showMsg(err?.error?.message || 'Transfer rejected', true)
    });
  }

  submitDeposit(): void {
    if (this.depositForm.invalid) {
      this.depositForm.markAllAsTouched();
      return;
    }
    this.api.deposit(this.depositForm.value).subscribe({
      next: (res) => {
        this.showMsg(`Deposit ${res.referenceId} credited. New balance: Rs. ${res.balanceAfter}`, false);
        this.refreshAll();
      },
      error: (err) => this.showMsg(err?.error?.message || 'Deposit failed', true)
    });
  }

  submitLoan(): void {
    if (this.loanForm.invalid) {
      this.loanForm.markAllAsTouched();
      return;
    }
    this.api.applyLoan(this.loanForm.value).subscribe({
      next: () => {
        this.showMsg('Loan application submitted for Manager review.', false);
        this.refreshAll();
      },
      error: (err) => this.showMsg(err?.error?.message || 'Loan validation failed', true)
    });
  }

  saveCardLimit(): void {
    if (!this.primaryAccount) return;
    this.api.updateCardSettings(this.primaryAccount.accountNumber, { dailyLimit: this.editLimit }).subscribe({
      next: () => { this.showMsg('Daily card limit updated.', false); this.refreshAll(); },
      error: (err) => this.showMsg(err?.error?.message || 'Invalid card limit', true)
    });
  }

  toggleCardFreeze(): void {
    if (!this.primaryAccount) return;
    this.api.updateCardSettings(this.primaryAccount.accountNumber, { cardFrozen: !this.primaryAccount.cardFrozen }).subscribe({
      next: () => { this.showMsg('Card freeze state updated.', false); this.refreshAll(); },
      error: (err) => this.showMsg(err?.error?.message || 'Failed to update card', true)
    });
  }

  private showMsg(msg: string, isErr: boolean): void {
    this.feedback = msg;
    this.isError = isErr;
  }
}
