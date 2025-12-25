/**
 * Component Preloading Utilities
 * 
 * Provides utilities for preloading route components to improve perceived performance
 * Requirements: 6.3 - Component lazy loading optimization
 */

import type { RouteLocationNormalized } from 'vue-router'

/**
 * Preload a route component
 * This can be used to prefetch components that are likely to be needed soon
 * 
 * @param routeName - Name of the route to preload
 * @param router - Vue Router instance
 */
export async function preloadRoute(routeName: string, router: any): Promise<void> {
  const route = router.resolve({ name: routeName })
  
  if (route && route.matched.length > 0) {
    const component = route.matched[0].components?.default
    
    if (component && typeof component === 'function') {
      try {
        await component()
      } catch (error) {
        console.warn(`Failed to preload route "${routeName}":`, error)
      }
    }
  }
}

/**
 * Preload multiple routes
 * 
 * @param routeNames - Array of route names to preload
 * @param router - Vue Router instance
 */
export async function preloadRoutes(routeNames: string[], router: any): Promise<void> {
  await Promise.all(routeNames.map(name => preloadRoute(name, router)))
}

/**
 * Preload routes on idle
 * Uses requestIdleCallback to preload routes when the browser is idle
 * 
 * @param routeNames - Array of route names to preload
 * @param router - Vue Router instance
 */
export function preloadRoutesOnIdle(routeNames: string[], router: any): void {
  if ('requestIdleCallback' in window) {
    requestIdleCallback(() => {
      preloadRoutes(routeNames, router)
    })
  } else {
    // Fallback for browsers that don't support requestIdleCallback
    setTimeout(() => {
      preloadRoutes(routeNames, router)
    }, 1000)
  }
}

/**
 * Preload next likely routes based on current route
 * This implements intelligent prefetching based on common navigation patterns
 * 
 * @param currentRoute - Current route
 * @param router - Vue Router instance
 */
export function preloadNextLikelyRoutes(
  currentRoute: RouteLocationNormalized,
  router: any
): void {
  const routeName = currentRoute.name as string
  
  // Define likely next routes for each page
  const navigationPatterns: Record<string, string[]> = {
    'Dashboard': ['AccountList', 'TransactionList'],
    'AccountList': ['AccountDetail', 'AccountCreate'],
    'AccountDetail': ['AccountEdit', 'TransactionList'],
    'TransactionList': ['TransactionDetail', 'TransactionCreate'],
    'Login': ['Dashboard']
  }
  
  const nextRoutes = navigationPatterns[routeName]
  
  if (nextRoutes && nextRoutes.length > 0) {
    preloadRoutesOnIdle(nextRoutes, router)
  }
}
