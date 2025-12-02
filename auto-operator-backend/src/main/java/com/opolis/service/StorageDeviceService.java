package com.opolis.service;

import com.opolis.dto.request.StorageDeviceCreateRequest;
import com.opolis.dto.request.StorageDeviceUpdateRequest;
import com.opolis.dto.response.StorageDeviceResponse;
import com.opolis.dto.response.StorageDeviceListResponse;
import com.opolis.entity.StorageDevice;
import com.opolis.entity.StorageDevice.StorageDeviceType;
import com.opolis.entity.StorageDevice.StorageDeviceStatus;

import java.util.List;

/**
 * 存储设备Service接口
 */
public interface StorageDeviceService {

    /**
     * 创建存储设备
     *
     * @param request 创建请求
     * @return 存储设备响应
     */
    StorageDeviceResponse createStorageDevice(StorageDeviceCreateRequest request);

    /**
     * 更新存储设备
     *
     * @param request 更新请求
     * @return 存储设备响应
     */
    StorageDeviceResponse updateStorageDevice(StorageDeviceUpdateRequest request);

    /**
     * 删除存储设备
     *
     * @param id 存储设备ID
     */
    void deleteStorageDevice(Long id);

    /**
     * 根据ID获取存储设备
     *
     * @param id 存储设备ID
     * @return 存储设备响应
     */
    StorageDeviceResponse getStorageDeviceById(Long id);

    /**
     * 根据名称获取存储设备
     *
     * @param name 存储设备名称
     * @return 存储设备响应
     */
    StorageDeviceResponse getStorageDeviceByName(String name);

    /**
     * 根据路径获取存储设备
     *
     * @param path 存储设备路径
     * @return 存储设备响应
     */
    StorageDeviceResponse getStorageDeviceByPath(String path);

    /**
     * 根据服务器ID获取存储设备列表
     *
     * @param serverId 服务器ID
     * @return 存储设备列表
     */
    List<StorageDeviceResponse> getStorageDevicesByServerId(Long serverId);

    /**
     * 根据服务器ID和状态获取存储设备列表
     *
     * @param serverId 服务器ID
     * @param status 存储设备状态
     * @return 存储设备列表
     */
    List<StorageDeviceResponse> getStorageDevicesByServerIdAndStatus(Long serverId, StorageDeviceStatus status);

    /**
     * 根据服务器ID和类型获取存储设备列表
     *
     * @param serverId 服务器ID
     * @param type 存储设备类型
     * @return 存储设备列表
     */
    List<StorageDeviceResponse> getStorageDevicesByServerIdAndType(Long serverId, StorageDeviceType type);

    /**
     * 根据服务器ID获取未分配的存储设备列表
     *
     * @param serverId 服务器ID
     * @return 存储设备列表
     */
    List<StorageDeviceResponse> getUnallocatedStorageDevicesByServerId(Long serverId);

    /**
     * 根据服务器ID获取已分配的存储设备列表
     *
     * @param serverId 服务器ID
     * @return 存储设备列表
     */
    List<StorageDeviceResponse> getAllocatedStorageDevicesByServerId(Long serverId);

    /**
     * 根据服务器ID获取SSD设备列表
     *
     * @param serverId 服务器ID
     * @return 存储设备列表
     */
    List<StorageDeviceResponse> getSsdStorageDevicesByServerId(Long serverId);

    /**
     * 根据服务器ID获取HDD设备列表
     *
     * @param serverId 服务器ID
     * @return 存储设备列表
     */
    List<StorageDeviceResponse> getHddStorageDevicesByServerId(Long serverId);

    /**
     * 根据服务器ID获取NVMe设备列表
     *
     * @param serverId 服务器ID
     * @return 存储设备列表
     */
    List<StorageDeviceResponse> getNvmeStorageDevicesByServerId(Long serverId);

    /**
     * 根据服务器ID获取故障设备列表
     *
     * @param serverId 服务器ID
     * @return 存储设备列表
     */
    List<StorageDeviceResponse> getFailedStorageDevicesByServerId(Long serverId);

    /**
     * 根据服务器ID获取可用容量大于指定值的设备列表
     *
     * @param serverId 服务器ID
     * @param capacity 容量阈值(GB)
     * @return 存储设备列表
     */
    List<StorageDeviceResponse> getStorageDevicesByServerIdAndAvailableCapacityGreaterThan(Long serverId, Long capacity);

    /**
     * 根据服务器ID获取容量大于指定值的设备列表
     *
     * @param serverId 服务器ID
     * @param capacity 容量阈值(GB)
     * @return 存储设备列表
     */
    List<StorageDeviceResponse> getStorageDevicesByServerIdAndTotalCapacityGreaterThan(Long serverId, Long capacity);

    /**
     * 根据服务器ID获取使用率大于指定值的设备列表
     *
     * @param serverId 服务器ID
     * @param percentage 使用率阈值(%)
     * @return 存储设备列表
     */
    List<StorageDeviceResponse> getStorageDevicesByServerIdAndUsagePercentageGreaterThan(Long serverId, Double percentage);

    /**
     * 根据服务器ID获取使用率小于指定值的设备列表
     *
     * @param serverId 服务器ID
     * @param percentage 使用率阈值(%)
     * @return 存储设备列表
     */
    List<StorageDeviceResponse> getStorageDevicesByServerIdAndUsagePercentageLessThan(Long serverId, Double percentage);

    /**
     * 分页查询存储设备
     *
     * @param serverId 服务器ID
     * @param type 存储设备类型
     * @param status 存储设备状态
     * @param name 名称关键词
     * @param page 页码
     * @param size 每页大小
     * @return 存储设备列表响应
     */
    StorageDeviceListResponse getStorageDeviceList(Long serverId, StorageDeviceType type, StorageDeviceStatus status, String name, Integer page, Integer size);

    /**
     * 扫描服务器上的存储设备
     *
     * @param serverId 服务器ID
     * @return 扫描到的存储设备列表
     */
    List<StorageDeviceResponse> scanStorageDevices(Long serverId);

    /**
     * 刷新存储设备信息
     *
     * @param id 存储设备ID
     * @return 存储设备响应
     */
    StorageDeviceResponse refreshStorageDevice(Long id);

    /**
     * 获取存储设备SMART信息
     *
     * @param id 存储设备ID
     * @return SMART信息
     */
    String getStorageDeviceSmartInfo(Long id);

    /**
     * 测试存储设备性能
     *
     * @param id 存储设备ID
     * @return 测试结果
     */
    String testStorageDevicePerformance(Long id);

    /**
     * 格式化存储设备
     *
     * @param id 存储设备ID
     * @param fileSystem 文件系统类型
     * @return 操作结果
     */
    String formatStorageDevice(Long id, String fileSystem);

    /**
     * 擦除存储设备
     *
     * @param id 存储设备ID
     * @param force 是否强制擦除
     * @return 操作结果
     */
    String wipeStorageDevice(Long id, Boolean force);

    /**
     * 获取存储设备类型列表
     *
     * @return 存储设备类型列表
     */
    List<StorageDeviceType> getStorageDeviceTypes();

    /**
     * 获取存储设备状态列表
     *
     * @return 存储设备状态列表
     */
    List<StorageDeviceStatus> getStorageDeviceStatuses();
}