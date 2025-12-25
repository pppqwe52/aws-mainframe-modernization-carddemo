/**
 * Icon Loading Composable
 * 
 * Provides lazy loading for Element Plus icons to reduce initial bundle size
 * Requirements: 6.3 - Component lazy loading
 */

import { defineAsyncComponent, type Component } from 'vue'

/**
 * Commonly used icons that should be loaded immediately
 */
export const commonIcons = [
  'User',
  'Lock',
  'Menu',
  'Close',
  'Search',
  'Plus',
  'Edit',
  'Delete',
  'View',
  'ArrowLeft',
  'ArrowRight',
  'Loading'
] as const

/**
 * Lazy load an Element Plus icon
 * @param iconName - Name of the icon to load
 * @returns Async component for the icon
 */
export function useIcon(iconName: string): Component {
  return defineAsyncComponent(() =>
    import('@element-plus/icons-vue').then((icons) => {
      const icon = (icons as any)[iconName]
      if (!icon) {
        console.warn(`Icon "${iconName}" not found in Element Plus icons`)
        return icons.QuestionFilled // Fallback icon
      }
      return icon
    })
  )
}

/**
 * Register commonly used icons globally
 * This should be called in main.ts for icons used across the app
 */
export async function registerCommonIcons(app: any) {
  const icons = await import('@element-plus/icons-vue')
  
  commonIcons.forEach((iconName) => {
    const icon = (icons as any)[iconName]
    if (icon) {
      app.component(iconName, icon)
    }
  })
}
