// ==================== CARD MODELS ====================

export interface CardDto {
  id?: string;
  cardNumber: string;
  userId?: string;
  accountId?: string;
  cardType: CardType;
  status: CardStatus;
  cardholderName: string;
  expiryDate: string;
  creditLimit?: number;
  availableBalance?: number;
  usedBalance?: number;
  issueDate?: string;
  createdAt?: string;
  updatedAt?: string;
}

export enum CardType {
  VISA = 'VISA',
  DEBIT = 'DEBIT',
  CREDIT = 'CREDIT',
  MASTERCARD = 'MASTERCARD',
  PREPAID = 'PREPAID'
}

export enum CardStatus {
  ACTIVE = 'ACTIVE',
  BLOCKED = 'BLOCKED',
  EXPIRED = 'EXPIRED',
  CANCELLED = 'CANCELLED'
}

export interface CardIssueRequest {
  accountId: string;
  cardType: CardType;
  creditLimit: number;
  cardholderName: string;
}

// ==================== LOAN MODELS ====================

export interface LoanResponse {
  id: string;
  loanNumber: string;
  userId: string;
  accountId: string;
  loanType: LoanType;
  principalAmount: number;
  interestRate: number;
  termMonths: number;
  monthlyPayment: number;
  totalAmount: number;
  paidAmount: number;
  remainingAmount: number;
  status: LoanStatus;
  applicationDate: string;
  approvalDate?: string;
  disbursementDate?: string;
  startDate?: string;
  endDate?: string;
  purpose?: string;
  description?: string;
  createdAt?: string;
  updatedAt?: string;
}

export enum LoanType {
  PERSONAL = 'PERSONAL',
  HOME = 'HOME',
  AUTO = 'AUTO',
  BUSINESS = 'BUSINESS',
  EDUCATION = 'EDUCATION',
  AGRICULTURAL = 'AGRICULTURAL',
  GOLD = 'GOLD',
  CREDIT_CARD = 'CREDIT_CARD',
  EMERGENCY = 'EMERGENCY',
  MORTGAGE = 'MORTGAGE'
}

export enum LoanStatus {
  PENDING = 'PENDING',
  APPROVED = 'APPROVED',
  REJECTED = 'REJECTED',
  DISBURSED = 'DISBURSED',
  ACTIVE = 'ACTIVE',
  PAID_OFF = 'PAID_OFF',
  DEFAULTED = 'DEFAULTED',
  CANCELLED = 'CANCELLED'
}

export interface LoanApplicationRequest {
  accountId: string;
  loanType: LoanType;
  principalAmount: number;
  termMonths: number;
  purpose?: string;
  description?: string;
}

export interface LoanPaymentRequest {
  loanId: string;
  paymentAmount: number;
  paymentMethod?: string;
  notes?: string;
}

export interface LoanPaymentResponse {
  id: string;
  paymentNumber: string;
  loanId: string;
  paymentAmount: number;
  principalAmount: number;
  interestAmount: number;
  paymentDate: string;
  status: PaymentStatus;
  remainingBalance: number;
  paymentMethod?: string;
  transactionId?: string;
  notes?: string;
  createdAt?: string;
}

export enum PaymentStatus {
  PENDING = 'PENDING',
  COMPLETED = 'COMPLETED',
  FAILED = 'FAILED',
  REFUNDED = 'REFUNDED'
}

// ==================== NOTIFICATION MODELS ====================

export interface NotificationDto {
  id: string;
  userId?: string;
  type: string;
  channel: string;
  recipient: string;
  subject?: string;
  message: string;
  status: NotificationStatus;
  sentAt?: string;
  createdAt?: string;
}

export enum NotificationStatus {
  SENT = 'SENT',
  FAILED = 'FAILED',
  PENDING = 'PENDING'
}

export interface NotificationRequest {
  type: string;
  channel: string;
  recipient: string;
  subject?: string;
  message: string;
}

// ==================== EXCHANGE MODELS ====================

export interface ExchangeRequest {
  from: string;
  to: string;
  amount: number;
}

export interface ExchangeResponse {
  result: number;
}

// ==================== STATEMENT MODELS ====================

export interface StatementRequest {
  accountId: string;
  accountNumber: string;
  startDate: string;
  endDate: string;
  statementType?: StatementType;
}

export interface StatementResponse {
  id: string;
  accountId: string;
  accountNumber: string;
  statementType: StatementType;
  startDate: string;
  endDate: string;
  generatedAt: string;
  totalCredits: number;
  totalDebits: number;
  openingBalance: number;
  closingBalance: number;
  transactions: StatementTransaction[];
}

export enum StatementType {
  SUMMARY = 'SUMMARY',
  DETAILED = 'DETAILED',
  MINI = 'MINI'
}

export interface StatementTransaction {
  id: string;
  date: string;
  description: string;
  debit?: number;
  credit?: number;
  balance: number;
  reference?: string;
}
