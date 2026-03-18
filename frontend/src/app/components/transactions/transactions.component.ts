import { Component, OnInit, signal, computed, inject } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AccountService } from '../../services/account.service';
import { TransactionService } from '../../services/transaction.service';
import { TransactionDto, TransactionType, TransactionStatus } from '../../models/transaction.model';
import { AccountDto } from '../../models/account.model';

@Component({
  selector: 'app-transactions',
  standalone: true,
  imports: [CommonModule, FormsModule, CurrencyPipe, DatePipe],
  templateUrl: './transactions.component.html',
  styleUrls: ['./transactions.component.css']
})
export class TransactionsComponent implements OnInit {
  private accountService = inject(AccountService);
  private transactionService = inject(TransactionService);

  // Filters
  selectedAccountNumber = '';
  selectedType: TransactionType | '' = '';

  // All transactions
  allTransactions = signal<TransactionDto[]>([]);
  filteredTransactions = signal<TransactionDto[]>([]);

  // Computed
  loading = computed(() => this.transactionService.isLoading());
  error = computed(() => this.transactionService.error());
  accounts = computed(() => this.accountService.accounts());

  totalDeposits = computed(() =>
    this.filteredTransactions()
      .filter(t => t.type === 'DEPOSIT')
      .reduce((sum, t) => sum + t.amount, 0)
  );

  totalWithdrawals = computed(() =>
    this.filteredTransactions()
      .filter(t => t.type === 'WITHDRAWAL' || t.type === 'TRANSFER')
      .reduce((sum, t) => sum + t.amount, 0)
  );

  netChange = computed(() => this.totalDeposits() - this.totalWithdrawals());

  ngOnInit(): void {
    this.loadAccounts();
    this.loadTransactions();
  }

  loadAccounts(): void {
    this.accountService.getAllAccounts().subscribe();
  }

  loadTransactions(): void {
    this.transactionService.getAllTransactions().subscribe({
      next: (transactions) => {
        this.allTransactions.set(transactions);
        this.filterTransactions();
      }
    });
  }

  onAccountChange(): void {
    this.filterTransactions();
  }

  filterTransactions(): void {
    let filtered = this.allTransactions();

    if (this.selectedAccountNumber) {
      filtered = filtered.filter(t => t.accountNumber === this.selectedAccountNumber);
    }

    if (this.selectedType) {
      filtered = filtered.filter(t => t.type === this.selectedType);
    }

    // Sort by date (newest first)
    filtered = [...filtered].sort((a, b) =>
      new Date(b.createdAt || 0).getTime() - new Date(a.createdAt || 0).getTime()
    );

    this.filteredTransactions.set(filtered);
  }

  getTypeBadgeClass(type: string): string {
    switch (type) {
      case 'DEPOSIT': return 'bg-success';
      case 'WITHDRAWAL': return 'bg-danger';
      case 'TRANSFER': return 'bg-primary';
      case 'PAYMENT': return 'bg-info';
      case 'REFUND': return 'bg-warning';
      default: return 'bg-secondary';
    }
  }

  getStatusBadgeClass(status: string): string {
    switch (status) {
      case 'COMPLETED': return 'bg-success';
      case 'PENDING': return 'bg-warning';
      case 'FAILED': return 'bg-danger';
      case 'CANCELLED': return 'bg-secondary';
      default: return 'bg-light';
    }
  }

  formatType(type: string): string {
    return type.charAt(0) + type.slice(1).toLowerCase();
  }
}
