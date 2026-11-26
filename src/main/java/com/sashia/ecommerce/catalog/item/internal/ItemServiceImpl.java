package com.sashia.ecommerce.catalog.item.internal;

import com.sashia.ecommerce.catalog.item.ItemMapper;
import com.sashia.ecommerce.catalog.item.ItemRepository;
import com.sashia.ecommerce.catalog.item.ItemService;
import com.sashia.ecommerce.catalog.item.dto.ItemSummaryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;

    @Override
    public Page<ItemSummaryResponse> readAll(Pageable pageable) {
        return itemRepository.findAll(pageable).map(ItemMapper::toResponse);
    }

    @Override
    public Optional<ItemSummaryResponse> read(Long id) {
        return itemRepository.findById(id).map(ItemMapper::toResponse);
    }

}
