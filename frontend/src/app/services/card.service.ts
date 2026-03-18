import { Injectable, signal, computed } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { Observable, catchError, tap, throwError, BehaviorSubject } from 'rxjs';
import { environment } from '../../environments/environment';
import { CardDto, CardIssueRequest } from '../models/additional.models';

@Injectable({
  providedIn: 'root'
})
export class CardService {
  private readonly API_URL = `${environment.apiUrl}/api/cards`;

  // Reactive state
  private _loading = signal<boolean>(false);
  private _error = signal<string | null>(null);
  private _cards = signal<CardDto[]>([]);
  private _selectedCard = signal<CardDto | null>(null);

  // Public computed signals
  readonly isLoading = computed(() => this._loading());
  readonly cards = computed(() => this._cards());
  readonly selectedCard = computed(() => this._selectedCard());
  readonly error = computed(() => this._error());

  // Observable for components that need reactive updates
  private cardStateSubject = new BehaviorSubject<CardDto[]>([]);
  cardState$ = this.cardStateSubject.asObservable();

  constructor(private http: HttpClient) {}

  /**
   * Get all cards for the current user
   */
  getUserCards(userId: string): Observable<CardDto[]> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.get<CardDto[]>(this.API_URL, { headers: this.getUserHeader(userId) }).pipe(
      tap(cards => {
        this._loading.set(false);
        this._cards.set(cards);
        this.cardStateSubject.next(cards);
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
   * Get a specific card by ID
   */
  getCard(cardId: string, userId: string): Observable<CardDto> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.get<CardDto>(`${this.API_URL}/${cardId}`, { headers: this.getUserHeader(userId) }).pipe(
      tap(card => {
        this._loading.set(false);
        this._selectedCard.set(card);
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
   * Issue a new card
   */
  issueCard(request: CardIssueRequest, userId: string): Observable<CardDto> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.post<CardDto>(`${this.API_URL}/issue`, request, { headers: this.getUserHeader(userId) }).pipe(
      tap(card => {
        this._loading.set(false);
        this._cards.update(cards => [...cards, card]);
        this.cardStateSubject.next(this._cards());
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
   * Block a card
   */
  blockCard(cardId: string, userId: string): Observable<CardDto> {
    this._loading.set(true);
    this._error.set(null);

    return this.http.post<CardDto>(`${this.API_URL}/${cardId}/block`, {}, { headers: this.getUserHeader(userId) }).pipe(
      tap(card => {
        this._loading.set(false);
        this._cards.update(cards => cards.map(c => c.id === card.id ? card : c));
        this.cardStateSubject.next(this._cards());
        if (this._selectedCard()?.id === card.id) {
          this._selectedCard.set(card);
        }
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
   * Set selected card
   */
  setSelectedCard(card: CardDto | null): void {
    this._selectedCard.set(card);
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
        return 'Invalid request. Please check your input.';
      case 401:
        return 'Please login to continue.';
      case 403:
        return 'Access denied.';
      case 404:
        return 'Card not found.';
      case 500:
        return 'Server error. Please try again later.';
      case 0:
        return 'Unable to connect to server.';
      default:
        return error.message || 'An unexpected error occurred.';
    }
  }
}
