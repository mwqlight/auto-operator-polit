package com.opolis.repository;

import com.opolis.entity.StorageDevice;
import com.opolis.entity.StorageDevice.StorageDeviceType;
import com.opolis.entity.StorageDevice.StorageDeviceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 存储设备Repository接口
 */
@Repository
public interface StorageDeviceRepository extends JpaRepository<StorageDevice, Long>, JpaSpecificationExecutor<StorageDevice> {

    /**
     * 根据名称查找存储设备
     */
    Optional<StorageDevice> findByName(String name);

    /**
     * 检查设备名称是否存在
     */
    boolean existsByName(String name);

    /**
     * 根据路径查找存储设备
     */
    Optional<StorageDevice> findByDevicePath(String path);

    /**
     * 检查设备路径是否存在
     */
    boolean existsByDevicePath(String path);

    /**
     * 根据服务器ID查找存储设备
     */
    List<StorageDevice> findByServerId(Long serverId);

    /**
     * 根据服务器ID和状态查找存储设备
     */
    List<StorageDevice> findByServerIdAndStatus(Long serverId, StorageDeviceStatus status);

    /**
     * 根据服务器ID和类型查找存储设备
     */
    List<StorageDevice> findByServerIdAndType(Long serverId, StorageDeviceType type);

    /**
     * 根据服务器ID、类型和状态查找存储设备
     */
    List<StorageDevice> findByServerIdAndTypeAndStatus(Long serverId, StorageDeviceType type, StorageDeviceStatus status);

    /**
     * 根据服务器ID查找未分配的存储设备
     */
    @Query("SELECT sd FROM StorageDevice sd WHERE sd.server.id = :serverId AND sd.allocated = false")
    List<StorageDevice> findUnallocatedByServerId(@Param("serverId") Long serverId);

    /**
     * 根据服务器ID查找已分配的存储设备
     */
    @Query("SELECT sd FROM StorageDevice sd WHERE sd.server.id = :serverId AND sd.allocated = true")
    List<StorageDevice> findAllocatedByServerId(@Param("serverId") Long serverId);

    /**
     * 根据服务器ID查找SSD设备
     */
    @Query("SELECT sd FROM StorageDevice sd WHERE sd.server.id = :serverId AND sd.type = 'SSD'")
    List<StorageDevice> findSsdByServerId(@Param("serverId") Long serverId);

    /**
     * 根据服务器ID查找HDD设备
     */
    @Query("SELECT sd FROM StorageDevice sd WHERE sd.server.id = :serverId AND sd.type = 'HDD'")
    List<StorageDevice> findHddByServerId(@Param("serverId") Long serverId);

    /**
     * 根据服务器ID查找NVMe设备
     */
    @Query("SELECT sd FROM StorageDevice sd WHERE sd.server.id = :serverId AND sd.type = 'NVME'")
    List<StorageDevice> findNvmeByServerId(@Param("serverId") Long serverId);

    /**
     * 根据服务器ID查找故障设备
     */
    @Query("SELECT sd FROM StorageDevice sd WHERE sd.server.id = :serverId AND sd.status = 'FAILED'")
    List<StorageDevice> findFailedByServerId(@Param("serverId") Long serverId);

    /**
     * 根据服务器ID查找可用容量大于指定值的设备
     */
    @Query("SELECT sd FROM StorageDevice sd WHERE sd.server.id = :serverId AND sd.availableCapacity > :capacity")
    List<StorageDevice> findByServerIdAndAvailableCapacityGreaterThan(@Param("serverId") Long serverId, @Param("capacity") Long capacity);

    /**
     * 根据服务器ID查找容量大于指定值的设备
     */
    @Query("SELECT sd FROM StorageDevice sd WHERE sd.server.id = :serverId AND sd.totalCapacity > :capacity")
    List<StorageDevice> findByServerIdAndTotalCapacityGreaterThan(@Param("serverId") Long serverId, @Param("capacity") Long capacity);

    /**
     * 根据服务器ID查找使用率大于指定值的设备
     */
    @Query("SELECT sd FROM StorageDevice sd WHERE sd.server.id = :serverId AND sd.usagePercentage > :percentage")
    List<StorageDevice> findByServerIdAndUsagePercentageGreaterThan(@Param("serverId") Long serverId, @Param("percentage") Double percentage);

    /**
     * 根据服务器ID查找使用率小于指定值的设备
     */
    @Query("SELECT sd FROM StorageDevice sd WHERE sd.server.id = :serverId AND sd.usagePercentage < :percentage")
    List<StorageDevice> findByServerIdAndUsagePercentageLessThan(@Param("serverId") Long serverId, @Param("percentage") Double percentage);

    /**
     * 根据服务器ID统计存储设备数量
     */
    @Query("SELECT COUNT(sd) FROM StorageDevice sd WHERE sd.server.id = :serverId")
    Long countByServerId(@Param("serverId") Long serverId);

    /**
     * 根据服务器ID和类型统计存储设备数量
     */
    @Query("SELECT COUNT(sd) FROM StorageDevice sd WHERE sd.server.id = :serverId AND sd.type = :type")
    Long countByServerIdAndType(@Param("serverId") Long serverId, @Param("type") StorageDeviceType type);

    /**
     * 根据服务器ID和状态统计存储设备数量
     */
    @Query("SELECT COUNT(sd) FROM StorageDevice sd WHERE sd.server.id = :serverId AND sd.status = :status")
    Long countByServerIdAndStatus(@Param("serverId") Long serverId, @Param("status") StorageDeviceStatus status);

    /**
     * 根据服务器ID统计总容量
     */
    @Query("SELECT COALESCE(SUM(sd.totalCapacity), 0) FROM StorageDevice sd WHERE sd.server.id = :serverId")
    Long sumTotalCapacityByServerId(@Param("serverId") Long serverId);

    /**
     * 根据服务器ID统计已使用容量
     */
    @Query("SELECT COALESCE(SUM(sd.usedCapacity), 0) FROM StorageDevice sd WHERE sd.server.id = :serverId")
    Long sumUsedCapacityByServerId(@Param("serverId") Long serverId);

    /**
     * 根据服务器ID统计可用容量
     */
    @Query("SELECT COALESCE(SUM(sd.availableCapacity), 0) FROM StorageDevice sd WHERE sd.server.id = :serverId")
    Long sumAvailableCapacityByServerId(@Param("serverId") Long serverId);

    /**
     * 根据服务器ID查找存储设备（分页）
     */
    Page<StorageDevice> findByServerId(Long serverId, Pageable pageable);

    /**
     * 根据服务器ID、类型和状态查找存储设备（分页）
     */
    Page<StorageDevice> findByServerIdAndTypeAndStatus(Long serverId, StorageDeviceType type, StorageDeviceStatus status, Pageable pageable);

    /**
     * 根据名称模糊查询存储设备
     */
    @Query("SELECT sd FROM StorageDevice sd WHERE sd.name LIKE %:name%")
    List<StorageDevice> findByNameContaining(@Param("name") String name);

    /**
     * 根据名称模糊查询存储设备（分页）
     */
    @Query("SELECT sd FROM StorageDevice sd WHERE sd.name LIKE %:name%")
    Page<StorageDevice> findByNameContaining(@Param("name") String name, Pageable pageable);
    
    /**
     * 根据服务器ID、类型、状态和名称查找存储设备（分页）
     */
    Page<StorageDevice> findByServerIdAndTypeAndStatusAndNameContaining(Long serverId, StorageDeviceType type, StorageDeviceStatus status, String name, Pageable pageable);
    
    /**
     * 根据服务器ID、类型和名称查找存储设备（分页）
     */
    Page<StorageDevice> findByServerIdAndTypeAndNameContaining(Long serverId, StorageDeviceType type, String name, Pageable pageable);
    
    /**
     * 根据服务器ID、状态和名称查找存储设备（分页）
     */
    Page<StorageDevice> findByServerIdAndStatusAndNameContaining(Long serverId, StorageDeviceStatus status, String name, Pageable pageable);
    
    /**
     * 根据类型、状态和名称查找存储设备（分页）
     */
    Page<StorageDevice> findByTypeAndStatusAndNameContaining(StorageDeviceType type, StorageDeviceStatus status, String name, Pageable pageable);
    
    /**
     * 根据服务器ID和类型查找存储设备（分页）
     */
    Page<StorageDevice> findByServerIdAndType(Long serverId, StorageDeviceType type, Pageable pageable);
    
    /**
     * 根据服务器ID和状态查找存储设备（分页）
     */
    Page<StorageDevice> findByServerIdAndStatus(Long serverId, StorageDeviceStatus status, Pageable pageable);
    
    /**
     * 根据服务器ID和名称查找存储设备（分页）
     */
    Page<StorageDevice> findByServerIdAndNameContaining(Long serverId, String name, Pageable pageable);
    
    /**
     * 根据类型和状态查找存储设备（分页）
     */
    Page<StorageDevice> findByTypeAndStatus(StorageDeviceType type, StorageDeviceStatus status, Pageable pageable);
    
    /**
     * 根据类型和名称查找存储设备（分页）
     */
    Page<StorageDevice> findByTypeAndNameContaining(StorageDeviceType type, String name, Pageable pageable);
    
    /**
     * 根据状态和名称查找存储设备（分页）
     */
    Page<StorageDevice> findByStatusAndNameContaining(StorageDeviceStatus status, String name, Pageable pageable);
    
    /**
     * 根据类型查找存储设备（分页）
     */
    Page<StorageDevice> findByType(StorageDeviceType type, Pageable pageable);
    
    /**
     * 根据状态查找存储设备（分页）
     */
    Page<StorageDevice> findByStatus(StorageDeviceStatus status, Pageable pageable);
    
    /**
     * 统计指定类型的存储设备数量
     */
    Long countByType(StorageDeviceType type);
    
    /**
     * 统计指定状态的存储设备数量
     */
    Long countByStatus(StorageDeviceStatus status);
    
    /**
     * 统计所有存储设备的总容量
     */
    @Query("SELECT COALESCE(SUM(sd.totalCapacity), 0) FROM StorageDevice sd")
    Long sumTotalCapacity();
    
    /**
     * 统计所有存储设备的已使用容量
     */
    @Query("SELECT COALESCE(SUM(sd.usedCapacity), 0) FROM StorageDevice sd")
    Long sumUsedCapacity();
    
    /**
     * 统计所有存储设备的可用容量
     */
    @Query("SELECT COALESCE(SUM(sd.availableCapacity), 0) FROM StorageDevice sd")
    Long sumAvailableCapacity();
}