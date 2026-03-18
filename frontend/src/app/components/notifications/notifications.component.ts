import { Component, signal, computed, inject } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { NotificationService } from '../../services/notification.service';
import { AuthService } from '../../services/auth.service';
import { NotificationRequest, NotificationDto, NotificationStatus } from '../../models/additional.models';

@Component({
  selector: 'app-notifications',
  standalone: true,
  imports: [CommonModule, FormsModule, DatePipe],
  templateUrl: './notifications.component.html',
  styleUrls: ['./notifications.component.css']
})
export class NotificationsComponent {
  private notificationService = inject(NotificationService);
  private authService = inject(AuthService);

  // Computed signals
  loading = computed(() => this.notificationService.isLoading());
  error = computed(() => this.notificationService.error());
  notifications = computed(() => this.notificationService.notifications());

  // Form fields
  recipient = '';
  subject = '';
  message = '';
  notificationType = 'GENERAL';
  channel = 'EMAIL';

  // UI state
  showSendForm = signal(true);

  // User ID
  userId = computed(() => this.authService.getCurrentUser()?.id || '');

  // Notification types and channels
  notificationTypes = [
    { value: 'GENERAL', label: 'General' },
    { value: 'ALERT', label: 'Alert' },
    { value: 'TRANSACTION', label: 'Transaction' },
    { value: 'SECURITY', label: 'Security' },
    { value: 'PROMOTIONAL', label: 'Promotional' },
    { value: 'REMINDER', label: 'Reminder' }
  ];

  channels = [
    { value: 'EMAIL', label: 'Email' },
    { value: 'SMS', label: 'SMS' },
    { value: 'PUSH', label: 'Push Notification' }
  ];

  isValidNotification(): boolean {
    return !!(
      this.recipient &&
      this.message &&
      this.notificationType &&
      this.channel
    );
  }

  sendNotification(): void {
    if (!this.isValidNotification()) return;

    const request: NotificationRequest = {
      type: this.notificationType,
      channel: this.channel,
      recipient: this.recipient,
      subject: this.subject,
      message: this.message
    };

    const userId = this.userId();
    if (!userId) return;

    this.notificationService.sendNotification(request, userId).subscribe({
      next: () => {
        this.resetForm();
      }
    });
  }

  resetForm(): void {
    this.recipient = '';
    this.subject = '';
    this.message = '';
    this.notificationType = 'GENERAL';
    this.channel = 'EMAIL';
  }

  toggleView(): void {
    this.showSendForm.update(v => !v);
  }

  getStatusBadgeClass(status: NotificationStatus): string {
    switch (status) {
      case NotificationStatus.SENT:
        return 'bg-success';
      case NotificationStatus.PENDING:
        return 'bg-warning';
      case NotificationStatus.FAILED:
        return 'bg-danger';
      default:
        return 'bg-secondary';
    }
  }

  formatDate(dateString: string): string {
    return new Date(dateString).toLocaleString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  clearError(): void {
    this.notificationService.clearError();
  }
}
