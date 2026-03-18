package com.banking.notification;

import com.banking.notification.entity.Notification;
import com.banking.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final NotificationRepository notificationRepository;

    @Override
    public void run(String... args) {
        if (notificationRepository.count() == 0) {
            log.info("Loading dummy data for notification-service...");
            List<Notification> notifications = Arrays.asList(
                // Notifications for John Doe (userId: 11111111)
                Notification.builder()
                    .userId(UUID.randomUUID())
                    .type("TRANSACTION_ALERT")
                    .channel("SMS")
                    .recipient("+1234567890")
                    .subject("Transaction Alert")
                    .message("A withdrawal of $500.00 was made from your account ending in 1111")
                    .status("SENT")
                    .sentAt(LocalDateTime.now().minusHours(2))
                    .build(),
                Notification.builder()
                    .userId(UUID.randomUUID())
                    .type("ACCOUNT_BALANCE")
                    .channel("EMAIL")
                    .recipient("john.doe@email.com")
                    .subject("Account Balance Update")
                    .message("Your current account balance is $10,500.00")
                    .status("SENT")
                    .sentAt(LocalDateTime.now().minusDays(1))
                    .build(),
                Notification.builder()
                    .userId(UUID.randomUUID())
                    .type("LOAN_APPROVAL")
                    .channel("EMAIL")
                    .recipient("john.doe@email.com")
                    .subject("Loan Approved")
                    .message("Your personal loan application for $50,000 has been approved")
                    .status("SENT")
                    .sentAt(LocalDateTime.now().minusDays(5))
                    .build(),
                    
                // Notifications for Jane Smith (userId: 22222222)
                Notification.builder()
                    .userId(UUID.randomUUID())
                    .type("CARD_PURCHASE")
                    .channel("SMS")
                    .recipient("+1234567891")
                    .subject("Card Purchase Alert")
                    .message("A purchase of $150.00 was made at Amazon using your card ending in 3333")
                    .status("SENT")
                    .sentAt(LocalDateTime.now().minusHours(5))
                    .build(),
                Notification.builder()
                    .userId(UUID.randomUUID())
                    .type("SECURITY_ALERT")
                    .channel("EMAIL")
                    .recipient("jane.smith@email.com")
                    .subject("Security Alert")
                    .message("A new device was used to access your account")
                    .status("SENT")
                    .sentAt(LocalDateTime.now().minusDays(2))
                    .build(),
                Notification.builder()
                    .userId(UUID.randomUUID())
                    .type("MORTGAGE_PAYMENT")
                    .channel("EMAIL")
                    .recipient("jane.smith@email.com")
                    .subject("Mortgage Payment Reminder")
                    .message("Your mortgage payment of $2,400.00 is due in 5 days")
                    .status("SENT")
                    .sentAt(LocalDateTime.now().minusDays(3))
                    .build(),
                    
                // Notifications for Bob Wilson (userId: 33333333)
                Notification.builder()
                    .userId(UUID.randomUUID())
                    .type("DEPOSIT_ALERT")
                    .channel("SMS")
                    .recipient("+1234567892")
                    .subject("Deposit Alert")
                    .message("A deposit of $2,000.00 was made to your account")
                    .status("SENT")
                    .sentAt(LocalDateTime.now().minusHours(10))
                    .build(),
                Notification.builder()
                    .userId(UUID.randomUUID())
                    .type("TRANSACTION_ALERT")
                    .channel("EMAIL")
                    .recipient("bob.wilson@email.com")
                    .subject("Transfer Completed")
                    .message("Your transfer of $500.00 to account ending in 4444 was successful")
                    .status("SENT")
                    .sentAt(LocalDateTime.now().minusDays(1))
                    .build(),
                    
                // Notifications for Alice Johnson (userId: 44444444)
                Notification.builder()
                    .userId(UUID.randomUUID())
                    .type("LOAN_INSTALLMENT")
                    .channel("SMS")
                    .recipient("+1234567893")
                    .subject("Loan Payment Reminder")
                    .message("Your loan payment of $2,538.00 is due tomorrow")
                    .status("SENT")
                    .sentAt(LocalDateTime.now().minusHours(1))
                    .build(),
                Notification.builder()
                    .userId(UUID.randomUUID())
                    .type("ACCOUNT_BALANCE")
                    .channel("EMAIL")
                    .recipient("alice.johnson@email.com")
                    .subject("Low Balance Alert")
                    .message("Your account balance is below $1,000.00. Current balance: $750.00")
                    .status("SENT")
                    .sentAt(LocalDateTime.now().minusHours(6))
                    .build(),
                    
                // Notifications for Charlie Brown (userId: 55555555) - Inactive user
                Notification.builder()
                    .userId(UUID.randomUUID())
                    .type("CARD_BLOCKED")
                    .channel("SMS")
                    .recipient("+1234567894")
                    .subject("Card Blocked")
                    .message("Your card ending in 6666 has been blocked due to suspicious activity")
                    .status("SENT")
                    .sentAt(LocalDateTime.now().minusDays(7))
                    .build(),
                    
                // Notifications for Diana Prince (userId: 66666666)
                Notification.builder()
                    .userId(UUID.randomUUID())
                    .type("TRANSFER_ALERT")
                    .channel("EMAIL")
                    .recipient("diana.prince@email.com")
                    .subject("Incoming Transfer")
                    .message("You received a transfer of $5,000.00 from Bob Wilson")
                    .status("SENT")
                    .sentAt(LocalDateTime.now().minusHours(8))
                    .build(),
                Notification.builder()
                    .userId(UUID.randomUUID())
                    .type("CARD_EXPIRY")
                    .channel("EMAIL")
                    .recipient("diana.prince@email.com")
                    .subject("Card Expiring Soon")
                    .message("Your card ending in 7777 will expire in 30 days")
                    .status("SENT")
                    .sentAt(LocalDateTime.now().minusDays(4))
                    .build(),
                    
                // Pending notification
                Notification.builder()
                    .userId(UUID.randomUUID())
                    .type("LOAN_APPLICATION")
                    .channel("EMAIL")
                    .recipient("edward.norton@email.com")
                    .subject("Loan Application Received")
                    .message("We have received your loan application. It is currently being processed.")
                    .status("PENDING")
                    .build(),
                    
                // Notifications for Fiona Gallagher (userId: 88888888)
                Notification.builder()
                    .userId(UUID.randomUUID())
                    .type("PAYMENT_REMINDER")
                    .channel("SMS")
                    .recipient("+1234567896")
                    .subject("Bill Payment Reminder")
                    .message("Your credit card payment of $595.00 is due in 3 days")
                    .status("SENT")
                    .sentAt(LocalDateTime.now().minusHours(12))
                    .build(),
                Notification.builder()
                    .userId(UUID.randomUUID())
                    .type("CARD_ACTIVATED")
                    .channel("EMAIL")
                    .recipient("fiona.gallagher@email.com")
                    .subject("Card Activated")
                    .message("Your new card ending in 9999 has been activated successfully")
                    .status("SENT")
                    .sentAt(LocalDateTime.now().minusDays(6))
                    .build(),
                    
                // Failed notification
                Notification.builder()
                    .userId(UUID.randomUUID())
                    .type("SECURITY_ALERT")
                    .channel("SMS")
                    .recipient("+1234567897")
                    .subject("Failed Login Attempt")
                    .message("There was a failed login attempt on your account from IP 192.168.1.1")
                    .status("FAILED")
                    .build()
            );
            
            notificationRepository.saveAll(notifications);
            log.info("Successfully loaded {} notifications", notifications.size());
        } else {
            log.info("Notifications already exist in database, skipping data load");
        }
    }
}
