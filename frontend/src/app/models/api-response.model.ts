// Error Response from backend
export interface ErrorResponse {
  status: number;
  error: string;
  message: string;
  path: string;
  timestamp: string;
}

// API Result wrapper for type-safe responses
export interface ApiResult<T> {
  success: boolean;
  data?: T;
  error?: ErrorResponse;
}

// Loading state
export interface LoadingState {
  loading: boolean;
  error: string | null;
}
