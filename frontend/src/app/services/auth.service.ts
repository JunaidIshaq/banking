import { Injectable, signal, computed } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, catchError, tap, throwError, BehaviorSubject } from 'rxjs';
import { environment } from '../../environments/environment';
import { LoginRequest, LoginResponse, UserDto, RegisterRequest } from '../models/auth.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly API_URL = `${environment.apiUrl}/api/auth`;

  // Signals for reactive state management
  private _isAuthenticated = signal<boolean>(this.hasValidToken());
  private _currentUser = signal<UserDto | null>(this.getUserFromStorage());
  private _loading = signal<boolean>(false);
  private _error = signal<string | null>(null);

  // Public computed signals
  readonly isAuthenticatedSignal = computed(() => this._isAuthenticated());
  readonly currentUser = computed(() => this._currentUser());
  readonly isLoading = computed(() => this._loading());
  readonly authError = computed(() => this._error());

  // Observable for components that need reactive updates
  private authStateSubject = new BehaviorSubject<boolean>(this._isAuthenticated());
  authState$ = this.authStateSubject.asObservable();

  constructor(
    private http: HttpClient,
    private router: Router
  ) {
    // Check token validity on service initialization
    this.validateTokenOnStartup();
  }

  /**
   * Login user with username and password
   */
  login(credentials: LoginRequest): Observable<LoginResponse> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.post<LoginResponse>(`${this.API_URL}/login`, credentials, {withCredentials : true}).pipe(
      tap(response => {
        this._loading.set(false);
        this.handleLoginSuccess(response);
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
   * Register a new user
   */
  register(userData: RegisterRequest): Observable<UserDto> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.post<UserDto>(`${this.API_URL}/register`, userData).pipe(
      tap(() => {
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
   * Logout user and clear tokens
   */
  logout(): void {
    localStorage.removeItem('auth_token');
    localStorage.removeItem('auth_user');
    localStorage.removeItem('token_expiry');

    this._isAuthenticated.set(false);
    this._currentUser.set(null);
    this._error.set(null);
    this.authStateSubject.next(false);
  }

  /**
   * Get JWT token from storage
   */
  getToken(): string | null {
    return localStorage.getItem('auth_token');
  }

  /**
   * Check if user is authenticated
   */
  isAuthenticated(): boolean {
    return this._isAuthenticated();
  }

  /**
   * Get current user
   */
  getCurrentUser(): UserDto | null {
    return this._currentUser();
  }

  /**
   * Get username from token/user data
   */
  getUsername(): string {
    const user = this._currentUser();
    return user?.username || 'User';
  }

  /**
   * Check if token is expired
   */
  private isTokenExpired(): boolean {
    const expiry = localStorage.getItem('token_expiry');
    if (!expiry) return true;

    const expiryDate = new Date(expiry);
    return expiryDate <= new Date();
  }

  /**
   * Check if a valid token exists
   */
  private hasValidToken(): boolean {
    const token = this.getToken();
    if (!token) return false;

    return !this.isTokenExpired();
  }

  /**
   * Handle successful login
   */
  private handleLoginSuccess(response: LoginResponse): void {
    if (!response) {
      return;
    }

    // Calculate expiry time (default to 24 hours if not provided)
    const expiresIn = response.expiresIn || 86400;
    const expiryDate = new Date();
    expiryDate.setSeconds(expiryDate.getSeconds() + expiresIn);

    // Store token and user info
    localStorage.setItem('auth_token', response.token);
    localStorage.setItem('token_expiry', expiryDate.toISOString());

    // Create basic user object from login response
    const user: UserDto = {
      username: response.username || '',
      email: '',
      firstName: '',
      lastName: '',
      role: (response.role || 'CUSTOMER') as any
    };

    localStorage.setItem('auth_user', JSON.stringify(user));

    // Update signals
    this._isAuthenticated.set(true);
    this._currentUser.set(user);
    this.authStateSubject.next(true);
  }

  /**
   * Get user from localStorage
   */
  private getUserFromStorage(): UserDto | null {
    const userData = localStorage.getItem('auth_user');
    if (userData) {
      try {
        return JSON.parse(userData);
      } catch {
        return null;
      }
    }
    return null;
  }

  /**
   * Validate token on startup
   */
  private validateTokenOnStartup(): void {
    if (this.hasValidToken()) {
      this._isAuthenticated.set(true);
      this.authStateSubject.next(true);
    } else {
      this.logout();
    }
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
        return 'Invalid username or password.';
      case 403:
        return 'Access denied. You do not have permission.';
      case 404:
        return 'Resource not found.';
      case 500:
        return 'Server error. Please try again later.';
      case 0:
        return 'Unable to connect to server. Please check if backend is running.';
      default:
        return error.message || 'An unexpected error occurred.';
    }
  }
}
