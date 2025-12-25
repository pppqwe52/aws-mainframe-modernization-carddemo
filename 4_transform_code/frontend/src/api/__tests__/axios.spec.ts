import { describe, it, expect } from 'vitest';
import apiClient from '../axios';

describe('API Client - Axios Configuration', () => {
  it('should create axios instance with correct configuration', () => {
    expect(apiClient).toBeDefined();
    expect(apiClient.defaults.baseURL).toBeDefined();
    expect(apiClient.defaults.timeout).toBe(30000);
    expect(apiClient.defaults.withCredentials).toBe(true);
    expect(apiClient.defaults.headers['Content-Type']).toBe('application/json');
  });

  it('should have request interceptor configured', () => {
    expect(apiClient.interceptors.request).toBeDefined();
  });

  it('should have response interceptor configured', () => {
    expect(apiClient.interceptors.response).toBeDefined();
  });
});
