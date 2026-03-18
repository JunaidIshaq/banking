import { Injectable, signal, computed } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, catchError, tap, throwError } from 'rxjs';
import { environment } from '../../environments/environment';
import { ExchangeRequest, ExchangeResponse } from '../models/additional.models';

@Injectable({
  providedIn: 'root'
})
export class ExchangeService {
  private readonly API_URL = `${environment.apiUrl}/api/exchange`;

  // Reactive state
  private _loading = signal<boolean>(false);
  private _error = signal<string | null>(null);

  // Public computed signals
  readonly isLoading = computed(() => this._loading());
  readonly error = computed(() => this._error());

  constructor(private http: HttpClient) {}

  /**
   * Exchange currency
   */
  exchange(request: ExchangeRequest): Observable<ExchangeResponse> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.post<ExchangeResponse>(this.API_URL, request).pipe(
      tap(response => {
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
        return 'Invalid exchange request. Please check your input.';
      case 404:
        return 'Currency not found.';
      case 500:
        return 'Server error. Please try again later.';
      case 0:
        return 'Unable to connect to server.';
      default:
        return error.message || 'An unexpected error occurred.';
    }
  }
}
