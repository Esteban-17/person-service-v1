package co.edu.uptc.personservice.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Envuelve una pagina de resultados con metadatos utiles
 * (page, size, total) e identifica que pod respondio.
 * Asi se evita exponer toda la estructura interna de Spring Data
 * (campo "pageable" enorme) y se puede ver en el balanceador
 * que pod atendio cada request.
 */
public class PageResponse<T> {

    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean last;
    private String servedBy;
    private String pod;

    public PageResponse() {
    }

    public static <T> PageResponse<T> from(Page<T> page, String servedBy, String pod) {
        PageResponse<T> response = new PageResponse<>();
        response.content = page.getContent();
        response.page = page.getNumber();
        response.size = page.getSize();
        response.totalElements = page.getTotalElements();
        response.totalPages = page.getTotalPages();
        response.last = page.isLast();
        response.servedBy = servedBy;
        response.pod = pod;
        return response;
    }

    public List<T> getContent() { return content; }
    public void setContent(List<T> content) { this.content = content; }

    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }

    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }

    public long getTotalElements() { return totalElements; }
    public void setTotalElements(long totalElements) { this.totalElements = totalElements; }

    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }

    public boolean isLast() { return last; }
    public void setLast(boolean last) { this.last = last; }

    public String getServedBy() { return servedBy; }
    public void setServedBy(String servedBy) { this.servedBy = servedBy; }

    public String getPod() { return pod; }
    public void setPod(String pod) { this.pod = pod; }
}
