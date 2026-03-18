import { Component, OnInit, signal, computed, inject } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CardService } from '../../services/card.service';
import { AccountService } from '../../services/account.service';
import { AuthService } from '../../services/auth.service';
import { CardDto, CardType, CardStatus, CardIssueRequest } from '../../models/additional.models';
import { AccountDto } from '../../models/account.model';

@Component({
  selector: 'app-cards',
  standalone: true,
  imports: [CommonModule, FormsModule, CurrencyPipe, DatePipe],
  templateUrl: './cards.component.html',
  styleUrls: ['./cards.component.css']
})
export class CardsComponent implements OnInit {
  private cardService = inject(CardService);
  private accountService = inject(AccountService);
  private authService = inject(AuthService);

  // Computed signals
  loading = computed(() => this.cardService.isLoading());
  error = computed(() => this.cardService.error());
  cards = computed(() => this.cardService.cards());
  accounts = computed(() => this.accountService.accounts());

  // Modal states
  showIssueCardModal = signal(false);
  showCardDetailsModal = signal(false);
  selectedCard = signal<CardDto | null>(null);

  // Form fields for issuing new card
  selectedAccountId = '';
  selectedCardType: CardType = CardType.DEBIT;
  creditLimit = 5000;
  cardholderName = '';

  // User ID for API calls
  userId = computed(() => this.authService.getCurrentUser()?.id || '');

  ngOnInit(): void {
    this.loadCards();
    this.loadAccounts();
  }

  loadCards(): void {
    const userId = this.userId();
    if (userId) {
      this.cardService.getUserCards(userId).subscribe();
    }
  }

  loadAccounts(): void {
    this.accountService.getAllAccounts().subscribe();
  }

  openIssueCardModal(): void {
    this.selectedAccountId = '';
    this.selectedCardType = CardType.DEBIT;
    this.creditLimit = 5000;
    this.cardholderName = '';
    this.showIssueCardModal.set(true);
  }

  closeIssueCardModal(): void {
    this.showIssueCardModal.set(false);
  }

  openCardDetailsModal(card: CardDto): void {
    this.selectedCard.set(card);
    this.showCardDetailsModal.set(true);
  }

  closeCardDetailsModal(): void {
    this.showCardDetailsModal.set(false);
    this.selectedCard.set(null);
  }

  isValidCardRequest(): boolean {
    return !!(
      this.selectedAccountId &&
      this.cardholderName &&
      (this.selectedCardType === CardType.DEBIT || this.creditLimit > 0)
    );
  }

  issueCard(): void {
    if (!this.isValidCardRequest()) return;

    const userId = this.userId();
    if (!userId) return;

    const request: CardIssueRequest = {
      accountId: this.selectedAccountId,
      cardType: this.selectedCardType,
      creditLimit: this.creditLimit,
      cardholderName: this.cardholderName
    };

    this.cardService.issueCard(request, userId).subscribe({
      next: () => {
        this.closeIssueCardModal();
        this.loadCards();
      }
    });
  }

  blockCard(card: CardDto): void {
    if (!card.id) return;

    const userId = this.userId();
    if (!userId) return;

    if (confirm('Are you sure you want to block this card? This action cannot be undone.')) {
      this.cardService.blockCard(card.id, userId).subscribe({
        next: () => {
          this.loadCards();
          if (this.selectedCard()?.id === card.id) {
            this.selectedCard.set({ ...card, status: CardStatus.BLOCKED });
          }
        }
      });
    }
  }

  getCardTypeIcon(type: CardType): string {
    switch (type) {
      case CardType.VISA:
      case CardType.CREDIT:
        return 'credit-card';
      case CardType.DEBIT:
        return 'bank-card';
      case CardType.MASTERCARD:
        return 'credit-card';
      case CardType.PREPAID:
        return 'wallet';
      default:
        return 'credit-card';
    }
  }

  getCardTypeClass(type: CardType): string {
    switch (type) {
      case CardType.VISA:
        return 'visa';
      case CardType.MASTERCARD:
        return 'mastercard';
      case CardType.DEBIT:
        return 'debit';
      case CardType.CREDIT:
        return 'credit';
      case CardType.PREPAID:
        return 'prepaid';
      default:
        return '';
    }
  }

  getCardStatusBadgeClass(status: CardStatus): string {
    switch (status) {
      case CardStatus.ACTIVE:
        return 'bg-success';
      case CardStatus.BLOCKED:
        return 'bg-danger';
      case CardStatus.EXPIRED:
        return 'bg-warning';
      case CardStatus.CANCELLED:
        return 'bg-secondary';
      default:
        return 'bg-light';
    }
  }

  formatCardNumber(cardNumber: string): string {
    if (!cardNumber) return '';
    // Show last 4 digits only for security
    return '**** **** **** ' + cardNumber.slice(-4);
  }

  getCardTypeOptions(): CardType[] {
    return [CardType.DEBIT, CardType.CREDIT, CardType.VISA, CardType.MASTERCARD, CardType.PREPAID];
  }

  clearError(): void {
    this.cardService.clearError();
  }
}
