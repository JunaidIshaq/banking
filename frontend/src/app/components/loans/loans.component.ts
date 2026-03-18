import { Component, OnInit, signal, computed, inject } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { LoanService } from '../../services/loan.service';
import { AccountService } from '../../services/account.service';
import { AuthService } from '../../services/auth.service';
import {
  LoanResponse,
  LoanType,
  LoanStatus,
  LoanApplicationRequest,
  LoanPaymentRequest,
  LoanPaymentResponse,
  PaymentStatus
} from '../../models/additional.models';
import { AccountDto } from '../../models/account.model';

@Component({
  selector: 'app-loans',
  standalone: true,
  imports: [CommonModule, FormsModule, CurrencyPipe, DatePipe],
  templateUrl: './loans.component.html',
  styleUrls: ['./loans.component.css']
})
export class LoansComponent implements OnInit {
  private loanService = inject(LoanService);
  private accountService = inject(AccountService);
  private authService = inject(AuthService);

  // Computed signals
  loading = computed(() => this.loanService.isLoading());
  error = computed(() => this.loanService.error());
  loans = computed(() => this.loanService.loans());
  activeLoans = computed(() => this.loanService.activeLoans());
  accounts = computed(() => this.accountService.accounts());

  // Tab state
  activeTab = signal<'active' | 'apply' | 'payments'>('active');

  // Modal states
  showApplyModal = signal(false);
  showPaymentModal = signal(false);
  showDetailsModal = signal(false);
  selectedLoan = signal<LoanResponse | null>(null);
  loanPayments = signal<LoanPaymentResponse[]>([]);

  // Form fields for loan application
  selectedAccountId = '';
  selectedLoanType: LoanType = LoanType.PERSONAL;
  principalAmount = 0;
  termMonths = 12;
  purpose = '';
  description = '';

  // Form fields for payment
  paymentAmount = 0;
  paymentMethod = 'ACCOUNT_TRANSFER';
  paymentNotes = '';

  // User ID
  userId = computed(() => this.authService.getCurrentUser()?.id || '');

  // Calculated values
  estimatedMonthlyPayment = computed(() => {
    if (this.principalAmount <= 0 || this.termMonths <= 0) return 0;
    // Simple calculation with estimated 10% annual interest
    const annualRate = 0.10;
    const monthlyRate = annualRate / 12;
    return (this.principalAmount * monthlyRate * Math.pow(1 + monthlyRate, this.termMonths)) /
           (Math.pow(1 + monthlyRate, this.termMonths) - 1);
  });

  totalEstimatedPayment = computed(() => {
    return this.estimatedMonthlyPayment() * this.termMonths;
  });

  ngOnInit(): void {
    this.loadLoans();
    this.loadAccounts();
  }

  loadLoans(): void {
    const userId = this.userId();
    if (userId) {
      this.loanService.getUserLoans(userId).subscribe();
    }
  }

  loadAccounts(): void {
    this.accountService.getAllAccounts().subscribe();
  }

  loadActiveLoans(): void {
    const userId = this.userId();
    if (userId) {
      this.loanService.getActiveLoans(userId).subscribe();
    }
  }

  openApplyModal(): void {
    this.selectedAccountId = '';
    this.selectedLoanType = LoanType.PERSONAL;
    this.principalAmount = 0;
    this.termMonths = 12;
    this.purpose = '';
    this.description = '';
    this.showApplyModal.set(true);
  }

  closeApplyModal(): void {
    this.showApplyModal.set(false);
  }

  openPaymentModal(loan: LoanResponse): void {
    this.selectedLoan.set(loan);
    this.paymentAmount = loan.monthlyPayment;
    this.paymentMethod = 'ACCOUNT_TRANSFER';
    this.paymentNotes = '';
    this.showPaymentModal.set(true);
  }

  closePaymentModal(): void {
    this.showPaymentModal.set(false);
    this.selectedLoan.set(null);
  }

  openDetailsModal(loan: LoanResponse): void {
    this.selectedLoan.set(loan);
    this.loadLoanPayments(loan.id);
    this.showDetailsModal.set(true);
  }

  closeDetailsModal(): void {
    this.showDetailsModal.set(false);
    this.selectedLoan.set(null);
    this.loanPayments.set([]);
  }

  loadLoanPayments(loanId: string): void {
    const userId = this.userId();
    if (userId) {
      this.loanService.getLoanPayments(loanId, userId).subscribe({
        next: (payments) => this.loanPayments.set(payments)
      });
    }
  }

  isValidLoanRequest(): boolean {
    return !!(
      this.selectedAccountId &&
      this.principalAmount >= 100 &&
      this.principalAmount <= 10000000 &&
      this.termMonths >= 1 &&
      this.termMonths <= 360
    );
  }

  isValidPayment(): boolean {
    const loan = this.selectedLoan();
    return !!(
      loan &&
      this.paymentAmount > 0 &&
      this.paymentAmount <= loan.remainingAmount
    );
  }

  applyForLoan(): void {
    if (!this.isValidLoanRequest()) return;

    const userId = this.userId();
    if (!userId) return;

    const request: LoanApplicationRequest = {
      accountId: this.selectedAccountId,
      loanType: this.selectedLoanType,
      principalAmount: this.principalAmount,
      termMonths: this.termMonths,
      purpose: this.purpose,
      description: this.description
    };

    this.loanService.applyForLoan(request, userId).subscribe({
      next: () => {
        this.closeApplyModal();
        this.loadLoans();
        this.activeTab.set('active');
      }
    });
  }

  makePayment(): void {
    if (!this.isValidPayment()) return;

    const loan = this.selectedLoan();
    if (!loan) return;

    const userId = this.userId();
    if (!userId) return;

    const request: LoanPaymentRequest = {
      loanId: loan.id,
      paymentAmount: this.paymentAmount,
      paymentMethod: this.paymentMethod,
      notes: this.paymentNotes
    };

    this.loanService.makePayment(request, userId).subscribe({
      next: () => {
        this.closePaymentModal();
        this.loadLoans();
        if (loan.id === this.selectedLoan()?.id) {
          this.loadLoanPayments(loan.id);
        }
      }
    });
  }

  getLoanTypeOptions(): LoanType[] {
    return [
      LoanType.PERSONAL,
      LoanType.HOME,
      LoanType.AUTO,
      LoanType.BUSINESS,
      LoanType.EDUCATION,
      LoanType.AGRICULTURAL,
      LoanType.GOLD,
      LoanType.CREDIT_CARD,
      LoanType.EMERGENCY,
      LoanType.MORTGAGE
    ];
  }

  getTermOptions(): number[] {
    return [6, 12, 24, 36, 48, 60, 120, 180, 240, 360];
  }

  getLoanStatusBadgeClass(status: LoanStatus): string {
    switch (status) {
      case LoanStatus.ACTIVE:
      case LoanStatus.DISBURSED:
        return 'bg-success';
      case LoanStatus.PENDING:
        return 'bg-warning';
      case LoanStatus.APPROVED:
        return 'bg-info';
      case LoanStatus.REJECTED:
      case LoanStatus.DEFAULTED:
      case LoanStatus.CANCELLED:
        return 'bg-danger';
      case LoanStatus.PAID_OFF:
        return 'bg-primary';
      default:
        return 'bg-secondary';
    }
  }

  getPaymentStatusBadgeClass(status: PaymentStatus): string {
    switch (status) {
      case PaymentStatus.COMPLETED:
        return 'bg-success';
      case PaymentStatus.PENDING:
        return 'bg-warning';
      case PaymentStatus.FAILED:
        return 'bg-danger';
      case PaymentStatus.REFUNDED:
        return 'bg-info';
      default:
        return 'bg-secondary';
    }
  }

  getProgressPercentage(loan: LoanResponse): number {
    if (loan.totalAmount <= 0) return 0;
    return Math.round((loan.paidAmount / loan.totalAmount) * 100);
  }

  formatLoanType(type: string): string {
    return type.charAt(0) + type.slice(1).toLowerCase().replace('_', ' ');
  }

  clearError(): void {
    this.loanService.clearError();
  }
}
