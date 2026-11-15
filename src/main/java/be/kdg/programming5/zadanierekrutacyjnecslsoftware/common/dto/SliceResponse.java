package be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.dto;

import java.util.List;
import java.util.function.Function;

/**
 * Decoupled pagination slice contract free from Spring Data internal dependencies.
 */
public record SliceResponse<T>(List<T> content, boolean hasNext) {
    public <R> SliceResponse<R> map(Function<? super T, R> converter) {
        return new SliceResponse<>(content.stream().map(converter).toList(), hasNext);
    }
}
