import { Component, OnInit, signal, computed, inject } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { StatementService } from '../../services/statement.service';
import { AccountService } from '../../services/account.service';
import { StatementRequest, StatementResponse, StatementType } from '../../models/additional.models';
import { AccountDto } from '../../models/account.model';

@Component({
  selector: 'app-statements',
  standalone: true,
  imports: [CommonModule, FormsModule, CurrencyPipe, DatePipe],
  templateUrl: './statements.component.html',
  styleUrls: ['./statements.component.css']
})
export class StatementsComponent implements OnInit {
  private statementService = inject(StatementService);
  private accountService = inject(AccountService);

  // Computed signals
  loading = computed(() => this.statementService.isLoading());
  error = computed(() => this.statementService.error());
  statements = computed(() => this.statementService.statements());
  selectedStatement = computed(() => this.statementService.selectedStatement());
  accounts = computed(() => this.accountService.accounts());

  // Form fields
  selectedAccountId = '';
  selectedAccountNumber = '';
  startDate = '';
  endDate = '';
  statementType: StatementType = StatementType.DETAILED;

  // Default dates (last 30 days)
  defaultStartDate = '';
  defaultEndDate = '';

  ngOnInit(): void {
    // Set default dates (last 30 days)
    const today = new Date();
    const thirtyDaysAgo = new Date();
    thirtyDaysAgo.setDate(today.getDate() - 30);

    this.defaultEndDate = today.toISOString().split('T')[0];
    this.defaultStartDate = thirtyDaysAgo.toISOString().split('T')[0];
    this.startDate = this.defaultStartDate;
    this.endDate = this.defaultEndDate;

    this.loadAccounts();
    this.loadStatements();
  }

  loadAccounts(): void {
    this.accountService.getAllAccounts().subscribe({
      next: () => {
        const accounts = this.accounts();
        if (accounts.length > 0 && accounts[0].id) {
          this.loadStatementsForAccount(accounts[0].id);
        }
      }
    });
  }

  loadStatements(): void {
    if (this.selectedAccountId) {
      this.statementService.getStatementsByAccountId(this.selectedAccountId).subscribe();
    } else {
      // Load all statements for all accounts
      const accounts = this.accounts();
      const firstAccount = accounts[0];
      if (firstAccount && firstAccount.id) {
        this.loadStatementsForAccount(firstAccount.id);
      }
    }
  }

  loadStatementsForAccount(accountId: string): void {
    this.statementService.getStatementsByAccountId(accountId).subscribe();
  }

  onAccountChange(): void {
    const account = this.accounts().find(a => a.id === this.selectedAccountId);
    if (account && account.id) {
      this.selectedAccountNumber = account.accountNumber;
      this.loadStatementsForAccount(account.id);
    }
  }

  isValidStatementRequest(): boolean {
    return !!(
      this.selectedAccountId &&
      this.selectedAccountNumber &&
      this.startDate &&
      this.endDate &&
      new Date(this.startDate) < new Date(this.endDate)
    );
  }

  generateStatement(): void {
    if (!this.isValidStatementRequest()) return;

    const request: StatementRequest = {
      accountId: this.selectedAccountId,
      accountNumber: this.selectedAccountNumber,
      startDate: this.startDate,
      endDate: this.endDate,
      statementType: this.statementType
    };

    this.statementService.generateStatement(request).subscribe({
      next: () => {
        this.loadStatements();
      }
    });
  }

  getStatementsByDateRange(): void {
    if (!this.selectedAccountId || !this.startDate || !this.endDate) return;

    this.statementService.getStatementsByDateRange(
      this.selectedAccountId,
      this.startDate,
      this.endDate
    ).subscribe();
  }

  viewStatement(statement: StatementResponse): void {
    this.statementService.setSelectedStatement(statement);
  }

  closeStatementDetails(): void {
    this.statementService.setSelectedStatement(null);
  }

  getStatementTypeOptions(): StatementType[] {
    return [StatementType.SUMMARY, StatementType.DETAILED, StatementType.MINI];
  }

  formatStatementType(type: StatementType): string {
    return type.charAt(0) + type.slice(1).toLowerCase();
  }

  formatDate(dateString: string): string {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    });
  }

  getPositiveBalance(balance: number): string {
    return balance >= 0 ? 'text-success' : 'text-danger';
  }

  clearError(): void {
    this.statementService.clearError();
  }
}
