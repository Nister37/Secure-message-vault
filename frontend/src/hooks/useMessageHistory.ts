import { useInfiniteQuery } from "@tanstack/react-query";
import { ApiError } from "../api/httpClient";
import { getMessageHistory } from "../api/messageApi";
import { redirectToLogin } from "../auth/session";
import type { MessageHistoryItem } from "../types/message";

export const MESSAGE_HISTORY_QUERY_KEY = ["messages", "history"] as const;

export function useMessageHistory() {
    const query = useInfiniteQuery({
        queryKey: MESSAGE_HISTORY_QUERY_KEY,
        queryFn: async ({ pageParam = 0 }) => {
            try {
                return await getMessageHistory(pageParam);
            } catch (error) {
                if (error instanceof ApiError && error.status === 401) {
                    redirectToLogin();
                }
                throw error;
            }
        },
        initialPageParam: 0,
        getNextPageParam: (lastPage, allPages) => {
            return lastPage.hasMore ? allPages.length : undefined;
        },
    });

    const messages: MessageHistoryItem[] =
        query.data?.pages.flatMap((page) => page.messages) ?? [];

    const hasMore = Boolean(query.hasNextPage);
    const isLoading = query.isLoading;
    const isFetchingMore = query.isFetchingNextPage;

    const loadMore = async (): Promise<void> => {
        if (hasMore && !isFetchingMore) {
            await query.fetchNextPage();
        }
    };

    return {
        messages,
        hasMore,
        isLoading,
        isLoadingMore: isFetchingMore,
        error: query.error,
        loadMore,
        refetch: query.refetch,
    };
}
