/**
 * Menu Custom Hooks
 * 
 * This module provides React hooks for menu operations using React Query.
 * These hooks handle fetching menu options with intelligent caching
 * and automatic refetching based on user authentication state.
 * 
 * Requirements: 4.2
 * 
 * Properties validated:
 * - Property 13: 選單權限過濾 (Menu permission filtering)
 * - Property 14: 選單導航正確性 (Menu navigation correctness)
 */

import { useQuery } from '@tanstack/react-query';
import { useAuthStore } from '@/stores/authStore';
import { menuService } from '@/services/menuService';

/**
 * Hook for fetching menu options
 * 
 * Fetches menu options from the backend with intelligent caching.
 * The menu options are automatically filtered by the backend based on
 * the user's type (Admin vs Regular User).
 * 
 * Features:
 * - Automatic caching with 5-minute stale time
 * - Only fetches when user is authenticated
 * - Automatic refetch when user type changes
 * - Background refetching on window focus
 * 
 * Property 13: 選單權限過濾
 * Validates: Requirements 4.2, 4.3, 4.4
 * 
 * @returns React Query query object with menu options data
 * 
 * @example
 * ```typescript
 * function DashboardPage() {
 *   const { data: menuOptions, isLoading, error } = useMenuOptions();
 *   
 *   if (isLoading) return <Spinner />;
 *   if (error) return <Alert>Failed to load menu</Alert>;
 *   
 *   return (
 *     <List>
 *       {menuOptions?.map(option => (
 *         <ListItem key={option.number}>
 *           <ListItemText primary={option.name} />
 *         </ListItem>
 *       ))}
 *     </List>
 *   );
 * }
 * ```
 */
export const useMenuOptions = () => {
  const { user, isAuthenticated } = useAuthStore();

  return useQuery({
    /**
     * Query key includes user type to ensure cache is invalidated
     * when user type changes (e.g., after re-login with different user)
     */
    queryKey: ['menu-options', user?.userType],

    /**
     * Query function calls menuService to fetch options
     * Backend automatically filters based on JWT token
     */
    queryFn: () => menuService.getMenuOptions(),

    /**
     * Only fetch menu options when user is authenticated
     * This prevents unnecessary API calls and 401 errors
     */
    enabled: !!user && isAuthenticated,

    /**
     * Cache menu options for 5 minutes
     * Menu options rarely change, so we can cache them longer
     * This reduces API calls and improves performance
     */
    staleTime: 5 * 60 * 1000, // 5 minutes

    /**
     * Keep cached data for 10 minutes even when not in use
     * This allows quick navigation back to menu without refetching
     */
    gcTime: 10 * 60 * 1000, // 10 minutes (formerly cacheTime)

    /**
     * Refetch on window focus to ensure menu is up-to-date
     * when user returns to the application
     */
    refetchOnWindowFocus: true,

    /**
     * Don't retry on authentication errors (401)
     * These indicate the user needs to re-authenticate
     */
    retry: (failureCount, error: any) => {
      // Don't retry on 401 (unauthorized) errors
      if (error?.response?.status === 401) {
        return false;
      }
      // Retry up to 2 times for other errors
      return failureCount < 2;
    },
  });
};

/**
 * Hook to check if a specific menu option is available
 * 
 * Provides a convenient way to check if a menu option is available
 * for the current user. Useful for conditional rendering and navigation guards.
 * 
 * Property 14: 選單導航正確性
 * Validates: Requirements 4.5, 4.7
 * 
 * @param optionNumber - Menu option number to check
 * @returns Object with availability status and loading state
 * 
 * @example
 * ```typescript
 * function AccountUpdateButton() {
 *   const { isAvailable, isLoading } = useMenuOptionAvailable(2);
 *   
 *   if (isLoading) return <Skeleton />;
 *   if (!isAvailable) return null;
 *   
 *   return (
 *     <Button onClick={() => navigate('/accounts/update')}>
 *       Update Account
 *     </Button>
 *   );
 * }
 * ```
 */
export const useMenuOptionAvailable = (optionNumber: number) => {
  const { data: menuOptions, isLoading } = useMenuOptions();

  const isAvailable = menuOptions
    ? menuService.isOptionAvailable(menuOptions, optionNumber)
    : false;

  const option = menuOptions
    ? menuService.getOptionByNumber(menuOptions, optionNumber)
    : undefined;

  return {
    isAvailable,
    isLoading,
    option,
  };
};

/**
 * Hook to get filtered menu options
 * 
 * Provides menu options filtered by availability status.
 * Useful for showing only implemented features or all features including
 * "coming soon" items.
 * 
 * @param availableOnly - If true, return only available options (default: true)
 * @returns Filtered menu options
 * 
 * @example
 * ```typescript
 * function MenuList() {
 *   const { data: availableOptions, isLoading } = useFilteredMenuOptions(true);
 *   
 *   return (
 *     <List>
 *       {availableOptions?.map(option => (
 *         <MenuItem key={option.number} option={option} />
 *       ))}
 *     </List>
 *   );
 * }
 * ```
 */
export const useFilteredMenuOptions = (availableOnly: boolean = true) => {
  const query = useMenuOptions();

  const filteredData = query.data
    ? menuService.filterByAvailability(query.data, availableOnly)
    : undefined;

  return {
    ...query,
    data: filteredData,
  };
};

/**
 * Hook to get a specific menu option by number
 * 
 * Fetches menu options and returns a specific option by its number.
 * Useful for displaying details of a specific menu item.
 * 
 * @param optionNumber - Menu option number to retrieve
 * @returns Menu option if found, undefined otherwise
 * 
 * @example
 * ```typescript
 * function MenuOptionDetail({ optionNumber }: { optionNumber: number }) {
 *   const { data: option, isLoading } = useMenuOption(optionNumber);
 *   
 *   if (isLoading) return <Spinner />;
 *   if (!option) return <NotFound />;
 *   
 *   return (
 *     <Card>
 *       <CardContent>
 *         <Typography variant="h5">{option.name}</Typography>
 *         <Typography>Program: {option.programName}</Typography>
 *         <Typography>
 *           Status: {option.isAvailable ? 'Available' : 'Coming Soon'}
 *         </Typography>
 *       </CardContent>
 *     </Card>
 *   );
 * }
 * ```
 */
export const useMenuOption = (optionNumber: number) => {
  const query = useMenuOptions();

  const option = query.data
    ? menuService.getOptionByNumber(query.data, optionNumber)
    : undefined;

  return {
    ...query,
    data: option,
  };
};
