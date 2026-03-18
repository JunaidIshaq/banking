// Login Request
export interface LoginRequest {
  username: string;
  password: string;
}

// Login Response
export interface LoginResponse {
  token: string;
  username: string;
  role: string;
  expiresIn: number;
}

// User DTO from backend
export interface UserDto {
  id?: string;
  username: string;
  email: string;
  firstName: string;
  lastName: string;
  phoneNumber?: string;
  role?: UserRole;
  status?: UserStatus;
  createdAt?: string;
  updatedAt?: string;
}

export enum UserRole {
  CUSTOMER = 'CUSTOMER',
  STAFF = 'STAFF',
  ADMIN = 'ADMIN'
}

export enum UserStatus {
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE',
  LOCKED = 'LOCKED',
  SUSPENDED = 'SUSPENDED'
}

// Register Request
export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  phoneNumber?: string;
}
