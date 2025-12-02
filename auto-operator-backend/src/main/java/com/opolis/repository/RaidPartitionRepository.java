package com.opolis.repository;

import com.opolis.entity.RaidPartition;
import com.opolis.entity.RaidPartition.RaidPartitionStatus;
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
 * RAID分区Repository接口
 */
@Repository
public interface RaidPartitionRepository extends JpaRepository<RaidPartition, Long>, JpaSpecificationExecutor<RaidPartition> {

    /**
     * 根据名称查找RAID分区
     */
    Optional<RaidPartition> findByName(String name);

    /**
     * 根据分区路径查找RAID分区
     */
    Optional<RaidPartition> findByPartitionPath(String partitionPath);

    /**
     * 根据挂载点查找RAID分区
     */
    Optional<RaidPartition> findByMountPoint(String mountPoint);

    /**
     * 根据RAID组ID查找RAID分区
     */
    List<RaidPartition> findByRaidGroupId(Long raidGroupId);

    /**
     * 根据RAID组ID和状态查找RAID分区
     */
    List<RaidPartition> findByRaidGroupIdAndStatus(Long raidGroupId, RaidPartitionStatus status);

    /**
     * 根据RAID组ID查找已挂载的RAID分区
     */
    @Query("SELECT rp FROM RaidPartition rp WHERE rp.raidGroup.id = :raidGroupId AND rp.status = :status")
    List<RaidPartition> findMountedByRaidGroupId(@Param("raidGroupId") Long raidGroupId, @Param("status") RaidPartitionStatus status);

    /**
     * 根据RAID组ID查找未挂载的RAID分区
     */
    @Query("SELECT rp FROM RaidPartition rp WHERE rp.raidGroup.id = :raidGroupId AND rp.status = :status")
    List<RaidPartition> findUnmountedByRaidGroupId(@Param("raidGroupId") Long raidGroupId, @Param("status") RaidPartitionStatus status);

    /**
     * 根据RAID组ID查找系统分区
     */
    @Query("SELECT rp FROM RaidPartition rp WHERE rp.raidGroup.id = :raidGroupId AND rp.isSystemPartition = true")
    List<RaidPartition> findSystemPartitionByRaidGroupId(@Param("raidGroupId") Long raidGroupId);

    /**
     * 根据RAID组ID查找引导分区
     */
    @Query("SELECT rp FROM RaidPartition rp WHERE rp.raidGroup.id = :raidGroupId AND rp.isBootPartition = true")
    List<RaidPartition> findBootPartitionByRaidGroupId(@Param("raidGroupId") Long raidGroupId);

    /**
     * 根据RAID组ID查找只读分区
     */
    @Query("SELECT rp FROM RaidPartition rp WHERE rp.raidGroup.id = :raidGroupId AND rp.isReadOnly = true")
    List<RaidPartition> findReadOnlyByRaidGroupId(@Param("raidGroupId") Long raidGroupId);

    /**
     * 根据RAID组ID查找自动挂载分区
     */
    @Query("SELECT rp FROM RaidPartition rp WHERE rp.raidGroup.id = :raidGroupId AND rp.isAutoMount = true")
    List<RaidPartition> findAutoMountByRaidGroupId(@Param("raidGroupId") Long raidGroupId);

    /**
     * 根据RAID组ID查找使用率大于指定值的分区
     */
    @Query("SELECT rp FROM RaidPartition rp WHERE rp.raidGroup.id = :raidGroupId AND rp.usagePercentage > :percentage")
    List<RaidPartition> findByRaidGroupIdAndUsagePercentageGreaterThan(@Param("raidGroupId") Long raidGroupId, @Param("percentage") Double percentage);

    /**
     * 根据RAID组ID查找使用率小于指定值的分区
     */
    @Query("SELECT rp FROM RaidPartition rp WHERE rp.raidGroup.id = :raidGroupId AND rp.usagePercentage < :percentage")
    List<RaidPartition> findByRaidGroupIdAndUsagePercentageLessThan(@Param("raidGroupId") Long raidGroupId, @Param("percentage") Double percentage);

    /**
     * 根据RAID组ID查找容量大于指定值的分区
     */
    @Query("SELECT rp FROM RaidPartition rp WHERE rp.raidGroup.id = :raidGroupId AND rp.totalCapacity > :capacity")
    List<RaidPartition> findByRaidGroupIdAndTotalCapacityGreaterThan(@Param("raidGroupId") Long raidGroupId, @Param("capacity") Long capacity);

    /**
     * 根据RAID组ID统计分区数量
     */
    @Query("SELECT COUNT(rp) FROM RaidPartition rp WHERE rp.raidGroup.id = :raidGroupId")
    Long countByRaidGroupId(@Param("raidGroupId") Long raidGroupId);

    /**
     * 根据RAID组ID和状态统计分区数量
     */
    @Query("SELECT COUNT(rp) FROM RaidPartition rp WHERE rp.raidGroup.id = :raidGroupId AND rp.status = :status")
    Long countByRaidGroupIdAndStatus(@Param("raidGroupId") Long raidGroupId, @Param("status") RaidPartitionStatus status);

    /**
     * 根据RAID组ID统计总容量
     */
    @Query("SELECT COALESCE(SUM(rp.totalCapacity), 0) FROM RaidPartition rp WHERE rp.raidGroup.id = :raidGroupId")
    Long sumTotalCapacityByRaidGroupId(@Param("raidGroupId") Long raidGroupId);

    /**
     * 根据RAID组ID统计已使用容量
     */
    @Query("SELECT COALESCE(SUM(rp.usedCapacity), 0) FROM RaidPartition rp WHERE rp.raidGroup.id = :raidGroupId")
    Long sumUsedCapacityByRaidGroupId(@Param("raidGroupId") Long raidGroupId);

    /**
     * 根据RAID组ID统计可用容量
     */
    @Query("SELECT COALESCE(SUM(rp.availableCapacity), 0) FROM RaidPartition rp WHERE rp.raidGroup.id = :raidGroupId")
    Long sumAvailableCapacityByRaidGroupId(@Param("raidGroupId") Long raidGroupId);

    /**
     * 根据RAID组ID查找分区（分页）
     */
    Page<RaidPartition> findByRaidGroupId(Long raidGroupId, Pageable pageable);

    /**
     * 根据RAID组ID和状态查找分区（分页）
     */
    Page<RaidPartition> findByRaidGroupIdAndStatus(Long raidGroupId, RaidPartitionStatus status, Pageable pageable);

    /**
     * 根据名称模糊查询分区
     */
    @Query("SELECT rp FROM RaidPartition rp WHERE rp.name LIKE %:name%")
    List<RaidPartition> findByNameContaining(@Param("name") String name);

    /**
     * 根据名称模糊查询分区（分页）
     */
    @Query("SELECT rp FROM RaidPartition rp WHERE rp.name LIKE %:name%")
    Page<RaidPartition> findByNameContaining(@Param("name") String name, Pageable pageable);

    /**
     * 根据挂载点模糊查询分区
     */
    @Query("SELECT rp FROM RaidPartition rp WHERE rp.mountPoint LIKE %:mountPoint%")
    List<RaidPartition> findByMountPointContaining(@Param("mountPoint") String mountPoint);

    /**
     * 根据文件系统类型查找分区
     */
    @Query("SELECT rp FROM RaidPartition rp WHERE rp.fileSystem = :fileSystem")
    List<RaidPartition> findByFileSystem(@Param("fileSystem") String fileSystem);

    /**
     * 根据文件系统类型查找分区（分页）
     */
    @Query("SELECT rp FROM RaidPartition rp WHERE rp.fileSystem = :fileSystem")
    Page<RaidPartition> findByFileSystem(@Param("fileSystem") String fileSystem, Pageable pageable);

    /**
     * 根据UUID查找分区
     */
    Optional<RaidPartition> findByUuid(String uuid);

    /**
     * 根据标签查找分区
     */
    List<RaidPartition> findByLabel(String label);
}