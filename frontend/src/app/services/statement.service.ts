import { Injectable, signal, computed } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, catchError, tap, throwError, BehaviorSubject } from 'rxjs';
import { environment } from '../../environments/environment';
import { StatementRequest, StatementResponse } from '../models/additional.models';

@Injectable({
  providedIn: 'root'
})
export class StatementService {
  private readonly API_URL = `${environment.apiUrl}/api/statements`;

  // Reactive state
  private _loading = signal<boolean>(false);
  private _error = signal<string | null>(null);
  private _statements = signal<StatementResponse[]>([]);
  private _selectedStatement = signal<StatementResponse | null>(null);

  // Public computed signals
  readonly isLoading = computed(() => this._loading());
  readonly statements = computed(() => this._statements());
  readonly selectedStatement = computed(() => this._selectedStatement());
  readonly error = computed(() => this._error());

  // Observable for components that need reactive updates
  private statementStateSubject = new BehaviorSubject<StatementResponse[]>([]);
  statementState$ = this.statementStateSubject.asObservable();

  constructor(private http: HttpClient) {}

  /**
   * Generate a new account statement
   */
  generateStatement(request: StatementRequest): Observable<StatementResponse> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.post<StatementResponse>(this.API_URL, request).pipe(
      tap(statement => {
        this._loading.set(false);
        this._statements.update(statements => [...statements, statement]);
        this.statementStateSubject.next(this._statements());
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
   * Get statement by ID
   */
  getStatementById(statementId: string): Observable<StatementResponse> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.get<StatementResponse>(`${this.API_URL}/${statementId}`).pipe(
      tap(statement => {
        this._loading.set(false);
        this._selectedStatement.set(statement);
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
   * Get all statements for an account
   */
  getStatementsByAccountId(accountId: string): Observable<StatementResponse[]> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.get<StatementResponse[]>(`${this.API_URL}/account/${accountId}`).pipe(
      tap(statements => {
        this._loading.set(false);
        this._statements.set(statements);
        this.statementStateSubject.next(statements);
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
   * Get statements for an account within a date range
   */
  getStatementsByDateRange(accountId: string, startDate: string, endDate: string): Observable<StatementResponse[]> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.get<StatementResponse[]>(`${this.API_URL}/account/${accountId}/date-range`, {
      params: { startDate, endDate }
    }).pipe(
      tap(statements => {
        this._loading.set(false);
        this._statements.set(statements);
        this.statementStateSubject.next(statements);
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
   * Generate statement with query parameters (alternative endpoint)
   */
  generateStatementWithParams(
    accountId: string,
    accountNumber: string,
    startDate: string,
    endDate: string,
    statementType?: string
  ): Observable<StatementResponse> {
    this._loading.set(true);
    this._error.set(null);

    let params: any = { accountId, accountNumber, startDate, endDate };
    if (statementType) {
      params.statementType = statementType;
    }

    return this.http.post<StatementResponse>(`${this.API_URL}/generate`, null, { params }).pipe(
      tap(statement => {
        this._loading.set(false);
        this._statements.update(statements => [...statements, statement]);
        this.statementStateSubject.next(this._statements());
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
   * Set selected statement
   */
  setSelectedStatement(statement: StatementResponse | null): void {
    this._selectedStatement.set(statement);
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
        return 'Invalid statement request. Please check your input.';
      case 401:
        return 'Please login to continue.';
      case 403:
        return 'Access denied.';
      case 404:
        return 'Statement not found.';
      case 500:
        return 'Server error. Please try again later.';
      case 0:
        return 'Unable to connect to server.';
      default:
        return error.message || 'An unexpected error occurred.';
    }
  }
}
