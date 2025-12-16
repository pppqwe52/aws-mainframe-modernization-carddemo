/**
 * App Component - Main Application Router
 * 
 * This component configures the application routing and implements
 * protected routes that require authentication.
 * 
 * Requirements: 1.7, 1.8, 4.1
 * 
 * Features:
 * - Public route: /signin (SignonPage)
 * - Protected route: /dashboard (DashboardPage)
 * - Automatic redirect to /signin for unauthenticated users
 * - Automatic redirect to /dashboard for authenticated users on /signin
 * - 404 handling with redirect to appropriate page
 * 
 * Properties validated:
 * - Property 5: 使用者類型導航 (User type navigation)
 */

import React from 'react';
import { Routes, Route, Navigate, useLocation } from 'react-router-dom';
import SignonPage from './pages/SignonPage';
import DashboardPage from './pages/DashboardPage';
import { useAuthStore } from './stores/authStore';

/**
 * ProtectedRoute Component
 * 
 * A wrapper component that protects routes requiring authentication.
 * If the user is not authenticated, they are redirected to the signin page.
 * 
 * Property 5: 使用者類型導航
 * Validates: Requirements 1.7, 1.8
 * 
 * @param children - The protected component to render if authenticated
 * @returns The protected component or a redirect to signin
 * 
 * @example
 * ```tsx
 * <Route path="/dashboard" element={
 *   <ProtectedRoute>
 *     <DashboardPage />
 *   </ProtectedRoute>
 * } />
 * ```
 */
const ProtectedRoute: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const { isAuthenticated } = useAuthStore();
  const location = useLocation();

  if (!isAuthenticated) {
    // Redirect to signin page, preserving the attempted location
    // so we can redirect back after successful authentication
    return <Navigate to="/signin" state={{ from: location }} replace />;
  }

  return <>{children}</>;
};

/**
 * PublicRoute Component
 * 
 * A wrapper component for public routes (like signin) that redirects
 * authenticated users to the dashboard.
 * 
 * This prevents authenticated users from accessing the signin page
 * and automatically redirects them to their appropriate dashboard.
 * 
 * Property 5: 使用者類型導航
 * Validates: Requirements 1.7, 1.8
 * 
 * @param children - The public component to render if not authenticated
 * @returns The public component or a redirect to dashboard
 * 
 * @example
 * ```tsx
 * <Route path="/signin" element={
 *   <PublicRoute>
 *     <SignonPage />
 *   </PublicRoute>
 * } />
 * ```
 */
const PublicRoute: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const { isAuthenticated } = useAuthStore();
  const location = useLocation();

  if (isAuthenticated) {
    // Get the location they were trying to access before being redirected to signin
    const from = (location.state as any)?.from?.pathname || '/dashboard';
    
    // Redirect authenticated users to dashboard or their intended destination
    // Property 5: User type navigation - both admin and regular users go to dashboard
    return <Navigate to={from} replace />;
  }

  return <>{children}</>;
};

/**
 * App Component
 * 
 * Main application component that configures all routes.
 * 
 * Routes:
 * - / : Redirects to /signin (unauthenticated) or /dashboard (authenticated)
 * - /signin : Public signin page (redirects to /dashboard if authenticated)
 * - /dashboard : Protected dashboard page (requires authentication)
 * - * : Catch-all for 404s, redirects to appropriate page
 * 
 * Requirements: 1.7, 1.8, 4.1
 * 
 * @returns The configured application router
 */
const App: React.FC = () => {
  const { isAuthenticated } = useAuthStore();

  return (
    <Routes>
      {/* Root route - redirect based on authentication status */}
      <Route 
        path="/" 
        element={
          <Navigate 
            to={isAuthenticated ? "/dashboard" : "/signin"} 
            replace 
          />
        } 
      />

      {/* Public signin route */}
      <Route 
        path="/signin" 
        element={
          <PublicRoute>
            <SignonPage />
          </PublicRoute>
        } 
      />

      {/* Protected dashboard route */}
      <Route 
        path="/dashboard" 
        element={
          <ProtectedRoute>
            <DashboardPage />
          </ProtectedRoute>
        } 
      />

      {/* Catch-all route for 404s - redirect based on authentication status */}
      <Route 
        path="*" 
        element={
          <Navigate 
            to={isAuthenticated ? "/dashboard" : "/signin"} 
            replace 
          />
        } 
      />
    </Routes>
  );
};

export default App;
