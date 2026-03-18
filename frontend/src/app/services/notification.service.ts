import { Injectable, signal, computed } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { Observable, catchError, tap, throwError, BehaviorSubject } from 'rxjs';
import { environment } from '../../environments/environment';
import { NotificationDto, NotificationRequest } from '../models/additional.models';

@Injectable({
  providedIn: 'root'
})
export class NotificationService {
  private readonly API_URL = `${environment.apiUrl}/api/notifications`;

  // Reactive state
  private _loading = signal<boolean>(false);
  private _error = signal<string | null>(null);
  private _notifications = signal<NotificationDto[]>([]);

  // Public computed signals
  readonly isLoading = computed(() => this._loading());
  readonly notifications = computed(() => this._notifications());
  readonly error = computed(() => this._error());

  // Observable for components that need reactive updates
  private notificationStateSubject = new BehaviorSubject<NotificationDto[]>([]);
  notificationState$ = this.notificationStateSubject.asObservable();

  constructor(private http: HttpClient) {}

  /**
   * Send a notification
   */
  sendNotification(request: NotificationRequest, userId: string): Observable<NotificationDto> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.post<NotificationDto>(this.API_URL, request, { headers: this.getUserHeader(userId) }).pipe(
      tap(notification => {
        this._loading.set(false);
        this._notifications.update(notifications => [notification, ...notifications]);
        this.notificationStateSubject.next(this._notifications());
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
   * Get user ID header for requests
   */
  private getUserHeader(userId: string): HttpHeaders {
    return new HttpHeaders().set('X-User-Id', userId);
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
        return 'Invalid notification request. Please check your input.';
      case 401:
        return 'Please login to continue.';
      case 403:
        return 'Access denied.';
      case 500:
        return 'Server error. Please try again later.';
      case 0:
        return 'Unable to connect to server.';
      default:
        return error.message || 'An unexpected error occurred.';
    }
  }
}
