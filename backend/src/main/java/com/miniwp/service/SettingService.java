package com.miniwp.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.miniwp.entity.Setting;
import com.miniwp.mapper.SettingMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SettingService {

    @Autowired
    private SettingMapper settingMapper;

    public Map<String, String> all() {
        Map<String, String> result = new LinkedHashMap<>();
        List<Setting> settings = settingMapper.selectList(new QueryWrapper<Setting>().orderByAsc("id"));
        for (Setting setting : settings) {
            result.put(setting.getSettingKey(), setting.getSettingValue() == null ? "" : setting.getSettingValue());
        }
        return result;
    }

    @Transactional
    public Map<String, String> save(Map<String, String> body) {
        if (body == null) {
            return all();
        }
        for (Map.Entry<String, String> entry : body.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue() == null ? "" : entry.getValue();
            Setting exist = settingMapper.selectOne(new QueryWrapper<Setting>().eq("setting_key", key).last("limit 1"));
            if (exist == null) {
                Setting setting = new Setting();
                setting.setSettingKey(key);
                setting.setSettingValue(value);
                setting.setDescription("");
                settingMapper.insert(setting);
            } else {
                exist.setSettingValue(value);
                settingMapper.updateById(exist);
            }
        }
        return all();
    }
}
