/**
 * MSW Browser Setup for E2E Testing
 * 
 * Configures Mock Service Worker for browser-based testing with Playwright.
 */

import { setupWorker } from 'msw/browser';
import { handlers } from './handlers';

// Create MSW worker with handlers
export const worker = setupWorker(...handlers);

// Start the worker
export const startMockServiceWorker = async () => {
  await worker.start({
    onUnhandledRequest: 'bypass', // Allow unhandled requests to pass through
    quiet: false, // Log MSW activity for debugging
  });
};
