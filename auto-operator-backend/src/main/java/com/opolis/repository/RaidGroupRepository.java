package com.opolis.repository;

import com.opolis.entity.RaidGroup;
import com.opolis.entity.RaidGroup.RaidLevel;
import com.opolis.entity.RaidGroup.RaidGroupStatus;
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
 * RAID组Repository接口
 */
@Repository
public interface RaidGroupRepository extends JpaRepository<RaidGroup, Long>, JpaSpecificationExecutor<RaidGroup> {

    /**
     * 根据名称查找RAID组
     */
    Optional<RaidGroup> findByName(String name);
    
    /**
     * 检查名称是否存在
     */
    boolean existsByName(String name);

    /**
     * 根据服务器ID查找RAID组
     */
    List<RaidGroup> findByServerId(Long serverId);

    /**
     * 根据服务器ID和状态查找RAID组
     */
    List<RaidGroup> findByServerIdAndStatus(Long serverId, RaidGroupStatus status);
    
    /**
     * 根据服务器ID和状态查找RAID组（分页）
     */
    Page<RaidGroup> findByServerIdAndStatus(Long serverId, RaidGroupStatus status, Pageable pageable);

    /**
     * 根据服务器ID和RAID级别查找RAID组
     */
    List<RaidGroup> findByServerIdAndRaidLevel(Long serverId, RaidLevel raidLevel);
    
    /**
     * 根据服务器ID和RAID级别查找RAID组（分页）
     */
    Page<RaidGroup> findByServerIdAndRaidLevel(Long serverId, RaidLevel raidLevel, Pageable pageable);

    /**
     * 根据服务器ID、RAID级别和状态查找RAID组
     */
    List<RaidGroup> findByServerIdAndRaidLevelAndStatus(Long serverId, RaidLevel raidLevel, RaidGroupStatus status);

    /**
     * 根据服务器ID查找系统RAID组
     */
    @Query("SELECT rg FROM RaidGroup rg WHERE rg.server.id = :serverId AND rg.isSystemRaid = true")
    List<RaidGroup> findSystemRaidByServerId(@Param("serverId") Long serverId);

    /**
     * 根据服务器ID查找非系统RAID组
     */
    @Query("SELECT rg FROM RaidGroup rg WHERE rg.server.id = :serverId AND rg.isSystemRaid = false")
    List<RaidGroup> findNonSystemRaidByServerId(@Param("serverId") Long serverId);

    /**
     * 根据服务器ID查找支持热备的RAID组
     */
    @Query("SELECT rg FROM RaidGroup rg WHERE rg.server.id = :serverId AND rg.supportHotSpare = true")
    List<RaidGroup> findHotSpareSupportedByServerId(@Param("serverId") Long serverId);

    /**
     * 根据服务器ID查找重建中的RAID组
     */
    @Query("SELECT rg FROM RaidGroup rg WHERE rg.server.id = :serverId AND rg.status = :status")
    List<RaidGroup> findRebuildingByServerId(@Param("serverId") Long serverId, @Param("status") RaidGroupStatus status);

    /**
     * 根据服务器ID查找降级的RAID组
     */
    @Query("SELECT rg FROM RaidGroup rg WHERE rg.server.id = :serverId AND rg.status = :status")
    List<RaidGroup> findDegradedByServerId(@Param("serverId") Long serverId, @Param("status") RaidGroupStatus status);

    /**
     * 根据服务器ID查找故障的RAID组
     */
    @Query("SELECT rg FROM RaidGroup rg WHERE rg.server.id = :serverId AND rg.status = :status")
    List<RaidGroup> findFailedByServerId(@Param("serverId") Long serverId, @Param("status") RaidGroupStatus status);

    /**
     * 根据服务器ID查找使用率大于指定值的RAID组
     */
    @Query("SELECT rg FROM RaidGroup rg WHERE rg.server.id = :serverId AND rg.usagePercentage > :percentage")
    List<RaidGroup> findByServerIdAndUsagePercentageGreaterThan(@Param("serverId") Long serverId, @Param("percentage") Double percentage);

    /**
     * 根据服务器ID查找使用率小于指定值的RAID组
     */
    @Query("SELECT rg FROM RaidGroup rg WHERE rg.server.id = :serverId AND rg.usagePercentage < :percentage")
    List<RaidGroup> findByServerIdAndUsagePercentageLessThan(@Param("serverId") Long serverId, @Param("percentage") Double percentage);

    /**
     * 根据服务器ID查找容量大于指定值的RAID组
     */
    @Query("SELECT rg FROM RaidGroup rg WHERE rg.server.id = :serverId AND rg.totalCapacity > :capacity")
    List<RaidGroup> findByServerIdAndTotalCapacityGreaterThan(@Param("serverId") Long serverId, @Param("capacity") Long capacity);

    /**
     * 根据服务器ID统计RAID组数量
     */
    @Query("SELECT COUNT(rg) FROM RaidGroup rg WHERE rg.server.id = :serverId")
    Long countByServerId(@Param("serverId") Long serverId);

    /**
     * 根据服务器ID和RAID级别统计RAID组数量
     */
    @Query("SELECT COUNT(rg) FROM RaidGroup rg WHERE rg.server.id = :serverId AND rg.raidLevel = :raidLevel")
    Long countByServerIdAndRaidLevel(@Param("serverId") Long serverId, @Param("raidLevel") RaidLevel raidLevel);

    /**
     * 根据服务器ID和状态统计RAID组数量
     */
    @Query("SELECT COUNT(rg) FROM RaidGroup rg WHERE rg.server.id = :serverId AND rg.status = :status")
    Long countByServerIdAndStatus(@Param("serverId") Long serverId, @Param("status") RaidGroupStatus status);

    /**
     * 根据服务器ID统计总容量
     */
    @Query("SELECT COALESCE(SUM(rg.totalCapacity), 0) FROM RaidGroup rg WHERE rg.server.id = :serverId")
    Long sumTotalCapacityByServerId(@Param("serverId") Long serverId);

    /**
     * 根据服务器ID统计已使用容量
     */
    @Query("SELECT COALESCE(SUM(rg.usedCapacity), 0) FROM RaidGroup rg WHERE rg.server.id = :serverId")
    Long sumUsedCapacityByServerId(@Param("serverId") Long serverId);

    /**
     * 根据服务器ID统计可用容量
     */
    @Query("SELECT COALESCE(SUM(rg.availableCapacity), 0) FROM RaidGroup rg WHERE rg.server.id = :serverId")
    Long sumAvailableCapacityByServerId(@Param("serverId") Long serverId);

    /**
     * 根据服务器ID查找RAID组（分页）
     */
    Page<RaidGroup> findByServerId(Long serverId, Pageable pageable);

    /**
     * 根据服务器ID、RAID级别和状态查找RAID组（分页）
     */
    Page<RaidGroup> findByServerIdAndRaidLevelAndStatus(Long serverId, RaidLevel raidLevel, RaidGroupStatus status, Pageable pageable);

    /**
     * 根据名称模糊查询RAID组
     */
    @Query("SELECT rg FROM RaidGroup rg WHERE rg.name LIKE %:name%")
    List<RaidGroup> findByNameContaining(@Param("name") String name);

    /**
     * 根据名称模糊查询RAID组（分页）
     */
    @Query("SELECT rg FROM RaidGroup rg WHERE rg.name LIKE %:name%")
    Page<RaidGroup> findByNameContaining(@Param("name") String name, Pageable pageable);

    /**
     * 根据存储设备ID查找包含该设备的RAID组
     */
    @Query("SELECT rg FROM RaidGroup rg JOIN rg.storageDevices sd WHERE sd.id = :deviceId")
    List<RaidGroup> findByStorageDeviceId(@Param("deviceId") Long deviceId);

    /**
     * 根据存储设备ID查找包含该设备作为热备盘的RAID组
     */
    @Query("SELECT rg FROM RaidGroup rg JOIN rg.hotSpares hs WHERE hs.id = :deviceId")
    List<RaidGroup> findByHotSpareDeviceId(@Param("deviceId") Long deviceId);

    /**
     * 根据RAID级别查找RAID组
     */
    List<RaidGroup> findByRaidLevel(RaidLevel raidLevel);

    /**
     * 根据RAID级别查找RAID组（分页）
     */
    Page<RaidGroup> findByRaidLevel(RaidLevel raidLevel, Pageable pageable);

    /**
     * 根据状态查找RAID组
     */
    List<RaidGroup> findByStatus(RaidGroupStatus status);

    /**
     * 根据状态查找RAID组（分页）
     */
    Page<RaidGroup> findByStatus(RaidGroupStatus status, Pageable pageable);

    /**
     * 根据RAID级别和状态查找RAID组
     */
    List<RaidGroup> findByRaidLevelAndStatus(RaidLevel raidLevel, RaidGroupStatus status);

    /**
     * 根据RAID级别和状态查找RAID组（分页）
     */
    Page<RaidGroup> findByRaidLevelAndStatus(RaidLevel raidLevel, RaidGroupStatus status, Pageable pageable);

    /**
     * 统计按状态分组的RAID组数量
     */
    Long countByStatus(RaidGroupStatus status);

    /**
     * 统计按RAID级别分组的RAID组数量
     */
    Long countByLevel(RaidLevel raidLevel);

    /**
     * 统计总容量
     */
    @Query("SELECT COALESCE(SUM(rg.totalCapacity), 0) FROM RaidGroup rg")
    Long sumTotalCapacity();

    /**
     * 统计已使用容量
     */
    @Query("SELECT COALESCE(SUM(rg.usedCapacity), 0) FROM RaidGroup rg")
    Long sumUsedCapacity();

    /**
     * 统计可用容量
     */
    @Query("SELECT COALESCE(SUM(rg.availableCapacity), 0) FROM RaidGroup rg")
    Long sumAvailableCapacity();

    /**
     * 计算平均读取速度
     */
    @Query("SELECT AVG(rg.readSpeed) FROM RaidGroup rg WHERE rg.readSpeed IS NOT NULL")
    Double avgReadSpeed();

    /**
     * 计算平均写入速度
     */
    @Query("SELECT AVG(rg.writeSpeed) FROM RaidGroup rg WHERE rg.writeSpeed IS NOT NULL")
    Double avgWriteSpeed();

    /**
     * 计算平均IOPS
     */
    @Query("SELECT AVG(rg.iops) FROM RaidGroup rg WHERE rg.iops IS NOT NULL")
    Double avgIops();
}