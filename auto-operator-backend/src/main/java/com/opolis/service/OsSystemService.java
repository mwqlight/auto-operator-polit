package com.opolis.service;

import com.opolis.dto.response.OsSystemListResponse;
import com.opolis.dto.response.OsSystemResponse;
import com.opolis.entity.OsSystem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 操作系统服务接口
 */
public interface OsSystemService {

    /**
     * 创建操作系统
     *
     * @param osSystem 操作系统信息
     * @return 创建的操作系统
     */
    OsSystem create(OsSystem osSystem);

    /**
     * 更新操作系统
     *
     * @param id       操作系统ID
     * @param osSystem 操作系统信息
     * @return 更新后的操作系统
     */
    OsSystem update(Long id, OsSystem osSystem);

    /**
     * 删除操作系统
     *
     * @param id 操作系统ID
     */
    void delete(Long id);

    /**
     * 根据ID查询操作系统
     *
     * @param id 操作系统ID
     * @return 操作系统
     */
    Optional<OsSystem> findById(Long id);

    /**
     * 根据名称查询操作系统
     *
     * @param name 操作系统名称
     * @return 操作系统
     */
    Optional<OsSystem> findByName(String name);

    /**
     * 根据服务器ID查询操作系统列表
     *
     * @param serverId 服务器ID
     * @return 操作系统列表
     */
    List<OsSystem> findByServerId(Long serverId);

    /**
     * 根据多条件分页查询操作系统
     *
     * @param serverId    服务器ID
     * @param name        名称
     * @param osType      操作系统类型
     * @param architecture 架构
     * @param status      状态
     * @param hostname    主机名
     * @param ipAddress   IP地址
     * @param pageable    分页参数
     * @return 操作系统分页列表
     */
    Page<OsSystem> findByConditions(Long serverId, String name, OsSystem.OsType osType,
                                   OsSystem.OsArchitecture architecture, OsSystem.OsStatus status,
                                   String hostname, String ipAddress, Pageable pageable);

    /**
     * 获取操作系统列表响应
     *
     * @param serverId    服务器ID
     * @param name        名称
     * @param osType      操作系统类型
     * @param architecture 架构
     * @param status      状态
     * @param hostname    主机名
     * @param ipAddress   IP地址
     * @param page        页码
     * @param size        每页大小
     * @return 操作系统列表响应
     */
    OsSystemListResponse getOsSystemList(Long serverId, String name, OsSystem.OsType osType,
                                         OsSystem.OsArchitecture architecture, OsSystem.OsStatus status,
                                         String hostname, String ipAddress, Integer page, Integer size);

    /**
     * 获取操作系统响应
     *
     * @param id 操作系统ID
     * @return 操作系统响应
     */
    OsSystemResponse getOsSystemResponse(Long id);

    /**
     * 安装操作系统
     *
     * @param osSystem 操作系统信息
     * @return 安装任务ID
     */
    Long install(OsSystem osSystem);

    /**
     * 更新操作系统
     *
     * @param id 操作系统ID
     * @return 更新任务ID
     */
    Long updateOs(Long id);

    /**
     * 配置操作系统
     *
     * @param id           操作系统ID
     * @param configuration 配置信息
     * @return 配置任务ID
     */
    Long configure(Long id, Map<String, Object> configuration);

    /**
     * 启动操作系统
     *
     * @param id 操作系统ID
     * @return 操作结果
     */
    boolean start(Long id);

    /**
     * 停止操作系统
     *
     * @param id 操作系统ID
     * @return 操作结果
     */
    boolean stop(Long id);

    /**
     * 重启操作系统
     *
     * @param id 操作系统ID
     * @return 操作结果
     */
    boolean restart(Long id);

    /**
     * 扫描操作系统
     *
     * @param serverId 服务器ID
     * @return 扫描结果
     */
    List<OsSystem> scan(Long serverId);

    /**
     * 刷新操作系统信息
     *
     * @param id 操作系统ID
     * @return 刷新后的操作系统
     */
    OsSystem refresh(Long id);

    /**
     * 获取操作系统性能指标
     *
     * @param id 操作系统ID
     * @return 性能指标
     */
    Map<String, Object> getPerformanceMetrics(Long id);

    /**
     * 获取操作系统资源使用情况
     *
     * @param id 操作系统ID
     * @return 资源使用情况
     */
    Map<String, Object> getResourceUsage(Long id);

    /**
     * 获取操作系统网络配置
     *
     * @param id 操作系统ID
     * @return 网络配置
     */
    Map<String, Object> getNetworkConfig(Long id);

    /**
     * 更新操作系统网络配置
     *
     * @param id           操作系统ID
     * @param networkConfig 网络配置
     * @return 操作结果
     */
    boolean updateNetworkConfig(Long id, Map<String, Object> networkConfig);

    /**
     * 获取操作系统系统信息
     *
     * @param id 操作系统ID
     * @return 系统信息
     */
    Map<String, Object> getSystemInfo(Long id);

    /**
     * 获取操作系统进程列表
     *
     * @param id 操作系统ID
     * @return 进程列表
     */
    List<Map<String, Object>> getProcessList(Long id);

    /**
     * 获取操作系统服务列表
     *
     * @param id 操作系统ID
     * @return 服务列表
     */
    List<Map<String, Object>> getServiceList(Long id);

    /**
     * 获取操作系统软件包列表
     *
     * @param id 操作系统ID
     * @return 软件包列表
     */
    List<Map<String, Object>> getPackageList(Long id);

    /**
     * 安装软件包
     *
     * @param id       操作系统ID
     * @param packages 软件包列表
     * @return 安装任务ID
     */
    Long installPackages(Long id, List<String> packages);

    /**
     * 卸载软件包
     *
     * @param id       操作系统ID
     * @param packages 软件包列表
     * @return 卸载任务ID
     */
    Long uninstallPackages(Long id, List<String> packages);

    /**
     * 更新软件包
     *
     * @param id       操作系统ID
     * @param packages 软件包列表
     * @return 更新任务ID
     */
    Long updatePackages(Long id, List<String> packages);

    /**
     * 执行命令
     *
     * @param id     操作系统ID
     * @param command 命令
     * @return 执行结果
     */
    Map<String, Object> executeCommand(Long id, String command);

    /**
     * 上传文件
     *
     * @param id        操作系统ID
     * @param localPath 本地文件路径
     * @param remotePath 远程文件路径
     * @return 上传结果
     */
    boolean uploadFile(Long id, String localPath, String remotePath);

    /**
     * 下载文件
     *
     * @param id        操作系统ID
     * @param remotePath 远程文件路径
     * @param localPath 本地文件路径
     * @return 下载结果
     */
    boolean downloadFile(Long id, String remotePath, String localPath);

    /**
     * 获取操作系统统计信息
     *
     * @return 统计信息
     */
    Map<String, Object> getStatistics();

    /**
     * 检查操作系统名称是否存在
     *
     * @param name      操作系统名称
     * @param excludeId 排除的ID
     * @return 是否存在
     */
    boolean existsByName(String name, Long excludeId);

    /**
     * 检查主机名是否存在
     *
     * @param hostname  主机名
     * @param excludeId 排除的ID
     * @return 是否存在
     */
    boolean existsByHostname(String hostname, Long excludeId);

    /**
     * 检查IP地址是否存在
     *
     * @param ipAddress IP地址
     * @param excludeId 排除的ID
     * @return 是否存在
     */
    boolean existsByIpAddress(String ipAddress, Long excludeId);
}