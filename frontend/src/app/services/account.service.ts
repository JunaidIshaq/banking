import { Injectable, signal, computed } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, catchError, tap, throwError, BehaviorSubject } from 'rxjs';
import { environment } from '../../environments/environment';
import { AccountDto, CreateAccountRequest, TransactionRequest, AccountType } from '../models/account.model';

@Injectable({
  providedIn: 'root'
})
export class AccountService {
  private readonly API_URL = `${environment.apiUrl}/api/accounts`;

  // Reactive state
  private _loading = signal<boolean>(false);
  private _error = signal<string | null>(null);
  private _accounts = signal<AccountDto[]>([]);
  private _selectedAccount = signal<AccountDto | null>(null);

  // Public computed signals
  readonly isLoading = computed(() => this._loading());
  readonly accounts = computed(() => this._accounts());
  readonly selectedAccount = computed(() => this._selectedAccount());
  readonly error = computed(() => this._error());

  constructor(private http: HttpClient) {}

  /**
   * Get all accounts
   */
  getAllAccounts(): Observable<AccountDto[]> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.get<AccountDto[]>(this.API_URL).pipe(
      tap(accounts => {
        this._loading.set(false);
        this._accounts.set(accounts);
      }),
      catchError((error: HttpErrorResponse) => {
        this._loading.set(false);
        const errorMessage = this.extractErrorMessage(error);
        this._error.set(errorMessage);
        return throwError(() => new Error(errorMessage));
      })
    );
  }

  /**
   * Get accounts by user ID
   */
  getAccountsByUserId(userId: string): Observable<AccountDto[]> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.get<AccountDto[]>(`${this.API_URL}/user/${userId}`).pipe(
      tap(accounts => {
        this._loading.set(false);
        this._accounts.set(accounts);
      }),
      catchError((error: HttpErrorResponse) => {
        this._loading.set(false);
        const errorMessage = this.extractErrorMessage(error);
        this._error.set(errorMessage);
        return throwError(() => new Error(errorMessage));
      })
    );
  }

  /**
   * Get account by ID
   */
  getAccountById(id: string): Observable<AccountDto> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.get<AccountDto>(`${this.API_URL}/${id}`).pipe(
      tap(account => {
        this._loading.set(false);
        this._selectedAccount.set(account);
      }),
      catchError((error: HttpErrorResponse) => {
        this._loading.set(false);
        const errorMessage = this.extractErrorMessage(error);
        this._error.set(errorMessage);
        return throwError(() => new Error(errorMessage));
      })
    );
  }

  /**
   * Get account by account number
   */
  getAccountByNumber(accountNumber: string): Observable<AccountDto> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.get<AccountDto>(`${this.API_URL}/number/${accountNumber}`).pipe(
      tap(account => {
        this._loading.set(false);
        this._selectedAccount.set(account);
      }),
      catchError((error: HttpErrorResponse) => {
        this._loading.set(false);
        const errorMessage = this.extractErrorMessage(error);
        this._error.set(errorMessage);
        return throwError(() => new Error(errorMessage));
      })
    );
  }

  /**
   * Create a new account
   */
  createAccount(account: CreateAccountRequest): Observable<AccountDto> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.post<AccountDto>(this.API_URL, account).pipe(
      tap(createdAccount => {
        this._loading.set(false);
        this._accounts.update(accounts => [...accounts, createdAccount]);
      }),
      catchError((error: HttpErrorResponse) => {
        this._loading.set(false);
        const errorMessage = this.extractErrorMessage(error);
        this._error.set(errorMessage);
        return throwError(() => new Error(errorMessage));
      })
    );
  }

  /**
   * Deposit money into account
   */
  deposit(accountNumber: string, amount: number): Observable<AccountDto> {
    this._loading.set(true);
    this._error.set(null);

    const request: TransactionRequest = { amount };

    return this.http.post<AccountDto>(`${this.API_URL}/${accountNumber}/deposit`, request).pipe(
      tap(updatedAccount => {
        this._loading.set(false);
        this.updateAccountInList(updatedAccount);
        this._selectedAccount.set(updatedAccount);
      }),
      catchError((error: HttpErrorResponse) => {
        this._loading.set(false);
        const errorMessage = this.extractErrorMessage(error);
        this._error.set(errorMessage);
        return throwError(() => new Error(errorMessage));
      })
    );
  }

  /**
   * Withdraw money from account
   */
  withdraw(accountNumber: string, amount: number): Observable<AccountDto> {
    this._loading.set(true);
    this._error.set(null);

    const request: TransactionRequest = { amount };

    return this.http.post<AccountDto>(`${this.API_URL}/${accountNumber}/withdraw`, request).pipe(
      tap(updatedAccount => {
        this._loading.set(false);
        this.updateAccountInList(updatedAccount);
        this._selectedAccount.set(updatedAccount);
      }),
      catchError((error: HttpErrorResponse) => {
        this._loading.set(false);
        const errorMessage = this.extractErrorMessage(error);
        this._error.set(errorMessage);
        return throwError(() => new Error(errorMessage));
      })
    );
  }

  /**
   * Update account
   */
  updateAccount(id: string, account: Partial<AccountDto>): Observable<AccountDto> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.put<AccountDto>(`${this.API_URL}/${id}`, account).pipe(
      tap(updatedAccount => {
        this._loading.set(false);
        this.updateAccountInList(updatedAccount);
      }),
      catchError((error: HttpErrorResponse) => {
        this._loading.set(false);
        const errorMessage = this.extractErrorMessage(error);
        this._error.set(errorMessage);
        return throwError(() => new Error(errorMessage));
      })
    );
  }

  /**
   * Delete account
   */
  deleteAccount(id: string): Observable<void> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.delete<void>(`${this.API_URL}/${id}`).pipe(
      tap(() => {
        this._loading.set(false);
        this._accounts.update(accounts => accounts.filter(a => a.id !== id));
      }),
      catchError((error: HttpErrorResponse) => {
        this._loading.set(false);
        const errorMessage = this.extractErrorMessage(error);
        this._error.set(errorMessage);
        return throwError(() => new Error(errorMessage));
      })
    );
  }

  /**
   * Set selected account
   */
  setSelectedAccount(account: AccountDto | null): void {
    this._selectedAccount.set(account);
  }

  /**
   * Clear error
   */
  clearError(): void {
    this._error.set(null);
  }

  /**
   * Update account in local list
   */
  private updateAccountInList(updatedAccount: AccountDto): void {
    this._accounts.update(accounts =>
      accounts.map(a => a.accountNumber === updatedAccount.accountNumber ? updatedAccount : a)
    );
  }

  /**
   * Extract error message from HTTP error response
   */
  private extractErrorMessage(error: HttpErrorResponse): string {
    if (error.error?.message) {
      return error.error.message;
    }

    switch (error.status) {
      case 400:
        return 'Invalid request. Please check your input.';
      case 401:
        return 'Please login to continue.';
      case 403:
        return 'Access denied.';
      case 404:
        return 'Account not found.';
      case 422:
        return error.error?.error || 'Validation error.';
      case 500:
        return 'Server error. Please try again later.';
      case 0:
        return 'Unable to connect to server.';
      default:
        return error.message || 'An unexpected error occurred.';
    }
  }
}
