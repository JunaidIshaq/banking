import { Injectable, signal, computed } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { Observable, catchError, tap, throwError, BehaviorSubject } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  LoanResponse,
  LoanApplicationRequest,
  LoanPaymentRequest,
  LoanPaymentResponse
} from '../models/additional.models';

@Injectable({
  providedIn: 'root'
})
export class LoanService {
  private readonly API_URL = `${environment.apiUrl}/api/loans`;

  // Reactive state
  private _loading = signal<boolean>(false);
  private _error = signal<string | null>(null);
  private _loans = signal<LoanResponse[]>([]);
  private _activeLoans = signal<LoanResponse[]>([]);
  private _selectedLoan = signal<LoanResponse | null>(null);
  private _loanPayments = signal<LoanPaymentResponse[]>([]);

  // Public computed signals
  readonly isLoading = computed(() => this._loading());
  readonly loans = computed(() => this._loans());
  readonly activeLoans = computed(() => this._activeLoans());
  readonly selectedLoan = computed(() => this._selectedLoan());
  readonly loanPayments = computed(() => this._loanPayments());
  readonly error = computed(() => this._error());

  // Observable for components that need reactive updates
  private loanStateSubject = new BehaviorSubject<LoanResponse[]>([]);
  loanState$ = this.loanStateSubject.asObservable();

  constructor(private http: HttpClient) {}

  /**
   * Get all loans for the current user
   */
  getUserLoans(userId: string): Observable<LoanResponse[]> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.get<LoanResponse[]>(this.API_URL, { headers: this.getUserHeader(userId) }).pipe(
      tap(loans => {
        this._loading.set(false);
        this._loans.set(loans);
        this.loanStateSubject.next(loans);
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
   * Get active loans for the current user
   */
  getActiveLoans(userId: string): Observable<LoanResponse[]> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.get<LoanResponse[]>(`${this.API_URL}/active`, { headers: this.getUserHeader(userId) }).pipe(
      tap(loans => {
        this._loading.set(false);
        this._activeLoans.set(loans);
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
   * Get a specific loan by ID
   */
  getLoan(loanId: string, userId: string): Observable<LoanResponse> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.get<LoanResponse>(`${this.API_URL}/${loanId}`, { headers: this.getUserHeader(userId) }).pipe(
      tap(loan => {
        this._loading.set(false);
        this._selectedLoan.set(loan);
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
   * Apply for a new loan
   */
  applyForLoan(request: LoanApplicationRequest, userId: string): Observable<LoanResponse> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.post<LoanResponse>(`${this.API_URL}/apply`, request, { headers: this.getUserHeader(userId) }).pipe(
      tap(loan => {
        this._loading.set(false);
        this._loans.update(loans => [...loans, loan]);
        this.loanStateSubject.next(this._loans());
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
   * Make a loan payment
   */
  makePayment(request: LoanPaymentRequest, userId: string): Observable<LoanPaymentResponse> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.post<LoanPaymentResponse>(`${this.API_URL}/payments`, request, { headers: this.getUserHeader(userId) }).pipe(
      tap(payment => {
        this._loading.set(false);
        this._loanPayments.update(payments => [...payments, payment]);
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
   * Get loan payments
   */
  getLoanPayments(loanId: string, userId: string): Observable<LoanPaymentResponse[]> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.get<LoanPaymentResponse[]>(`${this.API_URL}/${loanId}/payments`, { headers: this.getUserHeader(userId) }).pipe(
      tap(payments => {
        this._loading.set(false);
        this._loanPayments.set(payments);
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
   * Approve a loan (admin/staff only)
   */
  approveLoan(loanId: string, approvedBy: string): Observable<LoanResponse> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.post<LoanResponse>(`${this.API_URL}/${loanId}/approve`, {}, { headers: this.getUserHeader(approvedBy) }).pipe(
      tap(loan => {
        this._loading.set(false);
        this._loans.update(loans => loans.map(l => l.id === loan.id ? loan : l));
        this.loanStateSubject.next(this._loans());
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
   * Disburse a loan (admin/staff only)
   */
  disburseLoan(loanId: string): Observable<LoanResponse> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.post<LoanResponse>(`${this.API_URL}/${loanId}/disburse`, {}).pipe(
      tap(loan => {
        this._loading.set(false);
        this._loans.update(loans => loans.map(l => l.id === loan.id ? loan : l));
        this.loanStateSubject.next(this._loans());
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
   * Set selected loan
   */
  setSelectedLoan(loan: LoanResponse | null): void {
    this._selectedLoan.set(loan);
  }

  /**
   * Clear error
   */
  clearError(): void {
    this._error.set(null);
  }

  /**
   * Get user ID header for requests
   */
  private getUserHeader(userId: string): HttpHeaders {
    return new HttpHeaders().set('X-User-Id', userId);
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
        return 'Invalid loan request. Please check your input.';
      case 401:
        return 'Please login to continue.';
      case 403:
        return 'Access denied.';
      case 404:
        return 'Loan not found.';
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
