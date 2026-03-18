import { Component } from '@angular/core';
 import { RouterOutlet, RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';
import { Router, NavigationEnd } from '@angular/router';
import { filter } from 'rxjs/operators';
import { AuthService } from './services/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterModule],
  templateUrl: './app.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent {
  isLoggedIn = false;
  showNavbar = false;

  constructor(
    private authService: AuthService,
    private router: Router
  ) {
    this.authService.authState$.subscribe((isAuth: boolean) => {
      this.isLoggedIn = isAuth;
      this.showNavbar = isAuth;
    });

    this.router.events.pipe(
      filter(event => event instanceof NavigationEnd)
    ).subscribe(() => {
      this.isLoggedIn = this.authService.isAuthenticated();
      this.showNavbar = this.isLoggedIn && this.router.url !== '/login' && this.router.url !== '/register';
    });
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
