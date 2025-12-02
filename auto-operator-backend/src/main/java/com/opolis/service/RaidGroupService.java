package com.opolis.service;

import com.opolis.dto.request.RaidGroupCreateRequest;
import com.opolis.dto.request.RaidGroupUpdateRequest;
import com.opolis.dto.request.RaidOperationRequest;
import com.opolis.dto.response.RaidGroupResponse;
import com.opolis.dto.response.RaidGroupListResponse;
import com.opolis.entity.RaidGroup;
import com.opolis.entity.RaidGroup.RaidLevel;
import com.opolis.entity.RaidGroup.RaidGroupStatus;

import java.util.List;

/**
 * RAID组Service接口
 */
public interface RaidGroupService {

    /**
     * 创建RAID组
     *
     * @param request 创建请求
     * @return RAID组响应
     */
    RaidGroupResponse createRaidGroup(RaidGroupCreateRequest request);

    /**
     * 更新RAID组
     *
     * @param request 更新请求
     * @return RAID组响应
     */
    RaidGroupResponse updateRaidGroup(RaidGroupUpdateRequest request);

    /**
     * 删除RAID组
     *
     * @param id RAID组ID
     */
    void deleteRaidGroup(Long id);

    /**
     * 根据ID获取RAID组
     *
     * @param id RAID组ID
     * @return RAID组响应
     */
    RaidGroupResponse getRaidGroupById(Long id);

    /**
     * 根据名称获取RAID组
     *
     * @param name RAID组名称
     * @return RAID组响应
     */
    RaidGroupResponse getRaidGroupByName(String name);

    /**
     * 根据服务器ID获取RAID组列表
     *
     * @param serverId 服务器ID
     * @return RAID组列表
     */
    List<RaidGroupResponse> getRaidGroupsByServerId(Long serverId);

    /**
     * 根据服务器ID和状态获取RAID组列表
     *
     * @param serverId 服务器ID
     * @param status RAID组状态
     * @return RAID组列表
     */
    List<RaidGroupResponse> getRaidGroupsByServerIdAndStatus(Long serverId, RaidGroupStatus status);

    /**
     * 根据服务器ID和RAID级别获取RAID组列表
     *
     * @param serverId 服务器ID
     * @param level RAID级别
     * @return RAID组列表
     */
    List<RaidGroupResponse> getRaidGroupsByServerIdAndLevel(Long serverId, RaidLevel level);

    /**
     * 根据服务器ID获取系统RAID组列表
     *
     * @param serverId 服务器ID
     * @return RAID组列表
     */
    List<RaidGroupResponse> getSystemRaidGroupsByServerId(Long serverId);

    /**
     * 根据服务器ID获取非系统RAID组列表
     *
     * @param serverId 服务器ID
     * @return RAID组列表
     */
    List<RaidGroupResponse> getNonSystemRaidGroupsByServerId(Long serverId);

    /**
     * 根据服务器ID获取降级状态的RAID组列表
     *
     * @param serverId 服务器ID
     * @return RAID组列表
     */
    List<RaidGroupResponse> getDegradedRaidGroupsByServerId(Long serverId);

    /**
     * 根据服务器ID获取重建中的RAID组列表
     *
     * @param serverId 服务器ID
     * @return RAID组列表
     */
    List<RaidGroupResponse> getRebuildingRaidGroupsByServerId(Long serverId);

    /**
     * 根据服务器ID获取可用容量大于指定值的RAID组列表
     *
     * @param serverId 服务器ID
     * @param capacity 容量阈值(GB)
     * @return RAID组列表
     */
    List<RaidGroupResponse> getRaidGroupsByServerIdAndAvailableCapacityGreaterThan(Long serverId, Long capacity);

    /**
     * 根据服务器ID获取总容量大于指定值的RAID组列表
     *
     * @param serverId 服务器ID
     * @param capacity 容量阈值(GB)
     * @return RAID组列表
     */
    List<RaidGroupResponse> getRaidGroupsByServerIdAndTotalCapacityGreaterThan(Long serverId, Long capacity);

    /**
     * 根据服务器ID获取使用率大于指定值的RAID组列表
     *
     * @param serverId 服务器ID
     * @param percentage 使用率阈值(%)
     * @return RAID组列表
     */
    List<RaidGroupResponse> getRaidGroupsByServerIdAndUsagePercentageGreaterThan(Long serverId, Double percentage);

    /**
     * 根据服务器ID获取使用率小于指定值的RAID组列表
     *
     * @param serverId 服务器ID
     * @param percentage 使用率阈值(%)
     * @return RAID组列表
     */
    List<RaidGroupResponse> getRaidGroupsByServerIdAndUsagePercentageLessThan(Long serverId, Double percentage);

    /**
     * 分页查询RAID组
     *
     * @param serverId 服务器ID
     * @param level RAID级别
     * @param status RAID组状态
     * @param name 名称关键词
     * @param page 页码
     * @param size 每页大小
     * @return RAID组列表响应
     */
    RaidGroupListResponse getRaidGroupList(Long serverId, RaidLevel level, RaidGroupStatus status, String name, Integer page, Integer size);

    /**
     * 执行RAID操作
     *
     * @param request RAID操作请求
     * @return 操作结果
     */
    String performRaidOperation(RaidOperationRequest request);

    /**
     * 创建RAID
     *
     * @param name RAID组名称
     * @param level RAID级别
     * @param deviceIds 存储设备ID列表
     * @param serverId 服务器ID
     * @return RAID组响应
     */
    RaidGroupResponse createRaid(String name, RaidLevel level, List<Long> deviceIds, Long serverId);

    /**
     * 扩展RAID
     *
     * @param raidGroupId RAID组ID
     * @param deviceIds 要添加的存储设备ID列表
     * @return RAID组响应
     */
    RaidGroupResponse expandRaid(Long raidGroupId, List<Long> deviceIds);

    /**
     * 收缩RAID
     *
     * @param raidGroupId RAID组ID
     * @param deviceIds 要移除的存储设备ID列表
     * @return RAID组响应
     */
    RaidGroupResponse shrinkRaid(Long raidGroupId, List<Long> deviceIds);

    /**
     * 迁移RAID级别
     *
     * @param raidGroupId RAID组ID
     * @param targetLevel 目标RAID级别
     * @return RAID组响应
     */
    RaidGroupResponse migrateRaidLevel(Long raidGroupId, RaidLevel targetLevel);

    /**
     * 添加热备盘
     *
     * @param raidGroupId RAID组ID
     * @param deviceId 热备盘设备ID
     * @return RAID组响应
     */
    RaidGroupResponse addSpareDisk(Long raidGroupId, Long deviceId);

    /**
     * 移除热备盘
     *
     * @param raidGroupId RAID组ID
     * @param deviceId 热备盘设备ID
     * @return RAID组响应
     */
    RaidGroupResponse removeSpareDisk(Long raidGroupId, Long deviceId);

    /**
     * 重建RAID
     *
     * @param raidGroupId RAID组ID
     * @param sourceDeviceId 源设备ID
     * @param targetDeviceId 目标设备ID
     * @return 操作结果
     */
    String rebuildRaid(Long raidGroupId, Long sourceDeviceId, Long targetDeviceId);

    /**
     * 检查RAID组状态
     *
     * @param raidGroupId RAID组ID
     * @return RAID组响应
     */
    RaidGroupResponse checkRaidGroupStatus(Long raidGroupId);

    /**
     * 刷新RAID组信息
     *
     * @param raidGroupId RAID组ID
     * @return RAID组响应
     */
    RaidGroupResponse refreshRaidGroup(Long raidGroupId);

    /**
     * 获取RAID组详细信息
     *
     * @param raidGroupId RAID组ID
     * @return RAID组详细信息
     */
    String getRaidGroupDetail(Long raidGroupId);

    /**
     * 获取RAID组性能指标
     *
     * @param raidGroupId RAID组ID
     * @return 性能指标
     */
    String getRaidGroupPerformanceMetrics(Long raidGroupId);

    /**
     * 获取RAID级别列表
     *
     * @return RAID级别列表
     */
    List<RaidLevel> getRaidLevels();

    /**
     * 获取RAID组状态列表
     *
     * @return RAID组状态列表
     */
    List<RaidGroupStatus> getRaidGroupStatuses();

    /**
     * 根据服务器ID统计RAID组数量
     *
     * @param serverId 服务器ID
     * @return RAID组数量
     */
    Long countRaidGroupsByServerId(Long serverId);

    /**
     * 根据服务器ID和状态统计RAID组数量
     *
     * @param serverId 服务器ID
     * @param status RAID组状态
     * @return RAID组数量
     */
    Long countRaidGroupsByServerIdAndStatus(Long serverId, RaidGroupStatus status);

    /**
     * 根据服务器ID和RAID级别统计RAID组数量
     *
     * @param serverId 服务器ID
     * @param level RAID级别
     * @return RAID组数量
     */
    Long countRaidGroupsByServerIdAndLevel(Long serverId, RaidLevel level);

    /**
     * 根据服务器ID统计RAID组总容量
     *
     * @param serverId 服务器ID
     * @return 总容量(GB)
     */
    Long sumTotalCapacityByServerId(Long serverId);

    /**
     * 根据服务器ID统计RAID组已用容量
     *
     * @param serverId 服务器ID
     * @return 已用容量(GB)
     */
    Long sumUsedCapacityByServerId(Long serverId);

    /**
     * 根据服务器ID统计RAID组可用容量
     *
     * @param serverId 服务器ID
     * @return 可用容量(GB)
     */
    Long sumAvailableCapacityByServerId(Long serverId);
}