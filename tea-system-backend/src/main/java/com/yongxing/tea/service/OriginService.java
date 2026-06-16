package com.yongxing.tea.service;

import com.yongxing.tea.entity.Origin;
import com.yongxing.tea.mapper.OriginMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OriginService {

    private final OriginMapper originMapper;

    public List<Origin> findAll() {
        return originMapper.findAll();
    }

    public Origin findById(Integer id) {
        return originMapper.findById(id);
    }

    public void save(Origin origin) {
        if (origin.getId() == null) {
            originMapper.insert(origin);
        } else {
            originMapper.update(origin);
        }
    }

    public void delete(Integer id) {
        originMapper.deleteById(id);
    }
}
