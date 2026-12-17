package com.nhom6conga.foodchain.modules.chain.dto;

/** Projection dùng cho các select lọc đơn hàng. */
public interface ChainOrderFilterOptionDTO {
    Long getId();
    String getName();
    Long getAreaId();
    Long getStoreId();
}
