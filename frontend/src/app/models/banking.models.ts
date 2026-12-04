export interface AuthResponse {
  userId: number;
  username: string;
  fullName: string;
  email: string;
  role: 'ROLE_MANAGER' | 'ROLE_EMPLOYEE' | 'ROLE_CUSTOMER';
  token: string;
  customerId?: number;
  employeeId?: number;
  accountNumber?: string;
}

export interface AccountDto {
  id: number;
  customerId: number;
  accountNumber: string;
  accountType: string;
  ifscCode: string;
  balance: number;
  dailyLimit: number;
  cardFrozen: boolean;
  status: string;
}

export interface TransactionDto {
  id: number;
  referenceId: string;
  fromAccountNumber?: string;
  toAccountNumber?: string;
  txnType: string;
  transferMode: string;
  amount: number;
  balanceAfter: number;
  remarks: string;
  initiatedByEmail: string;
  createdAt: string;
}

export interface LoanDto {
  id: number;
  customerId: number;
  loanType: string;
  principalAmount: number;
  interestRate: number;
  tenureMonths: number;
  monthlyEmi: number;
  status: string;
  appliedAt: string;
}

export interface EmployeeDetailDto {
  id: number;
  userId: number;
  employeeCode: string;
  fullName: string;
  email: string;
  phone: string;
  department: string;
  designation: string;
  salary: number;
  branchCode: string;
  status: string;
}

export interface CustomerDetailDto {
  id: number;
  userId: number;
  fullName: string;
  email: string;
  phone: string;
  pan: string;
  city: string;
  address: string;
  kycStatus: string;
  accounts: AccountDto[];
}
