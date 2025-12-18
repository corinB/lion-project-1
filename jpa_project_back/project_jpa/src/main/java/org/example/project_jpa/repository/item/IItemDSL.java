package org.example.project_jpa.repository.item;

import org.example.project_jpa.dto.ItemDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IItemDSL {
    Page<ItemDto> search(ItemSearchVo vo, Pageable pageable);
}