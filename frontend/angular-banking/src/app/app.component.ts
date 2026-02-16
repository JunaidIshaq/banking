import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { BankingApiService } from './services/banking-api.service';
import { Account } from './models/account.model';
import { Transaction } from './models/transaction.model';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent implements OnInit {
  accounts: Account[] = [];
  transactions: Transaction[] = [];
  loadError?: string;

  constructor(private readonly bankingApiService: BankingApiService) {}

  ngOnInit(): void {
    this.bankingApiService.getAccounts().subscribe({
      next: (accounts) => (this.accounts = accounts),
      error: () => (this.loadError = 'Unable to load accounts from the API gateway.')
    });

    this.bankingApiService.getTransactions().subscribe({
      next: (transactions) => (this.transactions = transactions),
      error: () => (this.loadError = 'Unable to load transactions from the API gateway.')
    });
  }
}
