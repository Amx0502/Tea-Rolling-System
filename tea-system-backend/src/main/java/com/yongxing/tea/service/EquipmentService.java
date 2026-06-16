package com.yongxing.tea.service;

import com.yongxing.tea.entity.Equipment;
import com.yongxing.tea.mapper.EquipmentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EquipmentService {

    private final EquipmentMapper equipmentMapper;

    public List<Equipment> findAll() {
        return equipmentMapper.findAll();
    }

    public Equipment findById(Integer id) {
        return equipmentMapper.findById(id);
    }

    public void save(Equipment equipment) {
        if (equipment.getId() == null) {
            equipmentMapper.insert(equipment);
        } else {
            equipmentMapper.update(equipment);
        }
    }

    public void delete(Integer id) {
        equipmentMapper.deleteById(id);
    }
}
