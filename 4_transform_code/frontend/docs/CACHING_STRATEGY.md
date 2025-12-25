# Caching Strategy

This document describes the caching strategy implemented for the CardDemo frontend application.

## Overview

The application uses a multi-layered caching strategy to optimize performance while ensuring users always receive the latest application updates.

## Cache Layers

### 1. Browser Cache (via HTTP Headers)

Nginx is configured to set appropriate `Cache-Control` headers for different asset types:

#### Static Assets with Content Hashes (1 year cache)

Files that include content hashes in their filenames can be cached indefinitely:

- **JavaScript files** (`*.js`): `Cache-Control: public, immutable` (1 year)
- **CSS files** (`*.css`): `Cache-Control: public, immutable` (1 year)
- **Fonts** (`*.woff2`, `*.woff`, `*.ttf`, `*.eot`, `*.otf`): `Cache-Control: public, immutable` (1 year)
- **Images** (`*.png`, `*.jpg`, `*.jpeg`, `*.gif`, `*.svg`, `*.webp`, `*.avif`, `*.ico`): `Cache-Control: public, immutable` (1 year)

**Rationale**: Vite generates unique content hashes for these files (e.g., `main-abc123.js`). When the content changes, the filename changes, automatically invalidating the cache. This allows aggressive caching without risk of serving stale content.

#### HTML Files (No cache)

- **HTML files** (`*.html`, including `index.html`): `Cache-Control: no-store, no-cache, must-revalidate`

**Rationale**: The main HTML file references the hashed asset files. It must always be fetched fresh to ensure users get the latest asset references after deployments.

#### Other Static Assets (1 month cache)

- **Data files** (`*.json`, `*.xml`, `*.txt`): `Cache-Control: public, must-revalidate` (1 month)

**Rationale**: These files change less frequently but should be revalidated periodically.

#### API Responses (No cache)

- **API endpoints** (`/api/*`): `Cache-Control: no-store, no-cache, must-revalidate`

**Rationale**: API responses contain dynamic data that should never be cached by the browser.

### 2. Code Splitting

The application uses Vite's code splitting to break the bundle into smaller chunks:

#### Vendor Chunks

- `vue-vendor`: Core Vue libraries (Vue, Vue Router, Pinia)
- `element-plus`: Element Plus UI library
- `element-icons`: Element Plus icons
- `validation`: Form validation libraries (Zod, Vee-Validate)
- `axios`: HTTP client
- `dayjs`: Date utilities
- `vendor`: Other third-party libraries

#### Feature Chunks

- `accounts`: Account-related views and components
- `transactions`: Transaction-related views and components

**Benefits**:
- Smaller initial bundle size
- Better caching (vendor code changes less frequently than application code)
- Parallel loading of chunks
- Faster subsequent page loads

### 3. Route-Based Lazy Loading

All route components are lazy-loaded using dynamic imports:

```typescript
component: () => import('@/views/DashboardView.vue')
```

**Benefits**:
- Only load code for the current route
- Faster initial page load
- Automatic code splitting by route

### 4. Intelligent Prefetching

The application implements intelligent prefetching of likely next routes:

```typescript
// After navigating to Dashboard, prefetch AccountList and TransactionList
preloadNextLikelyRoutes(currentRoute, router)
```

**Benefits**:
- Improved perceived performance
- Smoother navigation experience
- Prefetching happens during idle time

### 5. Icon Lazy Loading

Element Plus icons are lazy-loaded on demand instead of bundling all icons:

```typescript
// Only commonly used icons are registered globally
registerCommonIcons(app)

// Other icons are loaded on demand
const icon = useIcon('SpecificIcon')
```

**Benefits**:
- Smaller initial bundle
- Only load icons that are actually used

## Cache Invalidation Strategy

### Automatic Invalidation

1. **Content Hash Changes**: When assets change, their filenames change, automatically invalidating browser cache
2. **HTML Always Fresh**: The main HTML file is never cached, ensuring users always get the latest asset references
3. **Service Worker** (if implemented): Can provide additional cache control and offline support

### Manual Invalidation

If needed, cache can be manually cleared by:

1. **Hard Refresh**: Users can press Ctrl+Shift+R (Cmd+Shift+R on Mac)
2. **Clear Browser Cache**: Users can clear browser cache through browser settings
3. **Version Parameter**: Add a version query parameter to force cache bust (e.g., `?v=1.2.3`)

## Performance Metrics

Expected performance improvements:

- **Initial Load**: 30-50% faster due to code splitting and smaller bundles
- **Subsequent Loads**: 70-90% faster due to aggressive caching of static assets
- **Navigation**: Near-instant due to prefetching and cached chunks
- **Bandwidth**: 60-80% reduction on repeat visits

## Monitoring

Monitor cache effectiveness using:

1. **Browser DevTools**: Network tab shows cache hits (from disk cache, from memory cache)
2. **Lighthouse**: Performance score and caching recommendations
3. **Real User Monitoring**: Track actual user load times
4. **CDN Analytics**: If using CDN, monitor cache hit rates

## Best Practices

1. **Always use content hashes**: Ensure Vite generates content hashes for all assets
2. **Never cache HTML**: Keep HTML files fresh to reference latest assets
3. **Aggressive caching for assets**: Use long cache times for hashed assets
4. **Test after deployment**: Verify cache headers are correct after each deployment
5. **Monitor cache hit rates**: Track effectiveness of caching strategy

## Troubleshooting

### Users seeing old version after deployment

**Cause**: Browser cached the HTML file
**Solution**: 
- Ensure HTML has `Cache-Control: no-store` header
- Users can hard refresh (Ctrl+Shift+R)
- Consider implementing service worker for better cache control

### Assets not loading after deployment

**Cause**: Old HTML referencing old asset hashes
**Solution**:
- Verify HTML is not cached
- Check that asset hashes are being generated correctly
- Verify nginx configuration is correct

### Slow initial load

**Cause**: Large bundle size
**Solution**:
- Review code splitting configuration
- Analyze bundle with `npm run build -- --report`
- Lazy load more components
- Remove unused dependencies

## Requirements Validation

This caching strategy validates the following requirements:

- **Requirement 6.3**: Code splitting and lazy loading implemented
- **Requirement 6.5**: Appropriate cache headers configured for static assets
- **Property 20**: Static assets have cache headers (validated through nginx configuration)
