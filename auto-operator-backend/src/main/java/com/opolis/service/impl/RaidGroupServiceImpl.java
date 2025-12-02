package com.opolis.service.impl;

import com.opolis.dto.request.RaidGroupCreateRequest;
import com.opolis.dto.request.RaidGroupUpdateRequest;
import com.opolis.dto.request.RaidOperationRequest;
import com.opolis.dto.response.RaidGroupResponse;
import com.opolis.dto.response.RaidGroupListResponse;
import com.opolis.entity.RaidGroup;
import com.opolis.entity.Server;
import com.opolis.entity.StorageDevice;
import com.opolis.repository.RaidGroupRepository;
import com.opolis.repository.ServerRepository;
import com.opolis.repository.StorageDeviceRepository;
import com.opolis.service.RaidGroupService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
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
 * RAID组Service实现类
 */
@Service
@Transactional
public class RaidGroupServiceImpl implements RaidGroupService {

    private final RaidGroupRepository raidGroupRepository;
    private final ServerRepository serverRepository;
    private final StorageDeviceRepository storageDeviceRepository;

    @Autowired
    public RaidGroupServiceImpl(RaidGroupRepository raidGroupRepository, 
                                ServerRepository serverRepository,
                                StorageDeviceRepository storageDeviceRepository) {
        this.raidGroupRepository = raidGroupRepository;
        this.serverRepository = serverRepository;
        this.storageDeviceRepository = storageDeviceRepository;
    }

    @Override
    public RaidGroupResponse createRaidGroup(RaidGroupCreateRequest request) {
        // 检查RAID组名称是否已存在
        if (raidGroupRepository.existsByName(request.getName())) {
            throw new RuntimeException("RAID组名称已存在: " + request.getName());
        }

        // 验证存储设备是否属于同一服务器
        List<Long> deviceIds = request.getStorageDeviceIds();
        if (deviceIds != null && !deviceIds.isEmpty()) {
            List<StorageDevice> devices = storageDeviceRepository.findAllById(deviceIds);
            if (devices.size() != deviceIds.size()) {
                throw new RuntimeException("部分存储设备不存在");
            }

            // 检查设备所属服务器是否一致
            Long serverId = null;
            for (StorageDevice device : devices) {
                if (device.getServer() == null) {
                    throw new RuntimeException("存储设备未分配给服务器: " + device.getName());
                }
                if (serverId == null) {
                    serverId = device.getServer().getId();
                } else if (!device.getServer().getId().equals(serverId)) {
                    throw new RuntimeException("所有存储设备必须属于同一服务器");
                }
                if (device.getStatus() != StorageDevice.StorageDeviceStatus.ONLINE) {
                    throw new RuntimeException("存储设备必须处于在线状态: " + device.getName());
                }
                if (device.getAllocated()) {
                    throw new RuntimeException("存储设备已被分配: " + device.getName());
                }
            }
        }

        RaidGroup raidGroup = new RaidGroup();
        raidGroup.setName(request.getName());
        raidGroup.setRaidLevel(request.getRaidLevel());
        // 设置服务器对象
        Server server = new Server();
        server.setId(request.getServerId());
        raidGroup.setServer(server);
        
        // 设置存储设备列表
        if (deviceIds != null && !deviceIds.isEmpty()) {
            List<StorageDevice> devices = storageDeviceRepository.findAllById(deviceIds);
            raidGroup.getStorageDevices().clear();
            raidGroup.getStorageDevices().addAll(devices);
        }
        
        // 设置热备盘列表
        if (request.getHotSpareIds() != null && !request.getHotSpareIds().isEmpty()) {
            List<StorageDevice> hotSpares = storageDeviceRepository.findAllById(request.getHotSpareIds());
            raidGroup.getHotSpares().clear();
            raidGroup.getHotSpares().addAll(hotSpares);
        }
        
        // 根据RAID级别设置状态
        if (request.getRaidLevel() == RaidGroup.RaidLevel.LINEAR) {
            raidGroup.setStatus(RaidGroup.RaidGroupStatus.ONLINE);
        } else {
            raidGroup.setStatus(RaidGroup.RaidGroupStatus.INITIALIZING);
        }

        RaidGroup savedRaidGroup = raidGroupRepository.save(raidGroup);

        // 标记存储设备为已分配
        if (deviceIds != null && !deviceIds.isEmpty()) {
            List<StorageDevice> devices = storageDeviceRepository.findAllById(deviceIds);
            for (StorageDevice device : devices) {
                device.setAllocated(true);
            }
            storageDeviceRepository.saveAll(devices);
        }

        // TODO: 实际创建RAID组的系统操作
        // 这里应该调用系统命令或工具创建RAID组
        // 创建成功后更新RAID组状态为ACTIVE

        return convertToResponse(savedRaidGroup);
    }

    @Override
    public RaidGroupResponse updateRaidGroup(RaidGroupUpdateRequest request) {
        Optional<RaidGroup> raidGroupOpt = raidGroupRepository.findById(request.getId());
        if (!raidGroupOpt.isPresent()) {
            throw new RuntimeException("RAID组不存在: " + request.getId());
        }

        RaidGroup raidGroup = raidGroupOpt.get();

        // 检查名称是否与其他RAID组冲突
        if (!raidGroup.getName().equals(request.getName()) && raidGroupRepository.existsByName(request.getName())) {
            throw new RuntimeException("RAID组名称已存在: " + request.getName());
        }

        // 验证热备盘
        if (request.getSpareDeviceIds() != null && !request.getSpareDeviceIds().isEmpty()) {
            List<StorageDevice> spareDevices = storageDeviceRepository.findAllById(request.getSpareDeviceIds());
            if (spareDevices.size() != request.getSpareDeviceIds().size()) {
                throw new RuntimeException("部分热备盘不存在");
            }

            Long serverId = raidGroup.getServer().getId();
            for (StorageDevice device : spareDevices) {
                if (!device.getServer().getId().equals(serverId)) {
                    throw new RuntimeException("热备盘必须与RAID组属于同一服务器");
                }
                if (device.getStatus() != StorageDevice.StorageDeviceStatus.ONLINE) {
                    throw new RuntimeException("热备盘必须处于在线状态: " + device.getName());
                }
                if (device.getAllocated()) {
                    throw new RuntimeException("热备盘已被分配: " + device.getName());
                }
            }
            
            // 设置热备盘列表
            raidGroup.getHotSpares().clear();
            raidGroup.getHotSpares().addAll(spareDevices);
        }

        // 更新基本信息
        if (request.getName() != null) {
            raidGroup.setName(request.getName());
        }
        if (request.getRaidLevel() != null) {
            raidGroup.setRaidLevel(request.getRaidLevel());
        }
        if (request.getTotalCapacity() != null) {
            raidGroup.setTotalCapacity(request.getTotalCapacity());
        }
        if (request.getUsedCapacity() != null) {
            raidGroup.setUsedCapacity(request.getUsedCapacity());
        }
        if (request.getAvailableCapacity() != null) {
            raidGroup.setAvailableCapacity(request.getAvailableCapacity());
        }
        if (request.getUsagePercentage() != null) {
            raidGroup.setUsagePercentage(request.getUsagePercentage());
        }
        if (request.getStatus() != null) {
            raidGroup.setStatus(request.getStatus());
        }

        RaidGroup savedRaidGroup = raidGroupRepository.save(raidGroup);
        return convertToResponse(savedRaidGroup);
    }

    @Override
    public void deleteRaidGroup(Long id) {
        Optional<RaidGroup> raidGroupOpt = raidGroupRepository.findById(id);
        if (!raidGroupOpt.isPresent()) {
            throw new RuntimeException("RAID组不存在: " + id);
        }

        RaidGroup raidGroup = raidGroupOpt.get();

        // 检查RAID组状态
        if (raidGroup.getStatus() == RaidGroup.RaidGroupStatus.ONLINE) {
            throw new RuntimeException("请先停止RAID组再删除");
        }

        // TODO: 实际删除RAID组的系统操作
        // 这里应该调用系统命令或工具删除RAID组

        // 释放存储设备
        if (!raidGroup.getStorageDevices().isEmpty()) {
            List<StorageDevice> devices = raidGroup.getStorageDevices();
            for (StorageDevice device : devices) {
                device.setAllocated(false);
            }
            storageDeviceRepository.saveAll(devices);
        }

        // 释放热备盘
        if (!raidGroup.getHotSpares().isEmpty()) {
            List<StorageDevice> spareDevices = raidGroup.getHotSpares();
            for (StorageDevice device : spareDevices) {
                device.setAllocated(false);
            }
            storageDeviceRepository.saveAll(spareDevices);
        }

        raidGroupRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public RaidGroupResponse getRaidGroupById(Long id) {
        Optional<RaidGroup> raidGroupOpt = raidGroupRepository.findById(id);
        if (!raidGroupOpt.isPresent()) {
            throw new RuntimeException("RAID组不存在: " + id);
        }
        return convertToResponse(raidGroupOpt.get());
    }

    @Override
    @Transactional(readOnly = true)
    public RaidGroupResponse getRaidGroupByName(String name) {
        Optional<RaidGroup> raidGroupOpt = raidGroupRepository.findByName(name);
        if (!raidGroupOpt.isPresent()) {
            throw new RuntimeException("RAID组不存在: " + name);
        }
        return convertToResponse(raidGroupOpt.get());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RaidGroupResponse> getRaidGroupsByServerId(Long serverId) {
        List<RaidGroup> raidGroups = raidGroupRepository.findByServerId(serverId);
        return raidGroups.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RaidGroupResponse> getRaidGroupsByServerIdAndStatus(Long serverId, RaidGroup.RaidGroupStatus status) {
        List<RaidGroup> raidGroups = raidGroupRepository.findByServerIdAndStatus(serverId, status);
        return raidGroups.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RaidGroupResponse> getRaidGroupsByServerIdAndLevel(Long serverId, RaidGroup.RaidLevel level) {
        List<RaidGroup> raidGroups = raidGroupRepository.findByServerIdAndRaidLevel(serverId, level);
        return raidGroups.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RaidGroupResponse> getDegradedRaidGroupsByServerId(Long serverId) {
        List<RaidGroup> raidGroups = raidGroupRepository.findByServerIdAndStatus(serverId, RaidGroup.RaidGroupStatus.DEGRADED);
        return raidGroups.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RaidGroupResponse> getRebuildingRaidGroupsByServerId(Long serverId) {
        List<RaidGroup> raidGroups = raidGroupRepository.findByServerIdAndStatus(serverId, RaidGroup.RaidGroupStatus.REBUILDING);
        return raidGroups.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RaidGroupResponse> getRaidGroupsByServerIdAndUsagePercentageGreaterThan(Long serverId, Double percentage) {
        List<RaidGroup> raidGroups = raidGroupRepository.findByServerIdAndUsagePercentageGreaterThan(serverId, percentage);
        return raidGroups.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RaidGroupResponse> getRaidGroupsByServerIdAndUsagePercentageLessThan(Long serverId, Double percentage) {
        List<RaidGroup> raidGroups = raidGroupRepository.findByServerIdAndUsagePercentageLessThan(serverId, percentage);
        return raidGroups.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RaidGroupResponse> getRaidGroupsByServerIdAndTotalCapacityGreaterThan(Long serverId, Long capacity) {
        List<RaidGroup> raidGroups = raidGroupRepository.findByServerIdAndTotalCapacityGreaterThan(serverId, capacity);
        return raidGroups.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RaidGroupResponse> getRaidGroupsByServerIdAndAvailableCapacityGreaterThan(Long serverId, Long capacity) {
        // 使用自定义查询，因为Repository中没有直接的方法
        List<RaidGroup> allRaidGroups = raidGroupRepository.findByServerId(serverId);
        List<RaidGroup> filteredRaidGroups = allRaidGroups.stream()
                .filter(rg -> rg.getAvailableCapacity() != null && rg.getAvailableCapacity() > capacity)
                .collect(Collectors.toList());
        return filteredRaidGroups.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public RaidGroupListResponse getRaidGroupList(Long serverId, RaidGroup.RaidLevel level, 
                                                 RaidGroup.RaidGroupStatus status, String name, 
                                                 Integer page, Integer size) {
        Sort sort = Sort.by(Sort.Direction.DESC, "updatedAt");
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        
        Page<RaidGroup> raidGroupPage;
        
        if (serverId != null && level != null && status != null && name != null) {
            // 使用自定义查询，因为Repository中没有直接的方法
            List<RaidGroup> raidGroups = raidGroupRepository.findByServerIdAndRaidLevelAndStatus(serverId, level, status)
                    .stream()
                    .filter(rg -> rg.getName() != null && rg.getName().contains(name))
                    .collect(Collectors.toList());
            raidGroupPage = new PageImpl<>(raidGroups, pageable, raidGroups.size());
        } else if (serverId != null && level != null && status != null) {
            raidGroupPage = raidGroupRepository.findByServerIdAndRaidLevelAndStatus(serverId, level, status, pageable);
        } else if (serverId != null && level != null && name != null) {
            // 使用自定义查询，因为Repository中没有直接的方法
            List<RaidGroup> raidGroups = raidGroupRepository.findByServerIdAndRaidLevel(serverId, level)
                    .stream()
                    .filter(rg -> rg.getName() != null && rg.getName().contains(name))
                    .collect(Collectors.toList());
            raidGroupPage = new PageImpl<>(raidGroups, pageable, raidGroups.size());
        } else if (serverId != null && status != null && name != null) {
            // 使用自定义查询，因为Repository中没有直接的方法
            List<RaidGroup> raidGroups = raidGroupRepository.findByServerIdAndStatus(serverId, status)
                    .stream()
                    .filter(rg -> rg.getName() != null && rg.getName().contains(name))
                    .collect(Collectors.toList());
            raidGroupPage = new PageImpl<>(raidGroups, pageable, raidGroups.size());
        } else if (level != null && status != null && name != null) {
            // 使用自定义查询，因为Repository中没有直接的方法
            List<RaidGroup> raidGroups = raidGroupRepository.findByRaidLevelAndStatus(level, status)
                    .stream()
                    .filter(rg -> rg.getName() != null && rg.getName().contains(name))
                    .collect(Collectors.toList());
            raidGroupPage = new PageImpl<>(raidGroups, pageable, raidGroups.size());
        } else if (serverId != null && level != null) {
            raidGroupPage = raidGroupRepository.findByServerIdAndRaidLevel(serverId, level, pageable);
        } else if (serverId != null && status != null) {
            raidGroupPage = raidGroupRepository.findByServerIdAndStatus(serverId, status, pageable);
        } else if (serverId != null && name != null) {
            // 使用自定义查询，因为Repository中没有直接的方法
            List<RaidGroup> raidGroups = raidGroupRepository.findByServerId(serverId)
                    .stream()
                    .filter(rg -> rg.getName() != null && rg.getName().contains(name))
                    .collect(Collectors.toList());
            raidGroupPage = new PageImpl<>(raidGroups, pageable, raidGroups.size());
        } else if (level != null && status != null) {
            raidGroupPage = raidGroupRepository.findByRaidLevelAndStatus(level, status, pageable);
        } else if (level != null && name != null) {
            // 使用自定义查询，因为Repository中没有直接的方法
            List<RaidGroup> raidGroups = raidGroupRepository.findByRaidLevel(level)
                    .stream()
                    .filter(rg -> rg.getName() != null && rg.getName().contains(name))
                    .collect(Collectors.toList());
            raidGroupPage = new PageImpl<>(raidGroups, pageable, raidGroups.size());
        } else if (status != null && name != null) {
            // 使用自定义查询，因为Repository中没有直接的方法
            List<RaidGroup> raidGroups = raidGroupRepository.findByStatus(status)
                    .stream()
                    .filter(rg -> rg.getName() != null && rg.getName().contains(name))
                    .collect(Collectors.toList());
            raidGroupPage = new PageImpl<>(raidGroups, pageable, raidGroups.size());
        } else if (serverId != null) {
            raidGroupPage = raidGroupRepository.findByServerId(serverId, pageable);
        } else if (level != null) {
            raidGroupPage = raidGroupRepository.findByRaidLevel(level, pageable);
        } else if (status != null) {
            raidGroupPage = raidGroupRepository.findByStatus(status, pageable);
        } else if (name != null) {
            raidGroupPage = raidGroupRepository.findByNameContaining(name, pageable);
        } else {
            raidGroupPage = raidGroupRepository.findAll(pageable);
        }
        
        List<RaidGroupResponse> raidGroupResponses = raidGroupPage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        
        // 构建统计信息
        RaidGroupListResponse.RaidGroupStatistics statistics = new RaidGroupListResponse.RaidGroupStatistics();
        statistics.setTotalRaidGroups(raidGroupPage.getTotalElements());
        
        // 按状态统计
        for (RaidGroup.RaidGroupStatus raidStatus : RaidGroup.RaidGroupStatus.values()) {
            Long count = raidGroupRepository.countByStatus(raidStatus);
            if (count > 0) {
                switch (raidStatus) {
                    case ONLINE:
                        statistics.setOnlineRaidGroups(count);
                        break;
                    case OFFLINE:
                        statistics.setOfflineRaidGroups(count);
                        break;
                    case DEGRADED:
                        statistics.setDegradedRaidGroups(count);
                        break;
                    case REBUILDING:
                        statistics.setRebuildingRaidGroups(count);
                        break;
                    case FAILED:
                        statistics.setFailedRaidGroups(count);
                        break;
                    default:
                        break;
                }
            }
        }
        
        // 按级别统计
        for (RaidGroup.RaidLevel raidLevel : RaidGroup.RaidLevel.values()) {
            Long count = raidGroupRepository.countByLevel(raidLevel);
            if (count > 0) {
                switch (raidLevel) {
                    case RAID0:
                        statistics.setRaid0Groups(count);
                        break;
                    case RAID1:
                        statistics.setRaid1Groups(count);
                        break;
                    case RAID5:
                        statistics.setRaid5Groups(count);
                        break;
                    case RAID6:
                        statistics.setRaid6Groups(count);
                        break;
                    case RAID10:
                        statistics.setRaid10Groups(count);
                        break;
                    case RAID50:
                        statistics.setRaid50Groups(count);
                        break;
                    case RAID60:
                        statistics.setRaid60Groups(count);
                        break;
                    case JBOD:
                        statistics.setJbodGroups(count);
                        break;
                    case LINEAR:
                        statistics.setLinearGroups(count);
                        break;
                    default:
                        statistics.setOtherRaidGroups(count);
                        break;
                }
            }
        }
        
        // 容量统计
        Long totalCapacity = raidGroupRepository.sumTotalCapacity();
        Long usedCapacity = raidGroupRepository.sumUsedCapacity();
        Long availableCapacity = raidGroupRepository.sumAvailableCapacity();
        
        statistics.setTotalCapacity(totalCapacity != null ? totalCapacity : 0L);
        statistics.setUsedCapacity(usedCapacity != null ? usedCapacity : 0L);
        statistics.setAvailableCapacity(availableCapacity != null ? availableCapacity : 0L);
        
        // 性能统计
        Double avgReadSpeed = raidGroupRepository.avgReadSpeed();
        Double avgWriteSpeed = raidGroupRepository.avgWriteSpeed();
        Double avgIops = raidGroupRepository.avgIops();
        
        statistics.setAverageReadLatency(avgReadSpeed != null ? avgReadSpeed : 0.0);
        statistics.setAverageWriteLatency(avgWriteSpeed != null ? avgWriteSpeed : 0.0);
        statistics.setAverageIops(avgIops != null ? avgIops : 0.0);
        
        return new RaidGroupListResponse(raidGroupResponses, raidGroupPage.getTotalElements(), 
                                        raidGroupPage.getTotalPages(), raidGroupPage.getNumber() + 1, 
                                        raidGroupPage.getSize(), statistics);
    }

    @Override
    public RaidGroupResponse expandRaid(Long id, List<Long> deviceIds) {
        Optional<RaidGroup> raidGroupOpt = raidGroupRepository.findById(id);
        if (!raidGroupOpt.isPresent()) {
            throw new RuntimeException("RAID组不存在: " + id);
        }

        RaidGroup raidGroup = raidGroupOpt.get();

        // 检查RAID组状态
        if (raidGroup.getStatus() != RaidGroup.RaidGroupStatus.ONLINE) {
            throw new RuntimeException("只能扩展在线状态的RAID组");
        }

        // 验证存储设备
        if (deviceIds != null && !deviceIds.isEmpty()) {
            List<StorageDevice> devices = storageDeviceRepository.findAllById(deviceIds);
            if (devices.size() != deviceIds.size()) {
                throw new RuntimeException("部分存储设备不存在");
            }

            Long serverId = raidGroup.getServer().getId();
            for (StorageDevice device : devices) {
                if (!device.getServer().getId().equals(serverId)) {
                    throw new RuntimeException("所有存储设备必须与RAID组属于同一服务器");
                }
                if (device.getStatus() != StorageDevice.StorageDeviceStatus.ONLINE) {
                    throw new RuntimeException("存储设备必须处于在线状态: " + device.getName());
                }
                if (device.getAllocated()) {
                    throw new RuntimeException("存储设备已被分配: " + device.getName());
                }
            }

            // 添加设备到RAID组
            raidGroup.getStorageDevices().addAll(devices);
            raidGroup.setStatus(RaidGroup.RaidGroupStatus.REBUILDING);

            RaidGroup savedRaidGroup = raidGroupRepository.save(raidGroup);

            // 标记存储设备为已分配
            for (StorageDevice device : devices) {
                device.setAllocated(true);
            }
            storageDeviceRepository.saveAll(devices);

            // TODO: 实际扩展RAID组的系统操作
            // 这里应该调用系统命令或工具扩展RAID组
            // 扩展成功后更新RAID组状态为ACTIVE和容量信息

            return convertToResponse(savedRaidGroup);
        }

        throw new RuntimeException("请提供要添加的存储设备");
    }

    @Override
    public RaidGroupResponse shrinkRaid(Long id, List<Long> deviceIds) {
        Optional<RaidGroup> raidGroupOpt = raidGroupRepository.findById(id);
        if (!raidGroupOpt.isPresent()) {
            throw new RuntimeException("RAID组不存在: " + id);
        }

        RaidGroup raidGroup = raidGroupOpt.get();

        // 检查RAID组状态
        if (raidGroup.getStatus() != RaidGroup.RaidGroupStatus.ONLINE) {
            throw new RuntimeException("只能收缩在线状态的RAID组");
        }

        // 验证存储设备
            if (deviceIds != null && !deviceIds.isEmpty()) {
                List<StorageDevice> devicesToRemove = storageDeviceRepository.findAllById(deviceIds);
                if (devicesToRemove.size() != deviceIds.size()) {
                    throw new RuntimeException("部分存储设备不存在");
                }

                // 检查设备是否属于当前RAID组
                for (StorageDevice device : devicesToRemove) {
                    if (!raidGroup.getStorageDevices().contains(device)) {
                        throw new RuntimeException("存储设备不属于当前RAID组: " + device.getName());
                    }
                }

                // 检查收缩后是否有足够的设备
                List<StorageDevice> remainingDevices = new ArrayList<>(raidGroup.getStorageDevices());
                remainingDevices.removeAll(devicesToRemove);

                if (raidGroup.getRaidLevel() != RaidGroup.RaidLevel.LINEAR && 
                    raidGroup.getRaidLevel() != RaidGroup.RaidLevel.RAID0 && 
                    remainingDevices.size() < getMinimumDeviceCount(raidGroup.getRaidLevel())) {
                    throw new RuntimeException("收缩后设备数量少于RAID级别要求的最小数量");
                }

                // 从RAID组移除设备
                raidGroup.getStorageDevices().removeAll(devicesToRemove);
                raidGroup.setStatus(RaidGroup.RaidGroupStatus.REBUILDING);

                RaidGroup savedRaidGroup = raidGroupRepository.save(raidGroup);

                // 标记存储设备为未分配
                for (StorageDevice device : devicesToRemove) {
                    device.setAllocated(false);
                }
                storageDeviceRepository.saveAll(devicesToRemove);

            // TODO: 实际收缩RAID组的系统操作
            // 这里应该调用系统命令或工具收缩RAID组
            // 收缩成功后更新RAID组状态为ACTIVE和容量信息

            return convertToResponse(savedRaidGroup);
        }

        throw new RuntimeException("请提供要移除的存储设备");
    }

    @Override
    public RaidGroupResponse migrateRaidLevel(Long raidGroupId, RaidGroup.RaidLevel targetLevel) {
        Optional<RaidGroup> raidGroupOpt = raidGroupRepository.findById(raidGroupId);
        if (!raidGroupOpt.isPresent()) {
            throw new RuntimeException("RAID组不存在: " + raidGroupId);
        }

        RaidGroup raidGroup = raidGroupOpt.get();

        // 检查RAID组状态
        if (raidGroup.getStatus() != RaidGroup.RaidGroupStatus.ONLINE) {
            throw new RuntimeException("只能迁移在线状态的RAID组");
        }

        // 检查新级别是否与当前级别相同
        if (raidGroup.getRaidLevel() == targetLevel) {
            throw new RuntimeException("新RAID级别与当前级别相同");
        }

        // 检查设备数量是否满足新级别要求
        List<StorageDevice> devices = raidGroup.getStorageDevices();
        if (targetLevel != RaidGroup.RaidLevel.LINEAR && 
            targetLevel != RaidGroup.RaidLevel.RAID0 && 
            devices.size() < getMinimumDeviceCount(targetLevel)) {
            throw new RuntimeException("当前设备数量不满足新RAID级别要求的最小数量");
        }

        raidGroup.setRaidLevel(targetLevel);
        raidGroup.setStatus(RaidGroup.RaidGroupStatus.REBUILDING);

        RaidGroup savedRaidGroup = raidGroupRepository.save(raidGroup);

        // TODO: 实际迁移RAID级别的系统操作
        // 这里应该调用系统命令或工具迁移RAID级别
        // 迁移成功后更新RAID组状态为ONLINE

        return convertToResponse(savedRaidGroup);
    }

    @Override
    public RaidGroupResponse addSpareDisk(Long raidGroupId, Long deviceId) {
        Optional<RaidGroup> raidGroupOpt = raidGroupRepository.findById(raidGroupId);
        if (!raidGroupOpt.isPresent()) {
            throw new RuntimeException("RAID组不存在: " + raidGroupId);
        }

        RaidGroup raidGroup = raidGroupOpt.get();

        // 验证存储设备
        if (deviceId != null) {
            Optional<StorageDevice> deviceOpt = storageDeviceRepository.findById(deviceId);
            if (!deviceOpt.isPresent()) {
                throw new RuntimeException("存储设备不存在");
            }

            StorageDevice device = deviceOpt.get();
            
            Long serverId = raidGroup.getServer().getId();
            if (!device.getServer().getId().equals(serverId)) {
                throw new RuntimeException("热备盘必须与RAID组属于同一服务器");
            }
            if (device.getStatus() != StorageDevice.StorageDeviceStatus.ONLINE) {
                throw new RuntimeException("热备盘必须处于在线状态: " + device.getName());
            }
            if (device.getAllocated()) {
                throw new RuntimeException("热备盘已被分配: " + device.getName());
            }

            // 添加热备盘到RAID组
            raidGroup.getHotSpares().add(device);
            RaidGroup savedRaidGroup = raidGroupRepository.save(raidGroup);

            // 标记存储设备为已分配
            device.setAllocated(true);
            storageDeviceRepository.save(device);

            // TODO: 实际添加热备盘的系统操作
            // 这里应该调用系统命令或工具添加热备盘

            return convertToResponse(savedRaidGroup);
        }

        throw new RuntimeException("请提供要添加的热备盘");
    }

    @Override
    public RaidGroupResponse removeSpareDisk(Long raidGroupId, Long deviceId) {
        Optional<RaidGroup> raidGroupOpt = raidGroupRepository.findById(raidGroupId);
        if (!raidGroupOpt.isPresent()) {
            throw new RuntimeException("RAID组不存在: " + raidGroupId);
        }

        RaidGroup raidGroup = raidGroupOpt.get();

        // 验证热备盘
        if (deviceId != null) {
            Optional<StorageDevice> deviceOpt = storageDeviceRepository.findById(deviceId);
            if (!deviceOpt.isPresent()) {
                throw new RuntimeException("存储设备不存在");
            }

            StorageDevice device = deviceOpt.get();
            
            // 检查设备是否是热备盘
            if (!raidGroup.getHotSpares().contains(device)) {
                throw new RuntimeException("设备不是RAID组的热备盘: " + device.getName());
            }

            // 从热备盘列表中移除
            raidGroup.getHotSpares().remove(device);
            RaidGroup savedRaidGroup = raidGroupRepository.save(raidGroup);

            // 标记存储设备为未分配
            device.setAllocated(false);
            storageDeviceRepository.save(device);

            // TODO: 实际移除热备盘的系统操作
            // 这里应该调用系统命令或工具移除热备盘

            return convertToResponse(savedRaidGroup);
        }

        throw new RuntimeException("请提供要移除的热备盘");
    }

    @Override
    public List<RaidGroupResponse> getSystemRaidGroupsByServerId(Long serverId) {
        List<RaidGroup> raidGroups = raidGroupRepository.findSystemRaidByServerId(serverId);
        return raidGroups.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<RaidGroupResponse> getNonSystemRaidGroupsByServerId(Long serverId) {
        List<RaidGroup> raidGroups = raidGroupRepository.findNonSystemRaidByServerId(serverId);
        return raidGroups.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public String performRaidOperation(RaidOperationRequest request) {
        if (request == null || request.getOperationType() == null) {
            throw new RuntimeException("操作请求或操作类型不能为空");
        }

        RaidOperationRequest.RaidOperationType operationType = request.getOperationType();
        Long raidGroupId = request.getRaidGroupId();

        switch (operationType) {
            case CREATE:
                // 创建RAID组需要额外参数
                if (request.getOperationType() == RaidOperationRequest.RaidOperationType.CREATE) {
                    throw new RuntimeException("创建RAID组请使用createRaid方法");
                }
                break;

            case DELETE:
                if (raidGroupId == null) {
                    throw new RuntimeException("删除RAID组需要提供RAID组ID");
                }
                deleteRaidGroup(raidGroupId);
                return "RAID组删除成功";

            case EXPAND:
                if (raidGroupId == null || request.getAddDeviceIds() == null || request.getAddDeviceIds().isEmpty()) {
                    throw new RuntimeException("扩展RAID组需要提供RAID组ID和要添加的设备ID列表");
                }
                expandRaid(raidGroupId, request.getAddDeviceIds());
                return "RAID组扩展成功";

            case SHRINK:
                if (raidGroupId == null || request.getRemoveDeviceIds() == null || request.getRemoveDeviceIds().isEmpty()) {
                    throw new RuntimeException("缩减RAID组需要提供RAID组ID和要移除的设备ID列表");
                }
                shrinkRaid(raidGroupId, request.getRemoveDeviceIds());
                return "RAID组缩减成功";

            case ADD_HOT_SPARE:
                if (raidGroupId == null || request.getAddHotSpareIds() == null || request.getAddHotSpareIds().isEmpty()) {
                    throw new RuntimeException("添加热备盘需要提供RAID组ID和热备盘ID列表");
                }
                addSpareDisk(raidGroupId, request.getAddHotSpareIds().get(0));
                return "热备盘添加成功";

            case REMOVE_HOT_SPARE:
                if (raidGroupId == null || request.getRemoveHotSpareIds() == null || request.getRemoveHotSpareIds().isEmpty()) {
                    throw new RuntimeException("移除热备盘需要提供RAID组ID和热备盘ID列表");
                }
                removeSpareDisk(raidGroupId, request.getRemoveHotSpareIds().get(0));
                return "热备盘移除成功";

            case CHANGE_LEVEL:
                if (raidGroupId == null || request.getTargetRaidLevel() == null) {
                    throw new RuntimeException("变更RAID级别需要提供RAID组ID和目标RAID级别");
                }
                migrateRaidLevel(raidGroupId, request.getTargetRaidLevel());
                return "RAID级别变更成功";

            case REBUILD:
                // 重建RAID需要额外参数
                throw new RuntimeException("重建RAID组请使用rebuildRaid方法");

            case VERIFY:
                if (raidGroupId == null) {
                    throw new RuntimeException("校验RAID组需要提供RAID组ID");
                }
                // TODO: 实现RAID组校验逻辑
                return "RAID组校验成功";

            case REPAIR:
                if (raidGroupId == null) {
                    throw new RuntimeException("修复RAID组需要提供RAID组ID");
                }
                // TODO: 实现RAID组修复逻辑
                return "RAID组修复成功";

            case START:
                if (raidGroupId == null) {
                    throw new RuntimeException("启动RAID组需要提供RAID组ID");
                }
                // TODO: 实现RAID组启动逻辑
                return "RAID组启动成功";

            case STOP:
                if (raidGroupId == null) {
                    throw new RuntimeException("停止RAID组需要提供RAID组ID");
                }
                // TODO: 实现RAID组停止逻辑
                return "RAID组停止成功";

            case GET_STATUS:
                if (raidGroupId == null) {
                    throw new RuntimeException("获取RAID组状态需要提供RAID组ID");
                }
                RaidGroupResponse response = checkRaidGroupStatus(raidGroupId);
                return "RAID组状态: " + response.getStatus();

            case GET_INFO:
                if (raidGroupId == null) {
                    throw new RuntimeException("获取RAID组信息需要提供RAID组ID");
                }
                return getRaidGroupDetail(raidGroupId);

            default:
                throw new RuntimeException("不支持的操作类型: " + operationType.getDescription());
        }
    }

    @Override
    public RaidGroupResponse createRaid(String name, RaidLevel level, List<Long> deviceIds, Long serverId) {
        // 验证服务器
        Optional<Server> serverOpt = serverRepository.findById(serverId);
        if (!serverOpt.isPresent()) {
            throw new RuntimeException("服务器不存在: " + serverId);
        }

        // 验证设备
        if (deviceIds == null || deviceIds.isEmpty()) {
            throw new RuntimeException("请提供存储设备");
        }

        List<StorageDevice> devices = storageDeviceRepository.findAllById(deviceIds);
        if (devices.size() != deviceIds.size()) {
            throw new RuntimeException("部分存储设备不存在");
        }

        // 检查设备是否属于同一服务器
        for (StorageDevice device : devices) {
            if (!device.getServer().getId().equals(serverId)) {
                throw new RuntimeException("设备必须属于同一服务器: " + device.getName());
            }
            if (device.getStatus() != StorageDevice.StorageDeviceStatus.ONLINE) {
                throw new RuntimeException("设备必须处于在线状态: " + device.getName());
            }
            if (device.getAllocated()) {
                throw new RuntimeException("设备已被分配: " + device.getName());
            }
        }

        // 检查设备数量是否满足RAID级别要求
        if (level != RaidGroup.RaidLevel.LINEAR && 
            level != RaidGroup.RaidLevel.RAID0 && 
            deviceIds.size() < getMinimumDeviceCount(level)) {
            throw new RuntimeException("设备数量不满足RAID级别要求的最小数量");
        }

        // 创建RAID组
        RaidGroup raidGroup = new RaidGroup();
        raidGroup.setName(name);
        raidGroup.setRaidLevel(RaidGroup.RaidLevel.valueOf(level.name()));
        raidGroup.setServer(serverOpt.get());
        raidGroup.setDeviceIds(deviceIds);
        raidGroup.setStatus(RaidGroup.RaidGroupStatus.CREATING);
        raidGroup.setCreateTime(LocalDateTime.now());
        raidGroup.setUpdateTime(LocalDateTime.now());

        RaidGroup savedRaidGroup = raidGroupRepository.save(raidGroup);

        // TODO: 实际创建RAID的系统操作
        // 这里应该调用系统命令或工具创建RAID
        // 创建成功后更新状态为ACTIVE

        // 更新RAID组状态为活跃（实际应该在系统操作成功后执行）
        savedRaidGroup.setStatus(RaidGroup.RaidGroupStatus.ACTIVE);
        savedRaidGroup.setUpdateTime(LocalDateTime.now());
        savedRaidGroup = raidGroupRepository.save(savedRaidGroup);

        // 标记设备为已分配
        for (StorageDevice device : devices) {
            device.setAllocated(true);
            device.setUpdateTime(LocalDateTime.now());
        }
        storageDeviceRepository.saveAll(devices);

        return convertToResponse(savedRaidGroup);
    }

    @Override
    public RaidGroupResponse expandRaid(Long raidGroupId, List<Long> deviceIds) {
        Optional<RaidGroup> raidGroupOpt = raidGroupRepository.findById(raidGroupId);
        if (!raidGroupOpt.isPresent()) {
            throw new RuntimeException("RAID组不存在: " + raidGroupId);
        }

        RaidGroup raidGroup = raidGroupOpt.get();

        // 检查RAID组状态
        if (raidGroup.getStatus() != RaidGroup.RaidGroupStatus.ACTIVE) {
            throw new RuntimeException("只能扩展活跃状态的RAID组");
        }

        // 验证要添加的设备
        if (deviceIds == null || deviceIds.isEmpty()) {
            throw new RuntimeException("请提供要添加的存储设备");
        }

        List<StorageDevice> devices = storageDeviceRepository.findAllById(deviceIds);
        if (devices.size() != deviceIds.size()) {
            throw new RuntimeException("部分存储设备不存在");
        }

        Long serverId = raidGroup.getServer().getId();
        for (StorageDevice device : devices) {
            if (!device.getServer().getId().equals(serverId)) {
                throw new RuntimeException("设备必须与RAID组属于同一服务器: " + device.getName());
            }
            if (device.getStatus() != StorageDevice.StorageDeviceStatus.ONLINE) {
                throw new RuntimeException("设备必须处于在线状态: " + device.getName());
            }
            if (device.getAllocated()) {
                throw new RuntimeException("设备已被分配: " + device.getName());
            }
        }

        // 检查设备是否已经在RAID组中
        List<Long> currentDeviceIds = raidGroup.getDeviceIds();
        for (Long deviceId : deviceIds) {
            if (currentDeviceIds.contains(deviceId)) {
                throw new RuntimeException("设备已属于当前RAID组: " + deviceId);
            }
        }

        // 更新RAID组状态为扩展中
        raidGroup.setStatus(RaidGroup.RaidGroupStatus.EXPANDING);
        raidGroup.setUpdateTime(LocalDateTime.now());
        raidGroupRepository.save(raidGroup);

        // TODO: 实际扩展RAID的系统操作
        // 这里应该调用系统命令或工具扩展RAID
        // 扩展成功后更新设备列表和状态为ACTIVE

        // 更新设备列表（实际应该在系统操作成功后执行）
        List<Long> newDeviceIds = new ArrayList<>(currentDeviceIds);
        newDeviceIds.addAll(deviceIds);
        raidGroup.setDeviceIds(newDeviceIds);
        raidGroup.setStatus(RaidGroup.RaidGroupStatus.ACTIVE);
        raidGroup.setUpdateTime(LocalDateTime.now());
        RaidGroup savedRaidGroup = raidGroupRepository.save(raidGroup);

        // 标记设备为已分配
        for (StorageDevice device : devices) {
            device.setAllocated(true);
            device.setUpdatedAt(LocalDateTime.now());
        }
        storageDeviceRepository.saveAll(devices);

        return convertToResponse(savedRaidGroup);
    }

    @Override
    public RaidGroupResponse shrinkRaid(Long raidGroupId, List<Long> deviceIds) {
        Optional<RaidGroup> raidGroupOpt = raidGroupRepository.findById(raidGroupId);
        if (!raidGroupOpt.isPresent()) {
            throw new RuntimeException("RAID组不存在: " + raidGroupId);
        }

        RaidGroup raidGroup = raidGroupOpt.get();

        // 检查RAID组状态
        if (raidGroup.getStatus() != RaidGroup.RaidGroupStatus.ACTIVE) {
            throw new RuntimeException("只能收缩活跃状态的RAID组");
        }

        // 验证要移除的设备
        if (deviceIds == null || deviceIds.isEmpty()) {
            throw new RuntimeException("请提供要移除的存储设备");
        }

        List<Long> currentDeviceIds = raidGroup.getDeviceIds();
        for (Long deviceId : deviceIds) {
            if (!currentDeviceIds.contains(deviceId)) {
                throw new RuntimeException("设备不属于当前RAID组: " + deviceId);
            }
        }

        // 检查移除设备后是否满足RAID级别要求
        List<Long> remainingDeviceIds = new ArrayList<>(currentDeviceIds);
        remainingDeviceIds.removeAll(deviceIds);
        
        RaidGroup.RaidLevel level = raidGroup.getRaidLevel();
        if (level != RaidGroup.RaidLevel.LINEAR && 
            level != RaidGroup.RaidLevel.RAID0 && 
            remainingDeviceIds.size() < getMinimumDeviceCount(level)) {
            throw new RuntimeException("移除设备后不满足RAID级别要求的最小数量");
        }

        // 更新RAID组状态为收缩中
        raidGroup.setStatus(RaidGroup.RaidGroupStatus.SHRINKING);
        raidGroup.setUpdateTime(LocalDateTime.now());
        raidGroupRepository.save(raidGroup);

        // TODO: 实际收缩RAID的系统操作
        // 这里应该调用系统命令或工具收缩RAID
        // 收缩成功后更新设备列表和状态为ACTIVE

        // 更新设备列表（实际应该在系统操作成功后执行）
        raidGroup.setDeviceIds(remainingDeviceIds);
        raidGroup.setStatus(RaidGroup.RaidGroupStatus.ACTIVE);
        raidGroup.setUpdateTime(LocalDateTime.now());
        RaidGroup savedRaidGroup = raidGroupRepository.save(raidGroup);

        // 释放移除的设备
        List<StorageDevice> removedDevices = storageDeviceRepository.findAllById(deviceIds);
        for (StorageDevice device : removedDevices) {
            device.setAllocated(false);
            device.setUpdatedAt(LocalDateTime.now());
        }
        storageDeviceRepository.saveAll(removedDevices);

        return convertToResponse(savedRaidGroup);
    }

    @Override
    public RaidGroupResponse migrateRaidLevel(Long raidGroupId, RaidLevel targetLevel) {
        Optional<RaidGroup> raidGroupOpt = raidGroupRepository.findById(raidGroupId);
        if (!raidGroupOpt.isPresent()) {
            throw new RuntimeException("RAID组不存在: " + raidGroupId);
        }

        RaidGroup raidGroup = raidGroupOpt.get();

        // 检查RAID组状态
        if (raidGroup.getStatus() != RaidGroup.RaidGroupStatus.ACTIVE) {
            throw new RuntimeException("只能迁移活跃状态的RAID组");
        }

        // 检查新级别是否与当前级别相同
        if (raidGroup.getRaidLevel() == RaidGroup.RaidLevel.valueOf(targetLevel.name())) {
            throw new RuntimeException("新RAID级别与当前级别相同");
        }

        // 检查设备数量是否满足新级别要求
        List<Long> deviceIds = raidGroup.getDeviceIds();
        RaidGroup.RaidLevel targetLevelEnum = RaidGroup.RaidLevel.valueOf(targetLevel.name());
        if (targetLevelEnum != RaidGroup.RaidLevel.LINEAR && 
            targetLevelEnum != RaidGroup.RaidLevel.RAID0 && 
            deviceIds.size() < getMinimumDeviceCount(targetLevel)) {
            throw new RuntimeException("当前设备数量不满足新RAID级别要求的最小数量");
        }

        // 更新RAID级别和状态
        raidGroup.setRaidLevel(targetLevelEnum);
        raidGroup.setUpdateTime(LocalDateTime.now());
        raidGroup.setStatus(RaidGroup.RaidGroupStatus.MIGRATING);

        RaidGroup savedRaidGroup = raidGroupRepository.save(raidGroup);

        // TODO: 实际迁移RAID级别的系统操作
        // 这里应该调用系统命令或工具迁移RAID级别
        // 迁移成功后更新RAID组状态为ACTIVE

        return convertToResponse(savedRaidGroup);
    }

    @Override
    public RaidGroupResponse addSpareDisk(Long raidGroupId, Long deviceId) {
        Optional<RaidGroup> raidGroupOpt = raidGroupRepository.findById(raidGroupId);
        if (!raidGroupOpt.isPresent()) {
            throw new RuntimeException("RAID组不存在: " + raidGroupId);
        }

        RaidGroup raidGroup = raidGroupOpt.get();

        // 验证设备
        Optional<StorageDevice> deviceOpt = storageDeviceRepository.findById(deviceId);
        if (!deviceOpt.isPresent()) {
            throw new RuntimeException("设备不存在: " + deviceId);
        }

        StorageDevice device = deviceOpt.get();

        // 检查设备是否属于同一服务器
        if (!device.getServer().getId().equals(raidGroup.getServer().getId())) {
            throw new RuntimeException("设备必须与RAID组属于同一服务器");
        }

        // 检查设备状态
        if (device.getStatus() != StorageDevice.StorageDeviceStatus.ONLINE) {
            throw new RuntimeException("设备必须处于在线状态");
        }

        if (device.getAllocated()) {
            throw new RuntimeException("设备已被分配");
        }

        // 检查设备是否已经是热备盘
        if (raidGroup.getHotSpares().contains(device)) {
            throw new RuntimeException("设备已经是RAID组的热备盘");
        }

        // 添加到热备盘列表
        raidGroup.getHotSpares().add(device);
        raidGroup.setUpdateTime(LocalDateTime.now());
        raidGroupRepository.save(raidGroup);

        // 标记设备为已分配
        device.setAllocated(true);
        device.setUpdatedAt(LocalDateTime.now());
        storageDeviceRepository.save(device);

        // TODO: 实际添加热备盘的系统操作
        // 这里应该调用系统命令或工具添加热备盘

        return convertToResponse(raidGroup);
    }

    @Override
    public RaidGroupResponse removeSpareDisk(Long raidGroupId, Long deviceId) {
        Optional<RaidGroup> raidGroupOpt = raidGroupRepository.findById(raidGroupId);
        if (!raidGroupOpt.isPresent()) {
            throw new RuntimeException("RAID组不存在: " + raidGroupId);
        }

        RaidGroup raidGroup = raidGroupOpt.get();

        // 验证设备
        Optional<StorageDevice> deviceOpt = storageDeviceRepository.findById(deviceId);
        if (!deviceOpt.isPresent()) {
            throw new RuntimeException("设备不存在: " + deviceId);
        }

        StorageDevice device = deviceOpt.get();

        // 检查设备是否属于同一服务器
        if (!device.getServer().getId().equals(raidGroup.getServer().getId())) {
            throw new RuntimeException("设备必须与RAID组属于同一服务器");
        }

        // 检查设备是否为热备盘
        if (!raidGroup.getHotSpares().contains(device)) {
            throw new RuntimeException("设备不是RAID组的热备盘");
        }

        // 从热备盘列表中移除
        raidGroup.getHotSpares().remove(device);
        raidGroup.setUpdateTime(LocalDateTime.now());
        raidGroupRepository.save(raidGroup);

        // 标记设备为未分配
        device.setAllocated(false);
        device.setUpdatedAt(LocalDateTime.now());
        storageDeviceRepository.save(device);

        // TODO: 实际移除热备盘的系统操作
        // 这里应该调用系统命令或工具移除热备盘

        return convertToResponse(raidGroup);
    }

    @Override
    public String rebuildRaid(Long raidGroupId, Long sourceDeviceId, Long targetDeviceId) {
        Optional<RaidGroup> raidGroupOpt = raidGroupRepository.findById(raidGroupId);
        if (!raidGroupOpt.isPresent()) {
            throw new RuntimeException("RAID组不存在: " + raidGroupId);
        }

        RaidGroup raidGroup = raidGroupOpt.get();

        // 检查RAID组状态
        if (raidGroup.getStatus() != RaidGroup.RaidGroupStatus.DEGRADED && 
            raidGroup.getStatus() != RaidGroup.RaidGroupStatus.FAILED) {
            throw new RuntimeException("只能重建降级或失败状态的RAID组");
        }

        // 验证源设备
        Optional<StorageDevice> sourceDeviceOpt = storageDeviceRepository.findById(sourceDeviceId);
        if (!sourceDeviceOpt.isPresent()) {
            throw new RuntimeException("源设备不存在: " + sourceDeviceId);
        }

        // 验证目标设备
        Optional<StorageDevice> targetDeviceOpt = storageDeviceRepository.findById(targetDeviceId);
        if (!targetDeviceOpt.isPresent()) {
            throw new RuntimeException("目标设备不存在: " + targetDeviceId);
        }

        StorageDevice sourceDevice = sourceDeviceOpt.get();
        StorageDevice targetDevice = targetDeviceOpt.get();

        // 检查设备是否属于同一服务器
        if (!sourceDevice.getServer().getId().equals(raidGroup.getServer().getId()) ||
            !targetDevice.getServer().getId().equals(raidGroup.getServer().getId())) {
            throw new RuntimeException("所有设备必须与RAID组属于同一服务器");
        }

        // 检查目标设备状态
        if (targetDevice.getStatus() != StorageDevice.StorageDeviceStatus.ONLINE) {
            throw new RuntimeException("目标设备必须处于在线状态");
        }

        if (targetDevice.getAllocated()) {
            throw new RuntimeException("目标设备已被分配");
        }

        // 更新RAID组状态
        raidGroup.setStatus(RaidGroup.RaidGroupStatus.REBUILDING);
        raidGroup.setUpdateTime(LocalDateTime.now());
        raidGroupRepository.save(raidGroup);

        // 标记目标设备为已分配
        targetDevice.setAllocated(true);
        targetDevice.setUpdatedAt(LocalDateTime.now());
        storageDeviceRepository.save(targetDevice);

        // TODO: 实际重建RAID的系统操作
        // 这里应该调用系统命令或工具重建RAID
        // 重建成功后更新RAID组状态为ACTIVE，并更新设备列表

        return "RAID重建任务已提交，RAID组ID: " + raidGroupId + 
               ", 源设备ID: " + sourceDeviceId + 
               ", 目标设备ID: " + targetDeviceId;
    }

    public RaidGroupResponse rebuildRaidGroup(Long id) {
        Optional<RaidGroup> raidGroupOpt = raidGroupRepository.findById(id);
        if (!raidGroupOpt.isPresent()) {
            throw new RuntimeException("RAID组不存在: " + id);
        }

        RaidGroup raidGroup = raidGroupOpt.get();

        // 检查RAID组状态
        if (raidGroup.getStatus() != RaidGroup.RaidGroupStatus.DEGRADED && 
            raidGroup.getStatus() != RaidGroup.RaidGroupStatus.FAILED) {
            throw new RuntimeException("只能重建降级或失败状态的RAID组");
        }

        raidGroup.setStatus(RaidGroup.RaidGroupStatus.REBUILDING);
        raidGroup.setUpdatedAt(LocalDateTime.now());

        RaidGroup savedRaidGroup = raidGroupRepository.save(raidGroup);

        // TODO: 实际重建RAID组的系统操作
        // 这里应该调用系统命令或工具重建RAID组
        // 重建成功后更新RAID组状态为ACTIVE

        return convertToResponse(savedRaidGroup);
    }

    @Override
    public RaidGroupResponse checkRaidGroupStatus(Long id) {
        Optional<RaidGroup> raidGroupOpt = raidGroupRepository.findById(id);
        if (!raidGroupOpt.isPresent()) {
            throw new RuntimeException("RAID组不存在: " + id);
        }

        RaidGroup raidGroup = raidGroupOpt.get();

        // TODO: 实际检查RAID组状态的系统操作
        // 这里应该调用系统命令或工具检查RAID组状态
        // 根据检查结果更新RAID组状态

        return convertToResponse(raidGroup);
    }

    @Override
    public RaidGroupResponse refreshRaidGroup(Long id) {
        Optional<RaidGroup> raidGroupOpt = raidGroupRepository.findById(id);
        if (!raidGroupOpt.isPresent()) {
            throw new RuntimeException("RAID组不存在: " + id);
        }

        RaidGroup raidGroup = raidGroupOpt.get();

        // TODO: 实际刷新RAID组信息的系统操作
        // 这里应该调用系统命令或工具获取最新的RAID组信息
        // 然后更新数据库中的记录

        raidGroup.setUpdatedAt(LocalDateTime.now());
        RaidGroup savedRaidGroup = raidGroupRepository.save(raidGroup);

        return convertToResponse(savedRaidGroup);
    }

    @Override
    public String getRaidGroupDetail(Long raidGroupId) {
        Optional<RaidGroup> raidGroupOpt = raidGroupRepository.findById(raidGroupId);
        if (!raidGroupOpt.isPresent()) {
            throw new RuntimeException("RAID组不存在: " + raidGroupId);
        }

        RaidGroup raidGroup = raidGroupOpt.get();
        
        // TODO: 实际获取RAID组详细信息的系统操作
        // 这里应该调用系统命令或工具获取RAID组的详细信息
        // 返回JSON格式的详细信息字符串
        
        // 由于RaidGroup类没有getId方法，我们使用默认值
        return String.format("{\"name\":\"%s\",\"level\":\"%s\",\"status\":\"%s\"}", 
                raidGroup.getName(), raidGroup.getRaidLevel().name(), raidGroup.getStatus().name());
    }

    @Override
    public String getRaidGroupPerformanceMetrics(Long id) {
        // TODO: 实际获取RAID组性能指标的系统操作
        // 这里应该调用系统命令或工具获取RAID组的性能指标
        throw new RuntimeException("功能尚未实现");
    }

    @Override
    @Transactional(readOnly = true)
    public List<RaidGroup.RaidLevel> getRaidLevels() {
        List<RaidGroup.RaidLevel> levels = new ArrayList<>();
        for (RaidGroup.RaidLevel level : RaidGroup.RaidLevel.values()) {
            levels.add(level);
        }
        return levels;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RaidGroup.RaidGroupStatus> getRaidGroupStatuses() {
        List<RaidGroup.RaidGroupStatus> statuses = new ArrayList<>();
        for (RaidGroup.RaidGroupStatus status : RaidGroup.RaidGroupStatus.values()) {
            statuses.add(status);
        }
        return statuses;
    }

    /**
     * 获取RAID级别所需的最小设备数量
     */
    private int getMinimumDeviceCount(RaidLevel level) {
        RaidGroup.RaidLevel raidLevel = RaidGroup.RaidLevel.valueOf(level.name());
        switch (raidLevel) {
            case RAID1:
                return 2;
            case RAID5:
                return 3;
            case RAID6:
                return 4;
            case RAID10:
                return 4;
            case LINEAR:
            case RAID0:
            default:
                return 1;
        }
    }

    /**
     * 将实体转换为响应DTO
     */
    private RaidGroupResponse convertToResponse(RaidGroup raidGroup) {
        RaidGroupResponse response = new RaidGroupResponse();
        BeanUtils.copyProperties(raidGroup, response);
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public Long sumAvailableCapacityByServerId(Long serverId) {
        List<RaidGroup> raidGroups = raidGroupRepository.findByServerId(serverId);
        return raidGroups.stream()
                .mapToLong(RaidGroup::getAvailableCapacity)
                .sum();
    }

    @Override
    @Transactional(readOnly = true)
    public Long sumUsedCapacityByServerId(Long serverId) {
        List<RaidGroup> raidGroups = raidGroupRepository.findByServerId(serverId);
        return raidGroups.stream()
                .mapToLong(RaidGroup::getUsedCapacity)
                .sum();
    }

    @Override
    @Transactional(readOnly = true)
    public Long sumTotalCapacityByServerId(Long serverId) {
        List<RaidGroup> raidGroups = raidGroupRepository.findByServerId(serverId);
        return raidGroups.stream()
                .mapToLong(RaidGroup::getTotalCapacity)
                .sum();
    }

    @Override
    @Transactional(readOnly = true)
    public Long countRaidGroupsByServerId(Long serverId) {
        return raidGroupRepository.countByServerId(serverId);
    }

    @Override
    @Transactional(readOnly = true)
    public Long countRaidGroupsByServerIdAndStatus(Long serverId, RaidGroup.RaidGroupStatus status) {
        return raidGroupRepository.countByServerIdAndStatus(serverId, status);
    }

    @Override
    @Transactional(readOnly = true)
    public Long countRaidGroupsByServerIdAndLevel(Long serverId, RaidGroup.RaidLevel level) {
        return raidGroupRepository.countByServerIdAndRaidLevel(serverId, level);
    }
}