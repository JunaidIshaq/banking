import { Component, OnInit, signal, computed, inject } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AccountService } from '../../services/account.service';
import { TransactionService } from '../../services/transaction.service';
import { AuthService } from '../../services/auth.service';
import { AccountDto, AccountType } from '../../models/account.model';
import { TransactionDto, TransactionType, TransactionStatus } from '../../models/transaction.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule, CurrencyPipe, DatePipe],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  private accountService = inject(AccountService);
  private transactionService = inject(TransactionService);
  private authService = inject(AuthService);

  // Signals
  loading = computed(() => this.accountService.isLoading());
  error = computed(() => this.accountService.error());
  accounts = computed(() => this.accountService.accounts());
  selectedAccount = computed(() => this.accountService.selectedAccount());
  transactionLoading = signal(false);

  // Modal states
  showDepositModal = signal(false);
  showWithdrawModal = signal(false);
  modalAccount = signal<AccountDto | null>(null);
  transactionAmount = 0;

  // Data
  today = new Date();
  username = computed(() => this.authService.getUsername());
  recentTransactions = signal<TransactionDto[]>([]);

  ngOnInit(): void {
    this.loadAccounts();
  }

  loadAccounts(): void {
    this.accountService.getAllAccounts().subscribe({
      next: (accounts) => {
        console.log('Accounts loaded:', accounts);
        // Load recent transactions after accounts are loaded
        if (accounts.length > 0) {
          this.loadRecentTransactions();
        }
      },
      error: (err) => {
        console.error('Error loading accounts:', err);
      }
    });
  }

  loadRecentTransactions(): void {
    const accounts = this.accounts();
    console.log('Loading transactions for accounts:', accounts);
    if (accounts.length > 0 && accounts[0].accountNumber) {
      this.transactionService.getTransactionsByAccountNumber(accounts[0].accountNumber).subscribe({
        next: (transactions) => {
          console.log('Transactions loaded:', transactions);
          this.recentTransactions.set(transactions.slice(0, 5));
        },
        error: (err) => {
          console.error('Error loading transactions:', err);
        }
      });
    }
  }

  selectAccount(account: AccountDto): void {
    this.accountService.setSelectedAccount(account);
    this.transactionService.getTransactionsByAccountNumber(account.accountNumber).subscribe({
      next: (transactions) => {
        this.recentTransactions.set(transactions.slice(0, 5));
      }
    });
  }

  openDepositModal(account: AccountDto): void {
    this.modalAccount.set(account);
    this.transactionAmount = 0;
    this.showDepositModal.set(true);
  }

  openWithdrawModal(account: AccountDto): void {
    this.modalAccount.set(account);
    this.transactionAmount = 0;
    this.showWithdrawModal.set(true);
  }

  closeModals(): void {
    this.showDepositModal.set(false);
    this.showWithdrawModal.set(false);
    this.modalAccount.set(null);
    this.transactionAmount = 0;
  }

  deposit(): void {
    const account = this.modalAccount();
    if (!account || this.transactionAmount <= 0) return;

    this.transactionLoading.set(true);
    this.accountService.deposit(account.accountNumber, this.transactionAmount).subscribe({
      next: () => {
        this.transactionLoading.set(false);
        this.closeModals();
        this.loadAccounts();
      },
      error: () => {
        this.transactionLoading.set(false);
      }
    });
  }

  withdraw(): void {
    const account = this.modalAccount();
    if (!account || this.transactionAmount <= 0) return;

    this.transactionLoading.set(true);
    this.accountService.withdraw(account.accountNumber, this.transactionAmount).subscribe({
      next: () => {
        this.transactionLoading.set(false);
        this.closeModals();
        this.loadAccounts();
      },
      error: () => {
        this.transactionLoading.set(false);
      }
    });
  }

  getStatusBadgeClass(status: string): string {
    switch (status) {
      case 'ACTIVE': return 'bg-success';
      case 'INACTIVE': return 'bg-secondary';
      case 'BLOCKED': return 'bg-warning';
      case 'CLOSED': return 'bg-danger';
      default: return 'bg-light';
    }
  }

  getTransactionBadgeClass(type: string): string {
    switch (type) {
      case 'DEPOSIT': return 'bg-success';
      case 'WITHDRAWAL': return 'bg-danger';
      case 'TRANSFER': return 'bg-primary';
      case 'PAYMENT': return 'bg-info';
      default: return 'bg-light';
    }
  }

  getTransactionStatusBadgeClass(status: string): string {
    switch (status) {
      case 'COMPLETED': return 'bg-success';
      case 'PENDING': return 'bg-warning';
      case 'FAILED': return 'bg-danger';
      case 'CANCELLED': return 'bg-secondary';
      default: return 'bg-light';
    }
  }

  formatTransactionType(type: string): string {
    return type.charAt(0) + type.slice(1).toLowerCase();
  }
}
