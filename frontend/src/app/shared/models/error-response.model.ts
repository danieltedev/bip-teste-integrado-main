export interface ErrorResponse {
  status: number;
  message: string;
  details?: string;
  timestamp: string;
  path: string;
}
