/**
 * MSW (Mock Service Worker) Handlers for E2E Testing
 * 
 * Provides mock API responses for authentication and menu endpoints
 * to enable E2E testing without requiring a running backend.
 */

import { http, HttpResponse } from 'msw';

const BASE_URL = 'http://localhost:8080/api';

// Mock user database
const mockUsers = {
  'USER0001': {
    userId: 'USER0001',
    password: 'PASSWORD',
    firstName: 'Regular',
    lastName: 'User',
    userType: 'U',
  },
  'ADMIN001': {
    userId: 'ADMIN001',
    password: 'PASSWORD',
    firstName: 'Admin',
    lastName: 'User',
    userType: 'A',
  },
};

// Mock JWT token generator
const generateMockToken = (userId: string, userType: string) => {
  return `mock-jwt-token-${userId}-${userType}-${Date.now()}`;
};

export const handlers = [
  // POST /api/auth/signin - Sign-in endpoint
  http.post(`${BASE_URL}/auth/signin`, async ({ request }) => {
    const body = await request.json() as { userId: string; password: string };
    const { userId, password } = body;

    // Validate empty fields
    if (!userId || !password) {
      return HttpResponse.json(
        {
          success: false,
          message: '使用者ID和密碼不可為空',
          timestamp: new Date().toISOString(),
        },
        { status: 400 }
      );
    }

    // Check if user exists
    const user = mockUsers[userId as keyof typeof mockUsers];
    if (!user) {
      return HttpResponse.json(
        {
          success: false,
          message: '使用者ID或密碼錯誤',
          timestamp: new Date().toISOString(),
        },
        { status: 401 }
      );
    }

    // Validate password
    if (user.password !== password) {
      return HttpResponse.json(
        {
          success: false,
          message: '使用者ID或密碼錯誤',
          timestamp: new Date().toISOString(),
        },
        { status: 401 }
      );
    }

    // Successful sign-in
    const token = generateMockToken(user.userId, user.userType);
    return HttpResponse.json(
      {
        success: true,
        message: '登入成功',
        data: {
          token,
          userId: user.userId,
          userName: user.firstName,
          userType: user.userType,
        },
        timestamp: new Date().toISOString(),
      },
      { status: 200 }
    );
  }),

  // POST /api/auth/signout - Sign-out endpoint
  http.post(`${BASE_URL}/auth/signout`, () => {
    return HttpResponse.json(
      {
        success: true,
        message: '登出成功',
        timestamp: new Date().toISOString(),
      },
      { status: 200 }
    );
  }),

  // GET /api/menu/options - Menu options endpoint
  http.get(`${BASE_URL}/menu/options`, ({ request }) => {
    const authHeader = request.headers.get('Authorization');
    
    // Check authentication
    if (!authHeader || !authHeader.startsWith('Bearer ')) {
      return HttpResponse.json(
        {
          success: false,
          message: '未授權',
          timestamp: new Date().toISOString(),
        },
        { status: 401 }
      );
    }

    // Extract user type from token (mock implementation)
    const token = authHeader.replace('Bearer ', '');
    const isAdmin = token.includes('-A-');

    // Menu options based on user type
    const allMenuOptions = [
      {
        number: 1,
        name: 'Account View',
        programName: 'COACTVWC',
        requiredUserType: 'U',
        route: '/accounts',
        isAvailable: true,
      },
      {
        number: 2,
        name: 'Account Update',
        programName: 'COACTUPC',
        requiredUserType: 'U',
        route: '/accounts/update',
        isAvailable: true,
      },
      {
        number: 3,
        name: 'Card List',
        programName: 'COCRDLIC',
        requiredUserType: 'U',
        route: '/cards',
        isAvailable: true,
      },
      {
        number: 4,
        name: 'Card View',
        programName: 'COCRDSLC',
        requiredUserType: 'U',
        route: '/cards/view',
        isAvailable: true,
      },
      {
        number: 5,
        name: 'Card Update',
        programName: 'COCRDUPC',
        requiredUserType: 'U',
        route: '/cards/update',
        isAvailable: true,
      },
      {
        number: 6,
        name: 'Transaction List',
        programName: 'COTRN00C',
        requiredUserType: 'U',
        route: '/transactions',
        isAvailable: true,
      },
      {
        number: 7,
        name: 'Transaction View',
        programName: 'COTRN01C',
        requiredUserType: 'U',
        route: '/transactions/view',
        isAvailable: true,
      },
      {
        number: 8,
        name: 'Transaction Add',
        programName: 'COTRN02C',
        requiredUserType: 'U',
        route: '/transactions/add',
        isAvailable: true,
      },
      {
        number: 9,
        name: 'Transaction Report',
        programName: 'CORPT00C',
        requiredUserType: 'U',
        route: '/reports',
        isAvailable: true,
      },
      {
        number: 10,
        name: 'Bill Payment',
        programName: 'COBIL00C',
        requiredUserType: 'U',
        route: '/bills',
        isAvailable: true,
      },
      {
        number: 11,
        name: 'Admin Console',
        programName: 'COADM01C',
        requiredUserType: 'A',
        route: '/admin',
        isAvailable: true,
      },
    ];

    // Filter menu options based on user type
    const menuOptions = isAdmin
      ? allMenuOptions
      : allMenuOptions.filter((option) => option.requiredUserType === 'U');

    return HttpResponse.json(
      {
        success: true,
        message: '取得選單成功',
        data: menuOptions,
        timestamp: new Date().toISOString(),
      },
      { status: 200 }
    );
  }),
];
