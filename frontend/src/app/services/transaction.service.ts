import {computed, Injectable, signal} from '@angular/core';
import {HttpClient, HttpErrorResponse} from '@angular/common/http';
import {catchError, Observable, tap, throwError} from 'rxjs';
import {environment} from '../../environments/environment';
import {TransactionDto, TransactionType, TransferRequest} from '../models/transaction.model';

@Injectable({
  providedIn: 'root'
})
export class TransactionService {
  private readonly API_URL = `${environment.apiUrl}/api/transactions`;

  // Reactive state
  private _loading = signal<boolean>(false);
  private _error = signal<string | null>(null);
  private _transactions = signal<TransactionDto[]>([]);
  private _transferLoading = signal<boolean>(false);

  // Public computed signals
  readonly isLoading = computed(() => this._loading());
  readonly transactions = computed(() => this._transactions());
  readonly error = computed(() => this._error());
  readonly transferLoading = computed(() => this._transferLoading());

  constructor(private http: HttpClient) {}

  /**
   * Get all transactions
   */
  getAllTransactions(): Observable<TransactionDto[]> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.get<TransactionDto[]>(this.API_URL).pipe(
      tap(transactions => {
        this._loading.set(false);
        this._transactions.set(transactions);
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
   * Get transactions by account number
   */
  getTransactionsByAccountNumber(accountNumber: string): Observable<TransactionDto[]> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.get<TransactionDto[]>(`${this.API_URL}/account/${accountNumber}`).pipe(
      tap(transactions => {
        this._loading.set(false);
        this._transactions.set(transactions);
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
   * Get transaction by ID
   */
  getTransactionById(id: number): Observable<TransactionDto> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.get<TransactionDto>(`${this.API_URL}/${id}`).pipe(
      tap(transaction => {
        this._loading.set(false);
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
   * Transfer funds between accounts
   */
  transfer(transferRequest: TransferRequest): Observable<TransactionDto> {
    this._transferLoading.set(true);
    this._error.set(null);

    // Create transaction for withdrawal from source account
    const withdrawalTransaction: TransactionDto = {
      accountNumber: transferRequest.fromAccountNumber,
      type: TransactionType.TRANSFER,
      amount: transferRequest.amount,
      description: `Transfer to ${transferRequest.toAccountNumber}: ${transferRequest.description || ''}`,
      status: 'PENDING' as any
    };

    return this.http.post<TransactionDto>(this.API_URL, withdrawalTransaction).pipe(
      tap(transaction => {
        this._transferLoading.set(false);
        this._transactions.update(transactions => [transaction, ...transactions]);
      }),
      catchError((error: HttpErrorResponse) => {
        this._transferLoading.set(false);
        const errorMessage = this.extractErrorMessage(error);
        this._error.set(errorMessage);
        return throwError(() => new Error(errorMessage));
      })
    );
  }

  /**
   * Get recent transactions (last N transactions)
   */
  getRecentTransactions(count: number = 5): TransactionDto[] {
    const transactions = this._transactions();
    return transactions.slice(0, count);
  }

  /**
   * Filter transactions by type
   */
  filterByType(type: TransactionType): TransactionDto[] {
    return this._transactions().filter(t => t.type === type);
  }

  /**
   * Clear transactions list
   */
  clearTransactions(): void {
    this._transactions.set([]);
  }

  /**
   * Clear error
   */
  clearError(): void {
    this._error.set(null);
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
        return 'Invalid transfer request. Please check details.';
      case 401:
        return 'Please login to continue.';
      case 403:
        return 'Access denied.';
      case 404:
        return 'Transaction or account not found.';
      case 422:
        return error.error?.error || 'Insufficient funds or invalid account.';
      case 500:
        return 'Server error. Please try again later.';
      case 0:
        return 'Unable to connect to server.';
      default:
        return error.message || 'An unexpected error occurred.';
    }
  }
}
