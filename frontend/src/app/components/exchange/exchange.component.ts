import { Component, signal, computed, inject } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ExchangeService } from '../../services/exchange.service';
import { ExchangeRequest, ExchangeResponse } from '../../models/additional.models';

@Component({
  selector: 'app-exchange',
  standalone: true,
  imports: [CommonModule, FormsModule, CurrencyPipe],
  templateUrl: './exchange.component.html',
  styleUrls: ['./exchange.component.css']
})
export class ExchangeComponent {
  private exchangeService = inject(ExchangeService);

  // Computed signals
  loading = computed(() => this.exchangeService.isLoading());
  error = computed(() => this.exchangeService.error());

  // Form fields
  fromCurrency = 'USD';
  toCurrency = 'EUR';
  amount = 0;

  // Result
  exchangeResult = signal<ExchangeResponse | null>(null);
  showResult = signal(false);

  // Available currencies
  currencies = [
    { code: 'USD', name: 'US Dollar', symbol: '$' },
    { code: 'EUR', name: 'Euro', symbol: '€' },
    { code: 'GBP', name: 'British Pound', symbol: '£' },
    { code: 'JPY', name: 'Japanese Yen', symbol: '¥' },
    { code: 'CNY', name: 'Chinese Yuan', symbol: '¥' },
    { code: 'INR', name: 'Indian Rupee', symbol: '₹' },
    { code: 'AUD', name: 'Australian Dollar', symbol: 'A$' },
    { code: 'CAD', name: 'Canadian Dollar', symbol: 'C$' },
    { code: 'CHF', name: 'Swiss Franc', symbol: 'CHF' },
    { code: 'SGD', name: 'Singapore Dollar', symbol: 'S$' },
    { code: 'AED', name: 'UAE Dirham', symbol: 'د.إ' },
    { code: 'SAR', name: 'Saudi Riyal', symbol: '﷼' },
    { code: 'PKR', name: 'Pakistani Rupee', symbol: '₨' },
    { code: 'MXN', name: 'Mexican Peso', symbol: '$' },
    { code: 'BRL', name: 'Brazilian Real', symbol: 'R$' }
  ];

  isValidExchange(): boolean {
    return !!(
      this.fromCurrency &&
      this.toCurrency &&
      this.amount > 0 &&
      this.fromCurrency !== this.toCurrency
    );
  }

  exchange(): void {
    if (!this.isValidExchange()) return;

    const request: ExchangeRequest = {
      from: this.fromCurrency,
      to: this.toCurrency,
      amount: this.amount
    };

    this.exchangeService.exchange(request).subscribe({
      next: (response) => {
        this.exchangeResult.set(response);
        this.showResult.set(true);
      }
    });
  }

  swapCurrencies(): void {
    const temp = this.fromCurrency;
    this.fromCurrency = this.toCurrency;
    this.toCurrency = temp;
    this.showResult.set(false);
    this.exchangeResult.set(null);
  }

  getCurrencyName(code: string): string {
    return this.currencies.find(c => c.code === code)?.name || code;
  }

  getCurrencySymbol(code: string): string {
    return this.currencies.find(c => c.code === code)?.symbol || code;
  }

  reset(): void {
    this.amount = 0;
    this.showResult.set(false);
    this.exchangeResult.set(null);
  }

  clearError(): void {
    this.exchangeService.clearError();
  }

  getExchangeRate(): number {
    const result = this.exchangeResult();
    if (!result || this.amount <= 0) return 0;
    return result.result / this.amount;
  }
}
