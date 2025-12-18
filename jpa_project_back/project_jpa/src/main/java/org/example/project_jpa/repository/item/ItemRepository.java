package org.example.project_jpa.repository.item;

import org.example.project_jpa.domain.Item;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item, Long>, IItemDSL {
}