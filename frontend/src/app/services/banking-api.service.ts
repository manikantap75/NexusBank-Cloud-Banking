import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  AccountDto,
  AuthResponse,
  CustomerDetailDto,
  EmployeeDetailDto,
  LoanDto,
  TransactionDto
} from '../models/banking.models';

@Injectable({ providedIn: 'root' })
export class BankingApiService {
  private readonly api = environment.apiUrl;
  private userSubject = new BehaviorSubject<AuthResponse | null>(this.loadStoredUser());
  public currentUser$ = this.userSubject.asObservable();

  constructor(private http: HttpClient) {}

  private loadStoredUser(): AuthResponse | null {
    const raw = localStorage.getItem('nexus_active_user');
    if (!raw) return null;
    try {
      return JSON.parse(raw) as AuthResponse;
    } catch {
      return null;
    }
  }

  private persistSession(res: AuthResponse): void {
    localStorage.setItem('nexus_jwt_token', res.token);
    localStorage.setItem('nexus_active_user', JSON.stringify(res));
    this.userSubject.next(res);
  }

  login(email: string, password: string): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.api}/auth/login`, { email, password })
      .pipe(tap(res => this.persistSession(res)));
  }

  registerCustomer(payload: any): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.api}/auth/register/customer`, payload)
      .pipe(tap(res => this.persistSession(res)));
  }

  logout(): void {
    localStorage.removeItem('nexus_jwt_token');
    localStorage.removeItem('nexus_active_user');
    this.userSubject.next(null);
  }

  // --- Accounts & Card ---
  getMyAccounts(): Observable<AccountDto[]> {
    return this.http.get<AccountDto[]>(`${this.api}/accounts/me`);
  }

  updateCardSettings(accountNumber: string, payload: { dailyLimit?: number; cardFrozen?: boolean }): Observable<AccountDto> {
    return this.http.patch<AccountDto>(`${this.api}/accounts/${accountNumber}/card`, payload);
  }

  updateAccountStatus(accountNumber: string, status: string): Observable<AccountDto> {
    return this.http.patch<AccountDto>(`${this.api}/accounts/${accountNumber}/status?status=${status}`, {});
  }

  // --- Transactions ---
  transfer(payload: { fromAccountNumber: string; toAccountNumber: string; amount: number; transferMode: string; remarks?: string }): Observable<TransactionDto> {
    return this.http.post<TransactionDto>(`${this.api}/transactions/transfer`, payload);
  }

  deposit(payload: { accountNumber: string; amount: number; remarks?: string }): Observable<TransactionDto> {
    return this.http.post<TransactionDto>(`${this.api}/transactions/deposit`, payload);
  }

  withdraw(payload: { accountNumber: string; amount: number; remarks?: string }): Observable<TransactionDto> {
    return this.http.post<TransactionDto>(`${this.api}/transactions/withdraw`, payload);
  }

  getMyPassbook(): Observable<TransactionDto[]> {
    return this.http.get<TransactionDto[]>(`${this.api}/transactions/my-passbook`);
  }

  getAccountLedger(accountNumber: string): Observable<TransactionDto[]> {
    return this.http.get<TransactionDto[]>(`${this.api}/transactions/account/${accountNumber}`);
  }

  getAllTransactions(): Observable<TransactionDto[]> {
    return this.http.get<TransactionDto[]>(`${this.api}/transactions/all`);
  }

  // --- Loans ---
  applyLoan(payload: { loanType: string; principalAmount: number; interestRate: number; tenureMonths: number }): Observable<LoanDto> {
    return this.http.post<LoanDto>(`${this.api}/loans/apply`, payload);
  }

  getMyLoans(): Observable<LoanDto[]> {
    return this.http.get<LoanDto[]>(`${this.api}/loans/my-loans`);
  }

  getAllLoans(): Observable<LoanDto[]> {
    return this.http.get<LoanDto[]>(`${this.api}/loans/all`);
  }

  updateLoanStatus(loanId: number, status: string): Observable<LoanDto> {
    return this.http.put<LoanDto>(`${this.api}/loans/${loanId}/status?status=${status}`, {});
  }

  // --- Management (RBAC) ---
  getCustomers(): Observable<CustomerDetailDto[]> {
    return this.http.get<CustomerDetailDto[]>(`${this.api}/management/customers`);
  }

  getCustomer360(customerId: number): Observable<CustomerDetailDto> {
    return this.http.get<CustomerDetailDto>(`${this.api}/management/customers/${customerId}/360`);
  }

  updateCustomer(customerId: number, payload: { city: string; address: string; kycStatus: string }): Observable<any> {
    return this.http.put(`${this.api}/management/customers/${customerId}`, payload);
  }

  getEmployees(): Observable<EmployeeDetailDto[]> {
    return this.http.get<EmployeeDetailDto[]>(`${this.api}/management/employees`);
  }

  updateEmployee(id: number, payload: { department: string; designation: string; salary: number; status: string }): Observable<any> {
    return this.http.put(`${this.api}/management/employees/${id}`, payload);
  }
}
