package com.opolis.repository;

import com.opolis.entity.Server;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 服务器数据访问层接口
 * 
 * @author Auto Operator Team
 */
@Repository
public interface ServerRepository extends JpaRepository<Server, Long> {
    
    /**
     * 根据主机名查找服务器
     * 
     * @param hostname 主机名
     * @return 服务器
     */
    Optional<Server> findByHostname(String hostname);
    
    /**
     * 根据IP地址查找服务器
     * 
     * @param ipAddress IP地址
     * @return 服务器
     */
    Optional<Server> findByIpAddress(String ipAddress);
    
    /**
     * 根据状态查找服务器
     * 
     * @param status 状态
     * @return 服务器列表
     */
    List<Server> findByStatus(Server.ServerStatus status);
    
    /**
     * 根据类型查找服务器
     * 
     * @param type 类型
     * @return 服务器列表
     */
    List<Server> findByType(Server.ServerType type);
    
    /**
     * 根据位置查找服务器
     * 
     * @param location 位置
     * @return 服务器列表
     */
    List<Server> findByLocation(String location);
    
    /**
     * 根据状态分组统计服务器数量
     * 
     * @return 状态统计结果
     */
    @Query("SELECT s.status, COUNT(s) FROM Server s GROUP BY s.status")
    List<Object[]> countByStatusGroupBy();
    
    /**
     * 根据位置分组统计服务器数量
     * 
     * @return 位置统计结果
     */
    @Query("SELECT s.location, COUNT(s) FROM Server s GROUP BY s.location")
    List<Object[]> countByLocationGroupBy();
    
    /**
     * 计算平均CPU使用率
     * 
     * @return 平均CPU使用率
     */
    @Query("SELECT AVG(s.cpuUsage) FROM Server s WHERE s.status = 'ONLINE'")
    Double getAverageCpuUsage();
    
    /**
     * 计算平均内存使用率
     * 
     * @return 平均内存使用率
     */
    @Query("SELECT AVG(s.memoryUsage) FROM Server s WHERE s.status = 'ONLINE'")
    Double getAverageMemoryUsage();
    
    /**
     * 计算平均存储使用率
     * 
     * @return 平均存储使用率
     */
    @Query("SELECT AVG(s.storageUsage) FROM Server s WHERE s.status = 'ONLINE'")
    Double getAverageStorageUsage();
    
    /**
     * 计算平均网络使用率
     * 
     * @return 平均网络使用率
     */
    @Query("SELECT AVG(s.networkUsage) FROM Server s WHERE s.status = 'ONLINE'")
    Double getAverageNetworkUsage();
    
    /**
     * 统计服务器总数
     * 
     * @return 服务器总数
     */
    @Query("SELECT COUNT(s) FROM Server s")
    Long getTotalServerCount();
    
    /**
     * 统计在线服务器数量
     * 
     * @return 在线服务器数量
     */
    @Query("SELECT COUNT(s) FROM Server s WHERE s.status = 'ONLINE'")
    Long getOnlineServerCount();
    
    /**
     * 统计告警服务器数量
     * 
     * @return 告警服务器数量
     */
    @Query("SELECT COUNT(s) FROM Server s WHERE s.status = 'WARNING'")
    Long getWarningServerCount();
    
    /**
     * 统计离线服务器数量
     * 
     * @return 离线服务器数量
     */
    @Query("SELECT COUNT(s) FROM Server s WHERE s.status = 'OFFLINE'")
    Long getOfflineServerCount();
}