package com.opolis.service.impl;

import com.opolis.dto.request.RaidPartitionCreateRequest;
import com.opolis.dto.request.RaidPartitionUpdateRequest;
import com.opolis.dto.request.PartitionOperationRequest;
import com.opolis.dto.response.RaidPartitionResponse;
import com.opolis.dto.response.RaidPartitionListResponse;
import com.opolis.entity.RaidPartition;
import com.opolis.entity.RaidGroup;
import com.opolis.repository.RaidPartitionRepository;
import com.opolis.repository.RaidGroupRepository;
import com.opolis.service.RaidPartitionService;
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
 * RAID分区Service实现类
 */
@Service
@Transactional
public class RaidPartitionServiceImpl implements RaidPartitionService {

    private final RaidPartitionRepository raidPartitionRepository;
    private final RaidGroupRepository raidGroupRepository;

    @Autowired
    public RaidPartitionServiceImpl(RaidPartitionRepository raidPartitionRepository,
                                   RaidGroupRepository raidGroupRepository) {
        this.raidPartitionRepository = raidPartitionRepository;
        this.raidGroupRepository = raidGroupRepository;
    }

    @Override
    public RaidPartitionResponse createRaidPartition(RaidPartitionCreateRequest request) {
        // 检查RAID组是否存在
        Optional<RaidGroup> raidGroupOpt = raidGroupRepository.findById(request.getRaidGroupId());
        if (!raidGroupOpt.isPresent()) {
            throw new RuntimeException("RAID组不存在: " + request.getRaidGroupId());
        }

        RaidGroup raidGroup = raidGroupOpt.get();

        // 检查RAID组状态
        if (raidGroup.getStatus() != RaidGroup.RaidGroupStatus.ACTIVE) {
            throw new RuntimeException("只能为活跃状态的RAID组创建分区");
        }

        // 检查分区名称是否已存在
        if (raidPartitionRepository.existsByName(request.getName())) {
            throw new RuntimeException("分区名称已存在: " + request.getName());
        }

        // 检查分区路径是否已存在
        if (raidPartitionRepository.existsByPath(request.getPath())) {
            throw new RuntimeException("分区路径已存在: " + request.getPath());
        }

        // 检查挂载点是否已被使用
        if (request.getMountPoint() != null && !request.getMountPoint().isEmpty() && 
            raidPartitionRepository.existsByMountPoint(request.getMountPoint())) {
            throw new RuntimeException("挂载点已被使用: " + request.getMountPoint());
        }

        // 检查可用容量是否足够
        Long availableCapacity = raidGroup.getAvailableCapacity();
        if (request.getCapacity() > availableCapacity) {
            throw new RuntimeException("请求的容量超过可用容量");
        }

        RaidPartition partition = new RaidPartition();
        BeanUtils.copyProperties(request, partition);
        partition.setCreatedAt(LocalDateTime.now());
        partition.setUpdatedAt(LocalDateTime.now());
        partition.setStatus(RaidPartition.RaidPartitionStatus.CREATING);

        RaidPartition savedPartition = raidPartitionRepository.save(partition);

        // TODO: 实际创建分区的系统操作
        // 这里应该调用系统命令或工具创建分区
        // 创建成功后更新分区状态为ACTIVE，并更新RAID组的容量信息

        return convertToResponse(savedPartition);
    }

    @Override
    public RaidPartitionResponse updateRaidPartition(RaidPartitionUpdateRequest request) {
        Optional<RaidPartition> partitionOpt = raidPartitionRepository.findById(request.getId());
        if (!partitionOpt.isPresent()) {
            throw new RuntimeException("RAID分区不存在: " + request.getId());
        }

        RaidPartition partition = partitionOpt.get();

        // 检查分区状态
        if (partition.getStatus() == RaidPartition.RaidPartitionStatus.MOUNTED) {
            // 如果分区已挂载，只能更新部分字段
            if (request.getMountPoint() != null && !request.getMountPoint().equals(partition.getMountPoint())) {
                throw new RuntimeException("分区已挂载，无法更改挂载点");
            }
            if (request.getFileSystem() != null && !request.getFileSystem().equals(partition.getFileSystem())) {
                throw new RuntimeException("分区已挂载，无法更改文件系统");
            }
        }

        // 检查名称是否与其他分区冲突
        if (request.getName() != null && !partition.getName().equals(request.getName()) && 
            raidPartitionRepository.existsByName(request.getName())) {
            throw new RuntimeException("分区名称已存在: " + request.getName());
        }

        // 检查路径是否与其他分区冲突
        if (request.getPath() != null && !partition.getPath().equals(request.getPath()) && 
            raidPartitionRepository.existsByPath(request.getPath())) {
            throw new RuntimeException("分区路径已存在: " + request.getPath());
        }

        // 检查挂载点是否已被其他分区使用
        if (request.getMountPoint() != null && !request.getMountPoint().isEmpty() && 
            !request.getMountPoint().equals(partition.getMountPoint()) && 
            raidPartitionRepository.existsByMountPoint(request.getMountPoint())) {
            throw new RuntimeException("挂载点已被使用: " + request.getMountPoint());
        }

        BeanUtils.copyProperties(request, partition);
        partition.setUpdatedAt(LocalDateTime.now());

        RaidPartition savedPartition = raidPartitionRepository.save(partition);
        return convertToResponse(savedPartition);
    }

    @Override
    public void deleteRaidPartition(Long id) {
        Optional<RaidPartition> partitionOpt = raidPartitionRepository.findById(id);
        if (!partitionOpt.isPresent()) {
            throw new RuntimeException("RAID分区不存在: " + id);
        }

        RaidPartition partition = partitionOpt.get();

        // 检查分区状态
        if (partition.getStatus() == RaidPartition.RaidPartitionStatus.MOUNTED) {
            throw new RuntimeException("请先卸载分区再删除");
        }

        // TODO: 实际删除分区的系统操作
        // 这里应该调用系统命令或工具删除分区
        // 删除成功后更新RAID组的容量信息

        raidPartitionRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public RaidPartitionResponse getRaidPartitionById(Long id) {
        Optional<RaidPartition> partitionOpt = raidPartitionRepository.findById(id);
        if (!partitionOpt.isPresent()) {
            throw new RuntimeException("RAID分区不存在: " + id);
        }
        return convertToResponse(partitionOpt.get());
    }

    @Override
    @Transactional(readOnly = true)
    public RaidPartitionResponse getRaidPartitionByName(String name) {
        Optional<RaidPartition> partitionOpt = raidPartitionRepository.findByName(name);
        if (!partitionOpt.isPresent()) {
            throw new RuntimeException("RAID分区不存在: " + name);
        }
        return convertToResponse(partitionOpt.get());
    }

    @Override
    @Transactional(readOnly = true)
    public RaidPartitionResponse getRaidPartitionByPath(String path) {
        Optional<RaidPartition> partitionOpt = raidPartitionRepository.findByPath(path);
        if (!partitionOpt.isPresent()) {
            throw new RuntimeException("RAID分区不存在: " + path);
        }
        return convertToResponse(partitionOpt.get());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RaidPartitionResponse> getRaidPartitionsByRaidGroupId(Long raidGroupId) {
        List<RaidPartition> partitions = raidPartitionRepository.findByRaidGroupId(raidGroupId);
        return partitions.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RaidPartitionResponse> getRaidPartitionsByRaidGroupIdAndStatus(Long raidGroupId, RaidPartition.RaidPartitionStatus status) {
        List<RaidPartition> partitions = raidPartitionRepository.findByRaidGroupIdAndStatus(raidGroupId, status);
        return partitions.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RaidPartitionResponse> getMountedRaidPartitionsByRaidGroupId(Long raidGroupId) {
        List<RaidPartition> partitions = raidPartitionRepository.findMountedByRaidGroupId(raidGroupId);
        return partitions.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RaidPartitionResponse> getUnmountedRaidPartitionsByRaidGroupId(Long raidGroupId) {
        List<RaidPartition> partitions = raidPartitionRepository.findUnmountedByRaidGroupId(raidGroupId);
        return partitions.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RaidPartitionResponse> getRaidPartitionsByFileSystem(String fileSystem) {
        List<RaidPartition> partitions = raidPartitionRepository.findByFileSystem(fileSystem);
        return partitions.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RaidPartitionResponse> getRaidPartitionsByMountPoint(String mountPoint) {
        List<RaidPartition> partitions = raidPartitionRepository.findByMountPoint(mountPoint);
        return partitions.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RaidPartitionResponse> getRaidPartitionsByUsagePercentageGreaterThan(Double percentage) {
        List<RaidPartition> partitions = raidPartitionRepository.findByUsagePercentageGreaterThan(percentage);
        return partitions.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RaidPartitionResponse> getRaidPartitionsByUsagePercentageLessThan(Double percentage) {
        List<RaidPartition> partitions = raidPartitionRepository.findByUsagePercentageLessThan(percentage);
        return partitions.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RaidPartitionResponse> getRaidPartitionsByCapacityGreaterThan(Long capacity) {
        List<RaidPartition> partitions = raidPartitionRepository.findByCapacityGreaterThan(capacity);
        return partitions.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RaidPartitionResponse> getRaidPartitionsByAvailableCapacityGreaterThan(Long capacity) {
        List<RaidPartition> partitions = raidPartitionRepository.findByAvailableCapacityGreaterThan(capacity);
        return partitions.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public RaidPartitionListResponse getRaidPartitionList(Long raidGroupId, String name, String path, String mountPoint,
                                                          RaidPartition.RaidPartitionStatus status, String fileSystem,
                                                          Integer page, Integer size) {
        Sort sort = Sort.by(Sort.Direction.DESC, "updatedAt");
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        
        Page<RaidPartition> partitionPage;
        
        if (raidGroupId != null && name != null && path != null && mountPoint != null && status != null && fileSystem != null) {
            partitionPage = raidPartitionRepository.findByRaidGroupIdAndNameContainingAndPathContainingAndMountPointContainingAndStatusAndFileSystem(
                    raidGroupId, name, path, mountPoint, status, fileSystem, pageable);
        } else if (raidGroupId != null && name != null && path != null && status != null && fileSystem != null) {
            partitionPage = raidPartitionRepository.findByRaidGroupIdAndNameContainingAndPathContainingAndStatusAndFileSystem(
                    raidGroupId, name, path, status, fileSystem, pageable);
        } else if (raidGroupId != null && name != null && status != null && fileSystem != null) {
            partitionPage = raidPartitionRepository.findByRaidGroupIdAndNameContainingAndStatusAndFileSystem(
                    raidGroupId, name, status, fileSystem, pageable);
        } else if (raidGroupId != null && status != null && fileSystem != null) {
            partitionPage = raidPartitionRepository.findByRaidGroupIdAndStatusAndFileSystem(
                    raidGroupId, status, fileSystem, pageable);
        } else if (raidGroupId != null && name != null && status != null) {
            partitionPage = raidPartitionRepository.findByRaidGroupIdAndNameContainingAndStatus(
                    raidGroupId, name, status, pageable);
        } else if (raidGroupId != null && status != null) {
            partitionPage = raidPartitionRepository.findByRaidGroupIdAndStatus(raidGroupId, status, pageable);
        } else if (raidGroupId != null && name != null) {
            partitionPage = raidPartitionRepository.findByRaidGroupIdAndNameContaining(raidGroupId, name, pageable);
        } else if (raidGroupId != null) {
            partitionPage = raidPartitionRepository.findByRaidGroupId(raidGroupId, pageable);
        } else if (name != null && status != null) {
            partitionPage = raidPartitionRepository.findByNameContainingAndStatus(name, status, pageable);
        } else if (name != null) {
            partitionPage = raidPartitionRepository.findByNameContaining(name, pageable);
        } else if (status != null) {
            partitionPage = raidPartitionRepository.findByStatus(status, pageable);
        } else {
            partitionPage = raidPartitionRepository.findAll(pageable);
        }
        
        List<RaidPartitionResponse> partitionResponses = partitionPage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        
        // 构建统计信息
        RaidPartitionListResponse.Statistics statistics = new RaidPartitionListResponse.Statistics();
        statistics.setTotalCount(partitionPage.getTotalElements());
        
        // 按状态统计
        List<RaidPartitionListResponse.StatusStatistics> statusStatistics = new ArrayList<>();
        for (RaidPartition.RaidPartitionStatus partitionStatus : RaidPartition.RaidPartitionStatus.values()) {
            Long count = raidPartitionRepository.countByStatus(partitionStatus);
            if (count > 0) {
                RaidPartitionListResponse.StatusStatistics statusStat = new RaidPartitionListResponse.StatusStatistics();
                statusStat.setStatus(partitionStatus);
                statusStat.setCount(count);
                statusStatistics.add(statusStat);
            }
        }
        statistics.setStatusStatistics(statusStatistics);
        
        // 按文件系统统计
        List<RaidPartitionListResponse.FileSystemStatistics> fileSystemStatistics = new ArrayList<>();
        List<String> fileSystems = raidPartitionRepository.findAllFileSystems();
        for (String fs : fileSystems) {
            Long count = raidPartitionRepository.countByFileSystem(fs);
            if (count > 0) {
                RaidPartitionListResponse.FileSystemStatistics fsStat = new RaidPartitionListResponse.FileSystemStatistics();
                fsStat.setFileSystem(fs);
                fsStat.setCount(count);
                fileSystemStatistics.add(fsStat);
            }
        }
        statistics.setFileSystemStatistics(fileSystemStatistics);
        
        // 容量统计
        Long totalCapacity = raidPartitionRepository.sumCapacity();
        Long usedCapacity = raidPartitionRepository.sumUsedCapacity();
        Long availableCapacity = raidPartitionRepository.sumAvailableCapacity();
        
        statistics.setTotalCapacity(totalCapacity != null ? totalCapacity : 0L);
        statistics.setUsedCapacity(usedCapacity != null ? usedCapacity : 0L);
        statistics.setAvailableCapacity(availableCapacity != null ? availableCapacity : 0L);
        
        return new RaidPartitionListResponse(partitionResponses, partitionPage.getTotalElements(), 
                                          partitionPage.getTotalPages(), partitionPage.getNumber() + 1, 
                                          partitionPage.getSize(), statistics);
    }

    @Override
    public RaidPartitionResponse formatRaidPartition(Long id, String fileSystem) {
        Optional<RaidPartition> partitionOpt = raidPartitionRepository.findById(id);
        if (!partitionOpt.isPresent()) {
            throw new RuntimeException("RAID分区不存在: " + id);
        }

        RaidPartition partition = partitionOpt.get();

        // 检查分区状态
        if (partition.getStatus() == RaidPartition.RaidPartitionStatus.MOUNTED) {
            throw new RuntimeException("请先卸载分区再格式化");
        }

        partition.setFileSystem(fileSystem);
        partition.setStatus(RaidPartition.RaidPartitionStatus.FORMATTING);
        partition.setUpdatedAt(LocalDateTime.now());

        RaidPartition savedPartition = raidPartitionRepository.save(partition);

        // TODO: 实际格式化分区的系统操作
        // 这里应该调用系统命令或工具格式化分区
        // 格式化成功后更新分区状态为ACTIVE

        return convertToResponse(savedPartition);
    }

    @Override
    public RaidPartitionResponse mountRaidPartition(Long id, String mountPoint, String options) {
        Optional<RaidPartition> partitionOpt = raidPartitionRepository.findById(id);
        if (!partitionOpt.isPresent()) {
            throw new RuntimeException("RAID分区不存在: " + id);
        }

        RaidPartition partition = partitionOpt.get();

        // 检查分区状态
        if (partition.getStatus() != RaidPartition.RaidPartitionStatus.ACTIVE) {
            throw new RuntimeException("只能挂载活跃状态的分区");
        }

        // 检查文件系统是否已设置
        if (partition.getFileSystem() == null || partition.getFileSystem().isEmpty()) {
            throw new RuntimeException("请先格式化分区再挂载");
        }

        // 检查挂载点是否已被使用
        if (mountPoint != null && !mountPoint.isEmpty() && 
            raidPartitionRepository.existsByMountPoint(mountPoint)) {
            throw new RuntimeException("挂载点已被使用: " + mountPoint);
        }

        partition.setMountPoint(mountPoint);
        partition.setMountOptions(options);
        partition.setStatus(RaidPartition.RaidPartitionStatus.MOUNTING);
        partition.setUpdatedAt(LocalDateTime.now());

        RaidPartition savedPartition = raidPartitionRepository.save(partition);

        // TODO: 实际挂载分区的系统操作
        // 这里应该调用系统命令或工具挂载分区
        // 挂载成功后更新分区状态为MOUNTED

        return convertToResponse(savedPartition);
    }

    @Override
    public RaidPartitionResponse unmountRaidPartition(Long id) {
        Optional<RaidPartition> partitionOpt = raidPartitionRepository.findById(id);
        if (!partitionOpt.isPresent()) {
            throw new RuntimeException("RAID分区不存在: " + id);
        }

        RaidPartition partition = partitionOpt.get();

        // 检查分区状态
        if (partition.getStatus() != RaidPartition.RaidPartitionStatus.MOUNTED) {
            throw new RuntimeException("只能卸载已挂载的分区");
        }

        partition.setStatus(RaidPartition.RaidPartitionStatus.UNMOUNTING);
        partition.setUpdatedAt(LocalDateTime.now());

        RaidPartition savedPartition = raidPartitionRepository.save(partition);

        // TODO: 实际卸载分区的系统操作
        // 这里应该调用系统命令或工具卸载分区
        // 卸载成功后更新分区状态为ACTIVE，并清空挂载点

        return convertToResponse(savedPartition);
    }

    @Override
    public RaidPartitionResponse expandRaidPartition(Long id, Long additionalCapacity) {
        Optional<RaidPartition> partitionOpt = raidPartitionRepository.findById(id);
        if (!partitionOpt.isPresent()) {
            throw new RuntimeException("RAID分区不存在: " + id);
        }

        RaidPartition partition = partitionOpt.get();

        // 检查分区状态
        if (partition.getStatus() == RaidPartition.RaidPartitionStatus.MOUNTED) {
            throw new RuntimeException("请先卸载分区再扩展");
        }

        // 检查RAID组是否有足够可用容量
        Optional<RaidGroup> raidGroupOpt = raidGroupRepository.findById(partition.getRaidGroupId());
        if (!raidGroupOpt.isPresent()) {
            throw new RuntimeException("RAID组不存在: " + partition.getRaidGroupId());
        }

        RaidGroup raidGroup = raidGroupOpt.get();
        if (additionalCapacity > raidGroup.getAvailableCapacity()) {
            throw new RuntimeException("请求的容量超过RAID组可用容量");
        }

        partition.setCapacity(partition.getCapacity() + additionalCapacity);
        partition.setAvailableCapacity(partition.getAvailableCapacity() + additionalCapacity);
        partition.setStatus(RaidPartition.RaidPartitionStatus.EXPANDING);
        partition.setUpdatedAt(LocalDateTime.now());

        RaidPartition savedPartition = raidPartitionRepository.save(partition);

        // TODO: 实际扩展分区的系统操作
        // 这里应该调用系统命令或工具扩展分区
        // 扩展成功后更新分区状态为ACTIVE，并更新RAID组的容量信息

        return convertToResponse(savedPartition);
    }

    @Override
    public RaidPartitionResponse shrinkRaidPartition(Long id, Long reduceCapacity) {
        Optional<RaidPartition> partitionOpt = raidPartitionRepository.findById(id);
        if (!partitionOpt.isPresent()) {
            throw new RuntimeException("RAID分区不存在: " + id);
        }

        RaidPartition partition = partitionOpt.get();

        // 检查分区状态
        if (partition.getStatus() == RaidPartition.RaidPartitionStatus.MOUNTED) {
            throw new RuntimeException("请先卸载分区再收缩");
        }

        // 检查收缩后的容量是否足够
        Long newCapacity = partition.getCapacity() - reduceCapacity;
        if (newCapacity <= 0) {
            throw new RuntimeException("收缩后的容量必须大于0");
        }

        // 检查收缩后的容量是否大于已使用容量
        if (newCapacity < partition.getUsedCapacity()) {
            throw new RuntimeException("收缩后的容量不能小于已使用容量");
        }

        partition.setCapacity(newCapacity);
        partition.setAvailableCapacity(partition.getAvailableCapacity() - reduceCapacity);
        partition.setStatus(RaidPartition.RaidPartitionStatus.SHRINKING);
        partition.setUpdatedAt(LocalDateTime.now());

        RaidPartition savedPartition = raidPartitionRepository.save(partition);

        // TODO: 实际收缩分区的系统操作
        // 这里应该调用系统命令或工具收缩分区
        // 收缩成功后更新分区状态为ACTIVE，并更新RAID组的容量信息

        return convertToResponse(savedPartition);
    }

    @Override
    public RaidPartitionResponse executePartitionOperation(PartitionOperationRequest request) {
        switch (request.getOperationType()) {
            case FORMAT:
                return formatRaidPartition(request.getPartitionId(), request.getFileSystem());
            case MOUNT:
                return mountRaidPartition(request.getPartitionId(), request.getMountPoint(), request.getMountOptions());
            case UNMOUNT:
                return unmountRaidPartition(request.getPartitionId());
            case EXPAND:
                return expandRaidPartition(request.getPartitionId(), request.getCapacity());
            case SHRINK:
                return shrinkRaidPartition(request.getPartitionId(), request.getCapacity());
            default:
                throw new RuntimeException("不支持的分区操作类型: " + request.getOperationType());
        }
    }

    @Override
    public RaidPartitionResponse checkRaidPartitionStatus(Long id) {
        Optional<RaidPartition> partitionOpt = raidPartitionRepository.findById(id);
        if (!partitionOpt.isPresent()) {
            throw new RuntimeException("RAID分区不存在: " + id);
        }

        RaidPartition partition = partitionOpt.get();

        // TODO: 实际检查分区状态的系统操作
        // 这里应该调用系统命令或工具检查分区状态
        // 根据检查结果更新分区状态

        return convertToResponse(partition);
    }

    @Override
    public RaidPartitionResponse refreshRaidPartitionInfo(Long id) {
        Optional<RaidPartition> partitionOpt = raidPartitionRepository.findById(id);
        if (!partitionOpt.isPresent()) {
            throw new RuntimeException("RAID分区不存在: " + id);
        }

        RaidPartition partition = partitionOpt.get();

        // TODO: 实际刷新分区信息的系统操作
        // 这里应该调用系统命令或工具获取最新的分区信息
        // 然后更新数据库中的记录

        partition.setUpdatedAt(LocalDateTime.now());
        RaidPartition savedPartition = raidPartitionRepository.save(partition);

        return convertToResponse(savedPartition);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getSupportedFileSystems() {
        // TODO: 实际获取支持的文件系统列表
        // 这里应该调用系统命令或工具获取支持的文件系统
        List<String> fileSystems = new ArrayList<>();
        fileSystems.add("ext4");
        fileSystems.add("xfs");
        fileSystems.add("btrfs");
        fileSystems.add("ntfs");
        return fileSystems;
    }

    /**
     * 将实体转换为响应DTO
     */
    private RaidPartitionResponse convertToResponse(RaidPartition partition) {
        RaidPartitionResponse response = new RaidPartitionResponse();
        BeanUtils.copyProperties(partition, response);
        return response;
    }
}