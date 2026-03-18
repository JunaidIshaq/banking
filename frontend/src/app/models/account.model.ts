// Account DTO from backend
export interface AccountDto {
  id?: string;
  accountNumber: string;
  accountHolderName: string;
  balance: number;
  currency: string;
  accountType: AccountType;
  status: AccountStatus;
  userId?: string;
  createdAt?: string;
  updatedAt?: string;
}

export enum AccountType {
  SAVINGS = 'SAVINGS',
  CHECKING = 'CHECKING',
  FIXED_DEPOSIT = 'FIXED_DEPOSIT',
  CURRENT = 'CURRENT'
}

export enum AccountStatus {
  PENDING = 'PENDING',
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE',
  BLOCKED = 'BLOCKED',
  CLOSED = 'CLOSED'
}

// Account creation request
export interface CreateAccountRequest {
  accountHolderName: string;
  accountType: AccountType;
  currency?: string;
  initialBalance?: number;
}

// Deposit/Withdraw request
export interface TransactionRequest {
  amount: number;
}
