package com.opolis.service.impl;

import com.opolis.dto.request.StorageDeviceCreateRequest;
import com.opolis.dto.request.StorageDeviceUpdateRequest;
import com.opolis.dto.response.StorageDeviceResponse;
import com.opolis.dto.response.StorageDeviceListResponse;
import com.opolis.entity.StorageDevice;
import com.opolis.repository.StorageDeviceRepository;
import com.opolis.service.StorageDeviceService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 存储设备Service实现类
 */
@Service
@Transactional
public class StorageDeviceServiceImpl implements StorageDeviceService {

    private final StorageDeviceRepository storageDeviceRepository;

    @Autowired
    public StorageDeviceServiceImpl(StorageDeviceRepository storageDeviceRepository) {
        this.storageDeviceRepository = storageDeviceRepository;
    }

    @Override
    public StorageDeviceResponse createStorageDevice(StorageDeviceCreateRequest request) {
        // 检查设备名称是否已存在
        if (storageDeviceRepository.existsByName(request.getName())) {
            throw new RuntimeException("存储设备名称已存在: " + request.getName());
        }

        // 检查设备路径是否已存在
        if (storageDeviceRepository.existsByDevicePath(request.getPath())) {
            throw new RuntimeException("存储设备路径已存在: " + request.getPath());
        }

        StorageDevice device = new StorageDevice();
        BeanUtils.copyProperties(request, device);
        device.setDevicePath(request.getPath());
        // 创建时间和更新时间由@CreationTimestamp和@UpdateTimestamp自动处理

        StorageDevice savedDevice = storageDeviceRepository.save(device);
        return convertToResponse(savedDevice);
    }

    @Override
    public StorageDeviceResponse updateStorageDevice(StorageDeviceUpdateRequest request) {
        Optional<StorageDevice> deviceOpt = storageDeviceRepository.findById(request.getId());
        if (!deviceOpt.isPresent()) {
            throw new RuntimeException("存储设备不存在: " + request.getId());
        }

        StorageDevice device = deviceOpt.get();

        // 检查名称是否与其他设备冲突
        if (request.getName() != null && !device.getName().equals(request.getName()) && 
            storageDeviceRepository.existsByName(request.getName())) {
            throw new RuntimeException("存储设备名称已存在: " + request.getName());
        }

        // 检查路径是否与其他设备冲突
        if (request.getPath() != null && !device.getDevicePath().equals(request.getPath()) && 
            storageDeviceRepository.existsByDevicePath(request.getPath())) {
            throw new RuntimeException("存储设备路径已存在: " + request.getPath());
        }

        // 手动更新字段，避免覆盖null值
        if (request.getName() != null) {
            device.setName(request.getName());
        }
        if (request.getType() != null) {
            device.setType(request.getType());
        }
        if (request.getPath() != null) {
            device.setDevicePath(request.getPath());
        }
        if (request.getModel() != null) {
            device.setModel(request.getModel());
        }
        if (request.getSerialNumber() != null) {
            device.setSerialNumber(request.getSerialNumber());
        }
        if (request.getTotalCapacity() != null) {
            device.setTotalCapacity(request.getTotalCapacity());
        }
        if (request.getUsedCapacity() != null) {
            device.setUsedCapacity(request.getUsedCapacity());
        }
        if (request.getAvailableCapacity() != null) {
            device.setAvailableCapacity(request.getAvailableCapacity());
        }
        if (request.getUsagePercentage() != null) {
            device.setUsagePercentage(request.getUsagePercentage());
        }
        if (request.getStatus() != null) {
            device.setStatus(request.getStatus());
        }
        if (request.getIsSystemDevice() != null) {
            device.setIsSystemDisk(request.getIsSystemDevice());
        }
        if (request.getIsHotSwappable() != null) {
            device.setIsHotPluggable(request.getIsHotSwappable());
        }
        if (request.getIsAllocated() != null) {
            device.setAllocated(request.getIsAllocated());
        }
        if (request.getIsSsd() != null) {
            device.setIsSSD(request.getIsSsd());
        }
        if (request.getReadSpeed() != null) {
            device.setReadSpeed(request.getReadSpeed());
        }
        if (request.getWriteSpeed() != null) {
            device.setWriteSpeed(request.getWriteSpeed());
        }
        if (request.getRpm() != null) {
            device.setRpm(request.getRpm());
        }
        if (request.getInterfaceType() != null) {
            device.setInterfaceType(request.getInterfaceType());
        }
        if (request.getFirmwareVersion() != null) {
            device.setFirmwareVersion(request.getFirmwareVersion());
        }
        if (request.getSmartStatus() != null) {
            device.setSmartStatus(request.getSmartStatus());
        }
        if (request.getTemperature() != null) {
            device.setTemperature(request.getTemperature());
        }
        // 更新时间由@UpdateTimestamp自动处理

        StorageDevice savedDevice = storageDeviceRepository.save(device);
        return convertToResponse(savedDevice);
    }

    @Override
    public void deleteStorageDevice(Long id) {
        if (!storageDeviceRepository.existsById(id)) {
            throw new RuntimeException("存储设备不存在: " + id);
        }
        storageDeviceRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public StorageDeviceResponse getStorageDeviceById(Long id) {
        Optional<StorageDevice> deviceOpt = storageDeviceRepository.findById(id);
        if (!deviceOpt.isPresent()) {
            throw new RuntimeException("存储设备不存在: " + id);
        }
        return convertToResponse(deviceOpt.get());
    }

    @Override
    @Transactional(readOnly = true)
    public StorageDeviceResponse getStorageDeviceByName(String name) {
        Optional<StorageDevice> deviceOpt = storageDeviceRepository.findByName(name);
        if (!deviceOpt.isPresent()) {
            throw new RuntimeException("存储设备不存在: " + name);
        }
        return convertToResponse(deviceOpt.get());
    }

    @Override
    @Transactional(readOnly = true)
    public StorageDeviceResponse getStorageDeviceByPath(String path) {
        Optional<StorageDevice> deviceOpt = storageDeviceRepository.findByDevicePath(path);
        if (!deviceOpt.isPresent()) {
            throw new RuntimeException("存储设备不存在: " + path);
        }
        return convertToResponse(deviceOpt.get());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StorageDeviceResponse> getStorageDevicesByServerId(Long serverId) {
        List<StorageDevice> devices = storageDeviceRepository.findByServerId(serverId);
        return devices.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StorageDeviceResponse> getStorageDevicesByServerIdAndStatus(Long serverId, StorageDevice.StorageDeviceStatus status) {
        List<StorageDevice> devices = storageDeviceRepository.findByServerIdAndStatus(serverId, status);
        return devices.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StorageDeviceResponse> getStorageDevicesByServerIdAndType(Long serverId, StorageDevice.StorageDeviceType type) {
        List<StorageDevice> devices = storageDeviceRepository.findByServerIdAndType(serverId, type);
        return devices.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StorageDeviceResponse> getUnallocatedStorageDevicesByServerId(Long serverId) {
        List<StorageDevice> devices = storageDeviceRepository.findUnallocatedByServerId(serverId);
        return devices.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StorageDeviceResponse> getAllocatedStorageDevicesByServerId(Long serverId) {
        List<StorageDevice> devices = storageDeviceRepository.findAllocatedByServerId(serverId);
        return devices.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StorageDeviceResponse> getSsdStorageDevicesByServerId(Long serverId) {
        List<StorageDevice> devices = storageDeviceRepository.findSsdByServerId(serverId);
        return devices.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StorageDeviceResponse> getHddStorageDevicesByServerId(Long serverId) {
        List<StorageDevice> devices = storageDeviceRepository.findHddByServerId(serverId);
        return devices.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StorageDeviceResponse> getNvmeStorageDevicesByServerId(Long serverId) {
        List<StorageDevice> devices = storageDeviceRepository.findNvmeByServerId(serverId);
        return devices.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StorageDeviceResponse> getFailedStorageDevicesByServerId(Long serverId) {
        List<StorageDevice> devices = storageDeviceRepository.findFailedByServerId(serverId);
        return devices.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StorageDeviceResponse> getStorageDevicesByServerIdAndAvailableCapacityGreaterThan(Long serverId, Long capacity) {
        List<StorageDevice> devices = storageDeviceRepository.findByServerIdAndAvailableCapacityGreaterThan(serverId, capacity);
        return devices.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StorageDeviceResponse> getStorageDevicesByServerIdAndTotalCapacityGreaterThan(Long serverId, Long capacity) {
        List<StorageDevice> devices = storageDeviceRepository.findByServerIdAndTotalCapacityGreaterThan(serverId, capacity);
        return devices.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StorageDeviceResponse> getStorageDevicesByServerIdAndUsagePercentageGreaterThan(Long serverId, Double percentage) {
        List<StorageDevice> devices = storageDeviceRepository.findByServerIdAndUsagePercentageGreaterThan(serverId, percentage);
        return devices.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StorageDeviceResponse> getStorageDevicesByServerIdAndUsagePercentageLessThan(Long serverId, Double percentage) {
        List<StorageDevice> devices = storageDeviceRepository.findByServerIdAndUsagePercentageLessThan(serverId, percentage);
        return devices.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public StorageDeviceListResponse getStorageDeviceList(Long serverId, StorageDevice.StorageDeviceType type, 
                                                        StorageDevice.StorageDeviceStatus status, String name, 
                                                        Integer page, Integer size) {
        Sort sort = Sort.by(Sort.Direction.DESC, "updatedAt");
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        
        Page<StorageDevice> devicePage;
        
        if (serverId != null && type != null && status != null && name != null) {
            devicePage = storageDeviceRepository.findByServerIdAndTypeAndStatusAndNameContaining(serverId, type, status, name, pageable);
        } else if (serverId != null && type != null && status != null) {
            devicePage = storageDeviceRepository.findByServerIdAndTypeAndStatus(serverId, type, status, pageable);
        } else if (serverId != null && type != null && name != null) {
            devicePage = storageDeviceRepository.findByServerIdAndTypeAndNameContaining(serverId, type, name, pageable);
        } else if (serverId != null && status != null && name != null) {
            devicePage = storageDeviceRepository.findByServerIdAndStatusAndNameContaining(serverId, status, name, pageable);
        } else if (type != null && status != null && name != null) {
            devicePage = storageDeviceRepository.findByTypeAndStatusAndNameContaining(type, status, name, pageable);
        } else if (serverId != null && type != null) {
            devicePage = storageDeviceRepository.findByServerIdAndType(serverId, type, pageable);
        } else if (serverId != null && status != null) {
            devicePage = storageDeviceRepository.findByServerIdAndStatus(serverId, status, pageable);
        } else if (serverId != null && name != null) {
            devicePage = storageDeviceRepository.findByServerIdAndNameContaining(serverId, name, pageable);
        } else if (type != null && status != null) {
            devicePage = storageDeviceRepository.findByTypeAndStatus(type, status, pageable);
        } else if (type != null && name != null) {
            devicePage = storageDeviceRepository.findByTypeAndNameContaining(type, name, pageable);
        } else if (status != null && name != null) {
            devicePage = storageDeviceRepository.findByStatusAndNameContaining(status, name, pageable);
        } else if (serverId != null) {
            devicePage = storageDeviceRepository.findByServerId(serverId, pageable);
        } else if (type != null) {
            devicePage = storageDeviceRepository.findByType(type, pageable);
        } else if (status != null) {
            devicePage = storageDeviceRepository.findByStatus(status, pageable);
        } else if (name != null) {
            devicePage = storageDeviceRepository.findByNameContaining(name, pageable);
        } else {
            devicePage = storageDeviceRepository.findAll(pageable);
        }
        
        List<StorageDeviceResponse> deviceResponses = devicePage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        
        // 构建统计信息
        StorageDeviceListResponse.Statistics statistics = new StorageDeviceListResponse.Statistics();
        statistics.setTotalCount(devicePage.getTotalElements());
        
        // 按类型统计
        List<StorageDeviceListResponse.TypeStatistics> typeStatistics = new ArrayList<>();
        for (StorageDevice.StorageDeviceType deviceType : StorageDevice.StorageDeviceType.values()) {
            Long count = storageDeviceRepository.countByType(deviceType);
            if (count > 0) {
                StorageDeviceListResponse.TypeStatistics typeStat = new StorageDeviceListResponse.TypeStatistics();
                typeStat.setType(deviceType);
                typeStat.setCount(count);
                typeStatistics.add(typeStat);
            }
        }
        statistics.setTypeStatistics(typeStatistics);
        
        // 按状态统计
        List<StorageDeviceListResponse.StatusStatistics> statusStatistics = new ArrayList<>();
        for (StorageDevice.StorageDeviceStatus deviceStatus : StorageDevice.StorageDeviceStatus.values()) {
            Long count = storageDeviceRepository.countByStatus(deviceStatus);
            if (count > 0) {
                StorageDeviceListResponse.StatusStatistics statusStat = new StorageDeviceListResponse.StatusStatistics();
                statusStat.setStatus(deviceStatus);
                statusStat.setCount(count);
                statusStatistics.add(statusStat);
            }
        }
        statistics.setStatusStatistics(statusStatistics);
        
        // 容量统计
        Long totalCapacity = storageDeviceRepository.sumTotalCapacity();
        Long usedCapacity = storageDeviceRepository.sumUsedCapacity();
        Long availableCapacity = storageDeviceRepository.sumAvailableCapacity();
        
        statistics.setTotalCapacity(totalCapacity != null ? totalCapacity : 0L);
        statistics.setUsedCapacity(usedCapacity != null ? usedCapacity : 0L);
        statistics.setAvailableCapacity(availableCapacity != null ? availableCapacity : 0L);
        
        return new StorageDeviceListResponse(deviceResponses, devicePage.getTotalElements(), 
                                            devicePage.getTotalPages(), devicePage.getNumber() + 1, 
                                            devicePage.getSize(), statistics);
    }

    @Override
    public List<StorageDeviceResponse> scanStorageDevices(Long serverId) {
        // TODO: 实现扫描服务器存储设备的逻辑
        // 这里应该调用系统命令或工具扫描服务器上的存储设备
        // 然后将扫描结果保存到数据库中
        throw new RuntimeException("功能尚未实现");
    }

    @Override
    public StorageDeviceResponse refreshStorageDevice(Long id) {
        // TODO: 实现刷新存储设备信息的逻辑
        // 这里应该调用系统命令或工具获取最新的存储设备信息
        // 然后更新数据库中的记录
        throw new RuntimeException("功能尚未实现");
    }

    @Override
    public String getStorageDeviceSmartInfo(Long id) {
        // TODO: 实现获取存储设备SMART信息的逻辑
        // 这里应该调用系统命令或工具获取存储设备的SMART信息
        throw new RuntimeException("功能尚未实现");
    }

    @Override
    public String testStorageDevicePerformance(Long id) {
        // TODO: 实现测试存储设备性能的逻辑
        // 这里应该调用系统命令或工具测试存储设备的性能
        throw new RuntimeException("功能尚未实现");
    }

    @Override
    public String formatStorageDevice(Long id, String fileSystem) {
        // TODO: 实现格式化存储设备的逻辑
        // 这里应该调用系统命令或工具格式化存储设备
        throw new RuntimeException("功能尚未实现");
    }

    @Override
    public String wipeStorageDevice(Long id, Boolean force) {
        // TODO: 实现擦除存储设备的逻辑
        // 这里应该调用系统命令或工具擦除存储设备
        throw new RuntimeException("功能尚未实现");
    }

    @Override
    @Transactional(readOnly = true)
    public List<StorageDevice.StorageDeviceType> getStorageDeviceTypes() {
        List<StorageDevice.StorageDeviceType> types = new ArrayList<>();
        for (StorageDevice.StorageDeviceType type : StorageDevice.StorageDeviceType.values()) {
            types.add(type);
        }
        return types;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StorageDevice.StorageDeviceStatus> getStorageDeviceStatuses() {
        List<StorageDevice.StorageDeviceStatus> statuses = new ArrayList<>();
        for (StorageDevice.StorageDeviceStatus status : StorageDevice.StorageDeviceStatus.values()) {
            statuses.add(status);
        }
        return statuses;
    }

    /**
     * 将实体转换为响应DTO
     */
    private StorageDeviceResponse convertToResponse(StorageDevice device) {
        StorageDeviceResponse response = new StorageDeviceResponse();
        BeanUtils.copyProperties(device, response);
        return response;
    }
}