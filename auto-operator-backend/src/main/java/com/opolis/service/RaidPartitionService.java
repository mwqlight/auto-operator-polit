package com.opolis.service;

import com.opolis.dto.request.RaidPartitionCreateRequest;
import com.opolis.dto.request.RaidPartitionUpdateRequest;
import com.opolis.dto.request.PartitionOperationRequest;
import com.opolis.dto.response.RaidPartitionResponse;
import com.opolis.dto.response.RaidPartitionListResponse;
import com.opolis.entity.RaidPartition;
import com.opolis.entity.RaidPartition.RaidPartitionStatus;

import java.util.List;

/**
 * RAID分区Service接口
 */
public interface RaidPartitionService {

    /**
     * 创建RAID分区
     *
     * @param request 创建请求
     * @return RAID分区响应
     */
    RaidPartitionResponse createRaidPartition(RaidPartitionCreateRequest request);

    /**
     * 更新RAID分区
     *
     * @param request 更新请求
     * @return RAID分区响应
     */
    RaidPartitionResponse updateRaidPartition(RaidPartitionUpdateRequest request);

    /**
     * 删除RAID分区
     *
     * @param id RAID分区ID
     */
    void deleteRaidPartition(Long id);

    /**
     * 根据ID获取RAID分区
     *
     * @param id RAID分区ID
     * @return RAID分区响应
     */
    RaidPartitionResponse getRaidPartitionById(Long id);

    /**
     * 根据名称获取RAID分区
     *
     * @param name RAID分区名称
     * @return RAID分区响应
     */
    RaidPartitionResponse getRaidPartitionByName(String name);

    /**
     * 根据路径获取RAID分区
     *
     * @param path RAID分区路径
     * @return RAID分区响应
     */
    RaidPartitionResponse getRaidPartitionByPath(String path);

    /**
     * 根据挂载点获取RAID分区
     *
     * @param mountPoint 挂载点
     * @return RAID分区响应
     */
    RaidPartitionResponse getRaidPartitionByMountPoint(String mountPoint);

    /**
     * 根据RAID组ID获取分区列表
     *
     * @param raidGroupId RAID组ID
     * @return RAID分区列表
     */
    List<RaidPartitionResponse> getRaidPartitionsByRaidGroupId(Long raidGroupId);

    /**
     * 根据RAID组ID和状态获取分区列表
     *
     * @param raidGroupId RAID组ID
     * @param status RAID分区状态
     * @return RAID分区列表
     */
    List<RaidPartitionResponse> getRaidPartitionsByRaidGroupIdAndStatus(Long raidGroupId, RaidPartitionStatus status);

    /**
     * 根据RAID组ID获取已挂载的分区列表
     *
     * @param raidGroupId RAID组ID
     * @return RAID分区列表
     */
    List<RaidPartitionResponse> getMountedRaidPartitionsByRaidGroupId(Long raidGroupId);

    /**
     * 根据RAID组ID获取未挂载的分区列表
     *
     * @param raidGroupId RAID组ID
     * @return RAID分区列表
     */
    List<RaidPartitionResponse> getUnmountedRaidPartitionsByRaidGroupId(Long raidGroupId);

    /**
     * 根据文件系统类型获取分区列表
     *
     * @param fileSystem 文件系统类型
     * @return RAID分区列表
     */
    List<RaidPartitionResponse> getRaidPartitionsByFileSystem(String fileSystem);

    /**
     * 根据RAID组ID和文件系统类型获取分区列表
     *
     * @param raidGroupId RAID组ID
     * @param fileSystem 文件系统类型
     * @return RAID分区列表
     */
    List<RaidPartitionResponse> getRaidPartitionsByRaidGroupIdAndFileSystem(Long raidGroupId, String fileSystem);

    /**
     * 根据RAID组ID获取可用容量大于指定值的分区列表
     *
     * @param raidGroupId RAID组ID
     * @param capacity 容量阈值(GB)
     * @return RAID分区列表
     */
    List<RaidPartitionResponse> getRaidPartitionsByRaidGroupIdAndAvailableCapacityGreaterThan(Long raidGroupId, Long capacity);

    /**
     * 根据RAID组ID获取总容量大于指定值的分区列表
     *
     * @param raidGroupId RAID组ID
     * @param capacity 容量阈值(GB)
     * @return RAID分区列表
     */
    List<RaidPartitionResponse> getRaidPartitionsByRaidGroupIdAndTotalCapacityGreaterThan(Long raidGroupId, Long capacity);

    /**
     * 根据RAID组ID获取使用率大于指定值的分区列表
     *
     * @param raidGroupId RAID组ID
     * @param percentage 使用率阈值(%)
     * @return RAID分区列表
     */
    List<RaidPartitionResponse> getRaidPartitionsByRaidGroupIdAndUsagePercentageGreaterThan(Long raidGroupId, Double percentage);

    /**
     * 根据RAID组ID获取使用率小于指定值的分区列表
     *
     * @param raidGroupId RAID组ID
     * @param percentage 使用率阈值(%)
     * @return RAID分区列表
     */
    List<RaidPartitionResponse> getRaidPartitionsByRaidGroupIdAndUsagePercentageLessThan(Long raidGroupId, Double percentage);

    /**
     * 分页查询RAID分区
     *
     * @param raidGroupId RAID组ID
     * @param status RAID分区状态
     * @param fileSystem 文件系统类型
     * @param name 名称关键词
     * @param page 页码
     * @param size 每页大小
     * @return RAID分区列表响应
     */
    RaidPartitionListResponse getRaidPartitionList(Long raidGroupId, RaidPartitionStatus status, String fileSystem, String name, Integer page, Integer size);

    /**
     * 执行分区操作
     *
     * @param request 分区操作请求
     * @return 操作结果
     */
    String performPartitionOperation(PartitionOperationRequest request);

    /**
     * 创建分区
     *
     * @param raidGroupId RAID组ID
     * @param name 分区名称
     * @param size 分区大小(GB)
     * @param fileSystem 文件系统类型
     * @return RAID分区响应
     */
    RaidPartitionResponse createPartition(Long raidGroupId, String name, Long size, String fileSystem);

    /**
     * 格式化分区
     *
     * @param partitionId 分区ID
     * @param fileSystem 文件系统类型
     * @return 操作结果
     */
    String formatPartition(Long partitionId, String fileSystem);

    /**
     * 挂载分区
     *
     * @param partitionId 分区ID
     * @param mountPoint 挂载点
     * @param options 挂载选项
     * @return 操作结果
     */
    String mountPartition(Long partitionId, String mountPoint, String options);

    /**
     * 卸载分区
     *
     * @param partitionId 分区ID
     * @return 操作结果
     */
    String unmountPartition(Long partitionId);

    /**
     * 扩展分区
     *
     * @param partitionId 分区ID
     * @param newSize 新大小(GB)
     * @return RAID分区响应
     */
    RaidPartitionResponse expandPartition(Long partitionId, Long newSize);

    /**
     * 收缩分区
     *
     * @param partitionId 分区ID
     * @param newSize 新大小(GB)
     * @return RAID分区响应
     */
    RaidPartitionResponse shrinkPartition(Long partitionId, Long newSize);

    /**
     * 检查分区状态
     *
     * @param partitionId 分区ID
     * @return RAID分区响应
     */
    RaidPartitionResponse checkPartitionStatus(Long partitionId);

    /**
     * 刷新分区信息
     *
     * @param partitionId 分区ID
     * @return RAID分区响应
     */
    RaidPartitionResponse refreshPartition(Long partitionId);

    /**
     * 获取分区详细信息
     *
     * @param partitionId 分区ID
     * @return 分区详细信息
     */
    String getPartitionDetail(Long partitionId);

    /**
     * 获取分区使用情况
     *
     * @param partitionId 分区ID
     * @return 使用情况
     */
    String getPartitionUsage(Long partitionId);

    /**
     * 获取分区文件系统信息
     *
     * @param partitionId 分区ID
     * @return 文件系统信息
     */
    String getPartitionFileSystemInfo(Long partitionId);

    /**
     * 获取RAID分区状态列表
     *
     * @return RAID分区状态列表
     */
    List<RaidPartitionStatus> getRaidPartitionStatuses();

    /**
     * 获取支持的文件系统列表
     *
     * @return 文件系统列表
     */
    List<String> getSupportedFileSystems();

    /**
     * 根据RAID组ID统计分区数量
     *
     * @param raidGroupId RAID组ID
     * @return 分区数量
     */
    Long countPartitionsByRaidGroupId(Long raidGroupId);

    /**
     * 根据RAID组ID和状态统计分区数量
     *
     * @param raidGroupId RAID组ID
     * @param status RAID分区状态
     * @return 分区数量
     */
    Long countPartitionsByRaidGroupIdAndStatus(Long raidGroupId, RaidPartitionStatus status);

    /**
     * 根据RAID组ID统计分区总容量
     *
     * @param raidGroupId RAID组ID
     * @return 总容量(GB)
     */
    Long sumTotalCapacityByRaidGroupId(Long raidGroupId);

    /**
     * 根据RAID组ID统计分区已用容量
     *
     * @param raidGroupId RAID组ID
     * @return 已用容量(GB)
     */
    Long sumUsedCapacityByRaidGroupId(Long raidGroupId);

    /**
     * 根据RAID组ID统计分区可用容量
     *
     * @param raidGroupId RAID组ID
     * @return 可用容量(GB)
     */
    Long sumAvailableCapacityByRaidGroupId(Long raidGroupId);
}