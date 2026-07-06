package az.examapp.common.response;

import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

@Getter
public class PageResponse<T> {

    private final List<T> items;
    private final long total;
    private final int page;
    private final int limit;

    public PageResponse(List<T> items, long total, int page, int limit) {
        this.items = items;
        this.total = total;
        this.page = page;
        this.limit = limit;
    }

    public static <T> PageResponse<T> of(Page<T> page, int pageNumber, int limit) {
        return new PageResponse<>(page.getContent(), page.getTotalElements(), pageNumber, limit);
    }
}
