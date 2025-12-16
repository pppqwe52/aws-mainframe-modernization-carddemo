/**
 * Authentication-related TypeScript type definitions
 * 
 * This file defines the core types for user authentication,
 * corresponding to the backend API contracts and JWT token structure.
 * 
 * Requirements: 1.1, 1.6
 */

/**
 * User information stored in application state
 * Corresponds to JWT token payload and backend UserSecurity entity
 */
export interface User {
  /** User ID (max 8 characters, uppercase alphanumeric) */
  userId: string;
  
  /** User's display name (first name) */
  userName: string;
  
  /** User type: 'A' for Admin, 'U' for regular User */
  userType: 'A' | 'U';
}

/**
 * Sign-in request payload
 * Sent to POST /api/auth/signin endpoint
 */
export interface SigninRequest {
  /** User ID (max 8 characters) */
  userId: string;
  
  /** Password (max 8 characters) */
  password: string;
}

/**
 * Sign-in response from backend
 * Received from POST /api/auth/signin endpoint on successful authentication
 */
export interface SigninResponse {
  /** JWT token for subsequent authenticated requests */
  token: string;
  
  /** User ID */
  userId: string;
  
  /** User's display name */
  userName: string;
  
  /** User type: 'A' for Admin, 'U' for regular User */
  userType: 'A' | 'U';
}

/**
 * Generic API response wrapper
 * All backend API endpoints return data in this standardized format
 * 
 * @template T - The type of data contained in the response
 */
export interface ApiResponse<T> {
  /** Indicates whether the request was successful */
  success: boolean;
  
  /** Human-readable message describing the result */
  message: string;
  
  /** The actual response data (null for error responses) */
  data: T | null;
  
  /** Optional error code for failed requests */
  errorCode?: string;
  
  /** ISO 8601 timestamp of when the response was generated */
  timestamp: string;
}
