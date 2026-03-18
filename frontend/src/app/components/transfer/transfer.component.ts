import { Component, OnInit, signal, computed, inject } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AccountService } from '../../services/account.service';
import { TransactionService } from '../../services/transaction.service';
import { AccountDto } from '../../models/account.model';
import { TransferRequest } from '../../models/transaction.model';

@Component({
  selector: 'app-transfer',
  standalone: true,
  imports: [CommonModule, FormsModule, CurrencyPipe],
  templateUrl: './transfer.component.html',
  styleUrls: ['./transfer.component.css']
})
export class TransferComponent implements OnInit {
  private accountService = inject(AccountService);
  private transactionService = inject(TransactionService);
  private router = inject(Router);

  // Form fields
  fromAccountNumber = '';
  toAccountNumber = '';
  amount = 0;
  description = '';
  currency = 'USD';
  maxTransferLimit = 100000;

  // UI states
  showSuccess = signal(false);
  transferLoading = signal(false);

  // Computed
  loading = computed(() => this.accountService.isLoading());
  error = computed(() => this.accountService.error() || this.transactionService.error());
  accounts = computed(() => this.accountService.accounts());

  fromAccount = computed(() => {
    return this.accounts().find(a => a.accountNumber === this.fromAccountNumber);
  });

  ngOnInit(): void {
    this.loadAccounts();
  }

  loadAccounts(): void {
    this.accountService.getAllAccounts().subscribe();
  }

  isValidTransfer(): boolean {
    const fromAcc = this.fromAccount();
    return !!(
      this.fromAccountNumber &&
      this.toAccountNumber &&
      this.amount > 0 &&
      fromAcc &&
      this.amount <= fromAcc.balance &&
      this.fromAccountNumber !== this.toAccountNumber &&
      this.amount <= this.maxTransferLimit
    );
  }

  clearError(): void {
    this.accountService.clearError();
    this.transactionService.clearError();
  }

  onSubmit(): void {
    if (!this.isValidTransfer()) return;

    this.transferLoading.set(true);
    this.clearError();

    const transferRequest: TransferRequest = {
      fromAccountNumber: this.fromAccountNumber,
      toAccountNumber: this.toAccountNumber,
      amount: this.amount,
      description: this.description
    };

    this.transactionService.transfer(transferRequest).subscribe({
      next: () => {
        this.transferLoading.set(false);
        this.showSuccess.set(true);
        this.loadAccounts(); // Refresh account balances
      },
      error: () => {
        this.transferLoading.set(false);
      }
    });
  }

  resetForm(): void {
    this.showSuccess.set(false);
    this.fromAccountNumber = '';
    this.toAccountNumber = '';
    this.amount = 0;
    this.description = '';
  }
}
