package com.techeazy.rms.mapper;


import com.techeazy.dms.entity.PaginationResponse;
import org.springframework.data.domain.Page;

public class PaginationMapper {
    public static PaginationResponse getPaginationResponse(Page<?> pageObject, Object object) {
        PaginationResponse paginationResponse = new PaginationResponse();
        paginationResponse.setContent(object);
        paginationResponse.setTotalElements(pageObject.getTotalElements());
        paginationResponse.setTotalPages(pageObject.getTotalPages());
        paginationResponse.setPageSize(pageObject.getSize());
        paginationResponse.setPageNumber(pageObject.getNumber());
        paginationResponse.setFirstPage(pageObject.isFirst());
        paginationResponse.setLastPage(pageObject.isLast());
        return paginationResponse;
    }
}
